# Design

## Context

Observed in the code today (see proposal.md for motivation):

- **One controller per back stack.** `NavigationController` wraps a Navigation 3 `NavBackStack<ScreenNavKey>`; `NavigatorsHolder` (Koin single) maps `navigatorId` → controller. The root controller is built in `MosaicApplication` (id `"root"`), one more per composed `NestedNavigationGraph` tile and per sample `AdaptiveNavigation`. Navigation events only talk to `NavigatorsHolder`.
- **The entry key** is `ScreenNavKey(id, navigationData: Map<String, AnySerializable>?)`, a `data class`. Two pushes of the same screen with equal data are *equal keys*, so Navigation 3 cannot tell them apart (`launchSingleTop` only protects the top).
- **Persistence today** is whatever `rememberNavBackStack` gives: Android SavedState works per composition position; on WasmJs a reload loses everything. `AnySerializer` falls back to "JSON embedded as a string" on non-JSON encoders, which round-trips but turns numbers into whatever the JSON parser chooses.
- **The graph arrives from the server** (`/initialGraph`, `GraphResponse` → `GraphModel`), is staged in `ScreenExtrasHolder`, and only then does `NavDisplay` exist. Nested graph entries are known only once the hosting screen's tile tree has been fetched and rendered.
- **Screens load themselves** through the default `initialEvents` (`GetScreen` → `ChangeScreenState`). `GetScreen` sends the screen id plus whatever is staged in `NetworkParametersHolder`. The showroom stages query parameters in the *origin* screen, then navigates, so the destination cannot reload itself: this is what broke the WasmJs attempt of 2026-10-08, together with the sample `AdaptiveNavigation` highlighting `selectedEntryId` from the schema instead of the real stack, and a URL that only reflected the root.
- **Library facts** (read from `terrakok/navigation3-browser` 1.1.0, wasmJs and js only): chronological mode takes a `SnapshotStateList<T>` or `NavBackStack`, serializes the *whole* list into `history.state` as one fragment per element and uses `pushState` for every change; restoring a manually typed URL parses one fragment and *appends* it; hierarchical mode reflects only the top destination, replaces the initial URL with the root destination at startup, and does not support address-bar navigation; the binding is a process-wide singleton. Nav 3's official deep link API (`UriDeepLinkMatcher`) decodes into a typed `@Serializable` key; its `DeepLinkUri` is an Android `Uri` typealias on Android.

## Spike Results (tasks 1.1-1.4, measured with a throwaway sample web app, then removed)

Library `navigation3-browser` 1.1.0 on Compose 1.13.0 and Kotlin 2.4.21 compiles for wasmJs and ran in Chrome.

- **Chronological, bound to a plain `SnapshotStateList` of a custom type:** accepted. `saveKey`/`restoreKey` receive that type. Every change used `pushState` and `history.state` held every entry's fragment. Back and forward called `restoreKey` for *every* stored fragment and replaced the list. **Reload restores the whole list from `history.state`**, but only after one frame of the initial list, so Mosaic must choose the right initial stack before the first frame (D6 precedence) instead of relying on that.
- **Chronological, typed fragment:** reaches `restoreKey` with that single fragment; the result is *appended* to the list and a history entry is pushed. With `NavigationLocation` as the element type this is the wanted behavior: `restoreKey` resolves the fragment as a deep link into a full location.
- **Hierarchical:** the URL written is always the top destination's fragment (and the query string of the page is dropped). History grew by one sentinel entry in total, not per navigation. Browser back popped the in-app stack. The initial URL survived only because the spike derived its initial stack from `location.hash` *before* binding, so the binding must always be given an initial location read from the URL.
- **Hierarchical, typed fragment:** **no callback at all**; the browser added an entry and `history.state` became `null` (the library's sentinel was lost). Mosaic needs its own `hashchange` listener and must re-establish the sentinel after applying the link (to verify in task 6.5).
- **Single binding:** only read in the library source (process-wide flag), not run. The design binds once.

## Goals / Non-Goals

**Goals:**
- One navigation model for all platforms, where the unit of truth is a *navigator tree snapshot* (stacks of entries, root and nested) that can be serialized, matched against URLs and rebuilt.
- Deep links, both web modes and restoration are three *views* of that snapshot, not three mechanisms.
- Everything not platform-specific lives in `commonMain` so JVM unit tests cover it; web and Android code is a thin adapter.
- The browser library is behind a small interface so it can be replaced without touching the model.

**Non-Goals:**
- Typed per-screen navigation keys (Mosaic screens stay `id + map`).
- Restoring screen-local data, `DataMailer`, `ApplicationDataHolder`.
- Changing `NetworkParametersHolder`.
- iOS sample wiring; Android Up-in-new-task.

## Decisions

### D1. Mosaic owns the deep link matcher; Nav 3's matchers are not used
Nav 3's `UriDeepLinkMatcher` produces a typed key from a `KSerializer`, while a Mosaic entry is `screenId + Map<String, Any>`, and its URI type is platform-bound. Mosaic gets a small `commonMain` matcher: split path and query, match literals, capture `{name}` and `{name:type}` placeholders, rank by literals then captured arguments (the same ranking idea as the Nav 3 guide), no regex. *Alternative:* wrap Nav 3's matchers per platform, rejected because it needs a typed key per screen and breaks on web. *Task 1 verifies* whether Nav 3 1.2.0 offers a multiplatform matcher worth reusing before code is written; if it does and fits `Map` arguments, D1 is revisited.

**Spike result (task 1.5):** the matchers exist in `commonMain` of the JetBrains fork (`androidx.navigation3.runtime.deeplink`, with `DeepLinkUri` as expect/actual), but they decode into a key through a `KSerializer`, and Mosaic entries have no per-screen serializer. Whether they accept arbitrary `Map` arguments was not verified by reading the source; the published 1.2.0 artifact's targets were also not verified. D1 stands: Mosaic's own matcher.

### D2. A deep link resolves to a *route*, declared on root `Graph` entries
```
GraphResponse.Entry.deepLinks: List<DeepLinkSchema>
DeepLinkSchema(pattern: String, route: List<RouteStep>)
RouteStep(navigatorId = "root", screenId, arguments: Map<String, String> /* name → "{placeholder}" or literal */)
```
Server DSL sugar: `entry("tileDetails", deepLinks = { deepLink("tiles/{event}") })` produces the one-step route; `deepLink(pattern) { step(screenId = "home"); step("events", navigatorId = "home") }` expresses parents and nested targets. *Why on the root graph:* it is the only graph known before any screen renders; nested entries only exist after their host loads, so they cannot be matched at startup. The route therefore names both the host (a root step) and the nested step. *Alternative:* patterns on nested entries, rejected (undiscoverable at cold start). All new fields default, so old payloads decode and old clients ignore them.

### D3. Pending nested steps live in a registry the nested renderer reads before building its stack
`NavigatorsHolder` (or a sibling `NavigationRouteRegistry` — **see Assumptions to Review**) keeps `pendingSteps[navigatorId]`. `NestedNavigationGraph` (and any custom container tile, per `skill/mosaic-client`) asks for pending steps for its `navigatorId` when it creates its stack and starts from them instead of `startEntryId`; they are consumed once, and cleared when the hosting root entry leaves the stack. This keeps the root route immediate and nested routes lazy without making the root wait for the host's tile tree.

### D4. Entry identity: `ScreenNavKey` gains an instance id
`ScreenNavKey(id, navigationData, instanceId)`, `instanceId` generated per push (a random string), serialized, and regenerated when a URL is applied. `contentKey` for entry decorators uses it. *Why:* same-screen-twice is already ambiguous today and restoration/history make it visible. *Cost:* **BREAKING** equality; nothing outside the controller should compare keys.

### D5. One serializable snapshot of the navigator tree
```
NavigationSnapshot(root: List<EntrySnapshot>, nested: Map<navigatorId, List<EntrySnapshot>>)
EntrySnapshot(screenId, arguments, instanceId)
```
Encoded with `MosaicSerializer.json` so `AnySerializable` keeps JSON-native types. A `NavigationController` exposes its stack as `EntrySnapshot`s and can be reset from them; the holder can produce and apply a full snapshot. Nested stacks are stored by `navigatorId` (not nested inside root entries) because nested stacks change without the root key changing. Integer-vs-long drift is handled by decoding integral JSON numbers that fit 32 bits as `Int`.

### D6. Restoration per platform, same snapshot
- **Android/Desktop/iOS:** keep Navigation 3 SavedState (`rememberNavBackStack`) as the mechanism for config change and process death, because it already works for the root and for nested stacks per position; the new work is making it *correct* (instance ids, `Int` typing, nested pending steps) and *tested* on an emulator. The snapshot is also what is persisted if SavedState proves insufficient for nested stacks in the Task 1 spike.
- **WasmJs:** a `NavigationStateStore` abstraction (common interface; wasmJs implementation on `sessionStorage`, key = application id) because `rememberSaveable` does not survive a reload. Written after every change, read at startup. Precedence at startup: *a link that resolves to the stored location → stored snapshot; any other link → the link; no link → stored snapshot; nothing → start entry.* The sessionStorage choice satisfies "per tab, ends with the tab". The previous attempt used the same storage; what changes is that screens can now reload themselves (D8) and the highlight comes from the real stack.

### D7. Browser integration drives a *location history*, not the root `NavBackStack`
The library can only bind one list. Mosaic therefore binds it to its own `SnapshotStateList<NavigationLocation>`, where a `NavigationLocation` is a full `NavigationSnapshot` (the whole tree at a moment). Any change in any navigator appends (chronological) or replaces the head (hierarchical) of that list. In chronological mode the library mutates the list on popstate; Mosaic observes it and applies the location to the navigator tree. `saveKey(location)` produces the fragment (D9); `restoreKey(fragment)` resolves a deep link or a stored location. **BrowserApi** (open/replace/push/popstate/hashchange/read location) is a common interface with the wasmJs actual and a fake for JVM tests; the library is used inside the wasmJs actual, so replacing it means replacing one class. *Alternatives:* bind the root `NavBackStack` (nested state invisible to the URL and to back/forward, which is the 2026-10 failure); bind each navigator (the library forbids it). *Spike outcome:* the library supports the location-list binding in both modes on Compose 1.13 (see Spike Results), so the fallback is not taken; hierarchical mode adds Mosaic's own `hashchange` handling. *Fallback if a later task finds the library insufficient*: implement the same `BrowserApi` contract directly on `window.history`, keeping everything above it.

Mode behavior:
- **Chronological:** every location change → `pushState`; back/forward → popstate → apply stored location; typed fragment → popstate with no state → treat as deep link (rebuild, new entry).
- **Hierarchical:** current location → `replaceState`; one sentinel history entry makes browser back reach the app as a back event, which the existing nested/root `NavDisplay` back handling consumes (innermost navigator that can pop, as on Android); the *initial* location is read before binding so the library cannot overwrite it; address-bar edits are caught by a Mosaic `hashchange` listener (the library does not handle them) and treated as deep links.
- Overlays never write to the location list (they are tile-tree state, not navigator state).

### D8. Screens load from their arguments: `GetScreen` sends them as query parameters
`GetScreenEventSchema` and `RefreshScreenEventSchema` gain a field selecting which navigation arguments become query parameters: default *all primitive arguments*, a list of keys, or none. The runner merges them under whatever is staged in `NetworkParametersHolder` (staged wins). This makes the link `tiles/Button`, the `Navigate(data = {event: Button})` event and a restored entry produce the same request, and lets the showroom drop "stage then navigate". `NetworkParametersHolder` is untouched. *Alternative:* opt-in only, rejected as the default because every default `entry{}` would silently not be deep-linkable. Confirmed by the developer (changes the default of two existing events).

### D9. URL format
Web location is the **fragment**: `#<deep link path>?<query>` using the declared pattern with values filled in (this is also what `buildBrowserHistoryFragment` produces, so it matches the library). Locations without a declared deep link, and nested state not representable by one pattern, use a reserved form `#~/<screenId>?<args>` carrying each argument in a lossless value encoding (strings raw; other values prefixed and JSON-encoded) plus `n.<navigatorId>=…` segments for nested stacks. Fragment URLs need no server-side SPA fallback and match the library. *Alternative:* path-based URLs, rejected (needs a server fallback for every route, and the library uses the fragment).

### D10. Platform entry points, one shape
`MosaicApplication` gets a `MosaicNavigationConfig(browserMode = Hierarchical, initialDeepLink: String? = null, deepLinks: Flow<String> = emptyFlow())`. Android: the sample's `MainActivity` passes `intent.data` as `initialDeepLink` on first creation and pushes `onNewIntent` data into the flow; the manifest declares the `VIEW`/`BROWSABLE` filter. Desktop: optional first command-line argument. Web: read from `window.location` by the wasmJs adapter, no parameter needed. A link applies after the graph has loaded (the app already waits for it); one that arrives earlier is held until then.

### D11. Applying a link or a stored location
One function takes a snapshot (from a link route, from a stored snapshot or from a history location) and installs it: resets the root controller, parks nested steps as pending (D3), clears pending steps of the previous tree. Cold start builds the root stack *before* `NavDisplay`'s first composition (the state is passed to `rememberNavBackStack` as its initial elements); a running app resets the controllers.

### D12. Nested graph hazards, called out
1. The nested controller registers inside `remember`/`DisposableEffect`; a link arriving *before* registration must use D3, one arriving *after* must reset the live controller — both paths are tested.
2. `ScreenExtrasHolder.removeExtra` on dispose is keyed by `screenId` and shared by root and nested entries: a nested entry with the same screen id as a root one deletes the root's extras. Fixed by keying extras per navigator or reference counting (task in group 3).
3. The sample `AdaptiveNavigation` highlights from the schema's `selectedEntryId`; it must read the navigator's top entry.
4. Several `NavDisplay`s handle back: the innermost one that can pop must win in hierarchical mode; verified in a UI test.
5. `NavigateClearingStack` on a nested navigator (tab switch) counts as one location change.

### D13. New code placement needs approval
New foundation files go in `mosaic-client/.../ui/sdui/foundation/navigation/` and, if approved, sub-packages `deeplink` and `restoration` (AGENTS Rule 3 forbids new sub-packages without agreement). wasmJs files go in `wasmJsMain/.../application` and `.../platform`. Schemas go in `mosaic-core/.../data/schemas/navigation/`. Rule 7 does not apply to `DeepLinkSchema` (not polymorphic).

## Risks / Trade-offs

- [Library cannot support the location-history binding (singleton, restore, hashchange)] → Task 1 spike decides before any wiring; `BrowserApi` isolates the choice; fallback is a direct `window.history` implementation.
- [Compose Multiplatform 1.13 vs the library's 1.11 build] → compile/run check in the spike; if it fails, vendor the needed 300 lines behind `BrowserApi`.
- [Default `GetScreen` query parameters leak arguments to the server that were never meant to be sent] → documented in KDoc/catalog; opt-out and key list exist; the server already received the screen id and staged parameters, and arguments are author-chosen.
- [Breaking `ScreenNavKey` equality and controller registration] → 2.0.0 line; no external code should compare keys; the skills document the new custom-container registration.
- [Restoration silently depends on screens being loadable from arguments] → screens that stage data elsewhere fail soft (absent data path); the spec states it; the showroom demonstrates the supported pattern.
- [Lossless argument encoding in the fragment makes ugly URLs for non-deep-linkable screens] → only for screens without declared patterns; authors who want clean URLs declare one.
- [Android process death behaves differently across OEM kill modes] → test with `adb shell am kill` and the "Don't keep activities" developer option on the emulator.
- [Many parallel `NavDisplay` back handlers] → covered by a Compose UI test; behavior defined in spec ("innermost that can pop").
- [Heavy resource use while testing (Gradle, Android emulator, Chrome)] → each test run ends by stopping JVMs/Gradle daemons, the emulator and Chrome tabs.

## Migration Plan

1. Land the model changes (entry identity, snapshot, controller API) behind unchanged event behavior; existing tests and showroom keep passing.
2. Land deep links, then restoration, then browser modes, each with its tests and docs (see tasks).
3. Rewrite showroom screens that stage parameters before `Navigate`.
4. No version bump: this is part of the 2.0.0 roadmap. Consumers: custom container tiles must register through the new registration API (documented in `skill/mosaic-client`); servers keep working without changes, deep links are opt-in.
5. Rollback is a revert of the change; payloads stay compatible because every wire addition is optional.

## Confirmed Decisions

Confirmed by the developer while proposing this change:

1. **D8**: navigation arguments are sent as query parameters by default on `GetScreen`/`RefreshScreen`, with opt-out and a key list.
2. **Link at runtime**: a link or address-bar edit received by a running app replaces the whole navigator tree.
3. **Default browser mode**: hierarchical; "histórica" is read as the library's hierarchical mode and "cronológica" as chronological.
4. **Builds**: the apply phase may run Gradle tests, the Android emulator and Chrome for this change, and must stop java/gradle, the emulator and Chrome after every run.

## Assumptions to Review

Not asked, chosen as the recommended default; change them with `/opsx:update` before apply if wrong:

- **D2** routes are declared on root `Graph` entries with `navigatorId` steps (not on nested entries).
- **D9** web URLs are fragments, with the reserved `#~/` form for locations without a declared pattern.
- **D13** new foundation sub-packages `navigation/deeplink` and `navigation/restoration`, and the pending nested steps in a new `NavigationRouteRegistry` rather than inside `NavigatorsHolder`. AGENTS Rule 3 and Rule 6 apply: apply stops and shows the file layout before creating these if the developer has not agreed.


## Decision record: browser binding without `navigation3-browser` (2026-12-09)

Task 6.1 replaced the library with `BrowserApi` on `window.history` (the fallback named in D7). The library only offers `ChronologicalBrowserNavigation(backStack, saveKey, restoreKey)` and `HierarchicalBrowserNavigation { fragment }`, which push and replace entries themselves, so the history rules could not be tested on the JVM, and hierarchical mode lost its sentinel on an edited address. The model above the interface is unchanged. Differences from D7/D9 as built: the history entries carry state markers (`c:<n>` for chronological; `base` and `top:<n>` for hierarchical), and the reserved fragment is `~/` followed by the percent-encoded snapshot JSON (lossless) rather than per-argument segments.
