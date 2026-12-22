---
name: mosaic
description: |
  Use when the task is about understanding, discussing, or navigating the Mosaic SDUI framework
  itself — what it is, how mosaic-core/mosaic-server/mosaic-client fit together, how a Tile/Event
  goes from DSL call to rendered UI, or how a specific runtime mechanism (event chaining, trigger
  matching, data holders, broadcasts, navigation, overlays) actually works. Trigger for
  architecture questions, "how does X work under the hood", or when picking which of the other
  Mosaic skills (mosaic-client, mosaic-server, mosaic-server-test) actually applies to the task at hand. Not for
  writing DSL code (use mosaic-server) or extending the client (use mosaic-client) directly —
  this is the conceptual map that points to both.
---

# Mosaic — Architecture & Mechanisms

## 1. What Mosaic is

Mosaic is a **Server-Driven UI (SDUI)** framework for Kotlin Multiplatform. The backend describes a screen — its components, layout, styling, data bindings and interaction logic — as a serialized tree, and a Compose Multiplatform client deserializes and renders it live. There is no per-platform UI code to write for a new screen, and no client build to ship when a screen changes.

Three modules, one shared contract:

```
mosaic-core     — shared, @Serializable Schemas + the polymorphic serializer (MosaicSerializer).
                  No dependency on the other two modules — this is the wire contract both sides agree on.
    ↑
    ├── mosaic-server   — a type-safe Kotlin DSL that builds Schemas and serializes them to JSON.
    ├── mosaic-client   — Kotlin Multiplatform. Deserializes Schemas, renders them with Compose
    │                     Multiplatform, and executes Events.
    ├── mosaic-server-test — JVM, a backend's test dependency: runs the real mosaic-client offscreen
    │                     against the backend in memory, with simulated devices, networks and resources.
    ├── sample-server   — a Ktor backend using mosaic-server; also the framework's interactive showcase.
    └── sample-client   — a reference client app consuming sample-server via mosaic-client.
```

Every displayable component is a **Tile** (`TileSchema`); every unit of behavior is an **Event** (`EventSchema`). Both follow the same three-layer split — **Schema** (`mosaic-core`, the wire contract), **Builder** (`mosaic-server`, the DSL function a backend developer writes), **Definition/Renderer/Holder/Runner** (`mosaic-client`, binds the schema to Compose rendering or execution logic).

Neither `mosaic-server` nor `mosaic-client` needs to know about the other's existence — both only depend on `mosaic-core`. That's what makes the contract type-safe end to end without codegen.

---

## 2. Which skill do you actually need?

- **Writing/composing a screen in the backend DSL** (`Screen{}`, `Button{}`, event chains, `Navigate`, etc.) → load `mosaic-server`.
- **Writing a custom `TileRenderer`/`EventRunner`, or bootstrapping `MosaicApplication`** → load `mosaic-client`.
- **Testing a backend end to end (flows, requests, navigation, screenshots, offline/3G, devices) or validating screens without a client** → load `mosaic-server-test`.
- **Understanding how something works, deciding where a bug or a new mechanism belongs, or picking between the two skills above** → you're in the right place, keep reading.

---

## 3. The pipeline, end to end

```
mosaic-server:  Screen(id="login") { Column { Button(events = { SendNetworkRequest(...) }) } }
                    │  builders serialize to JSON via MosaicSerializer
                    ▼
mosaic-core:    JSON over HTTP — TileSchema/EventSchema tree, polymorphic by @SerialName
                    │  MosaicSerializer.decodeFromJsonElement (same class, same registry, client side)
                    ▼
mosaic-client:  TileHolderBuilderManager/EventHolderBuilderManager build a live TileHolder/EventHolder
                tree → TileRendererManager renders it via Compose → user taps something →
                EventManager runs the matching EventRunner → mutates the tree → recomposes

mosaic-gradle-plugin: (build time, optional) dev.catbit.mosaic.pwa — turns the wasmJs distribution into an installable PWA when `mosaicPwa.enabled`

mosaic-ksp:     (build time) reads @Triggers/@ItemTrigger on the schemas and generates a TriggerRegistry — node wire name → kind + fired triggers; mosaic-core ships BuiltInTriggerRegistry
```

`TilesManager`, `EventManager` and `TileRendererManager` are created once per screen (`MosaicScreenStateHolder`), and every screen's tile tree is secretly rooted in a synthetic `ScreenTileSchema` (`id = "mosaic::root"`) that the DSL author never sees directly.

---

## 4. Explicit mechanisms — named classes you can point at

Each one exists to solve a specific problem — a named class/singleton you can point at and say "this is where it lives." The `mosaic-client` skill details, for each one, exactly how a custom `TileRenderer`/`EventRunner` reaches it (or doesn't).

| Mechanism | Solves |
|---|---|
| `NetworkParametersHolder` | Carrying a dynamically-computed value (a signed URL, a token) into the *next* network call, when the event issuing it can't know that value ahead of time. |
| `DataMailer` | Moving a value between two unrelated parts of the app (different screens) without navigation arguments. |
| `CancellableEventsHolder` | Long-running event chains (timers, polls) that need to be stoppable later, from elsewhere. Jobs outlive the screen unless started with `RunCancellableEvents(tieToScreenLifecycle = true)`, which cancels them when the screen leaves the back stack. |
| `ApplicationDataHolder` / `ScreenDataHolder` | Two different state lifetimes — survives navigation vs. dies with the screen. |
| `ScreenExtrasHolder` | Decoupling "the nav graph loaded" from "this screen was actually opened" — kept per navigator, so root and nested graphs may reuse a screen id. |
| `NavigatorsHolder` | Letting any event, at any tree depth, trigger navigation without the backstack being threaded as a parameter; also captures and applies a snapshot of the whole navigator tree and holds a nested stack requested before its navigator exists. |
| `NavigationLinkHandler` | Opening any screen, at any depth, from a URL (deep link, Android intent, address bar): resolves the link against the `deepLinks` declared on root graph entries and replaces the navigator tree. |
| Navigation-bound selection | `NavigationBar`, `ShortNavigationBar`, `NavigationRail`, `WideNavigationRail`, `Tabs` and `NavigationDrawerItem` items take `screenId`/`navigatorId`: the highlighted item is the one whose screen is on top of its navigator (`NavigatorsHolder.topScreenId`), so it follows deep links, the address bar, restoration and back; without any `screenId` they keep the local `selectedItemId` behavior. |
| `NavigationStateStore` | Keeping the navigator tree across a page reload (WasmJs `sessionStorage`, per tab) or a launch; replace it with a Koin binding in `additionalKoinModule`. After restoration screens reload from id + arguments: `DataMailer`, `ApplicationDataHolder` and screen data are **not** restored. |
| `ScreenTilesBroadcastChannel` vs `SystemBroadcastChannel` | Pub/sub within one screen vs. app-wide. |
| Hierarchy of `TilesManager` / `LocalTilesManager` | Nested navigation graphs hosting their own tile tree inside a tile. |
| `stackableOverlays` | Bottom sheets/dialogs stacking, addressable by kind and id (a dialog and a sheet can share an id), with a real exit animation. |
| Overlay display and dismiss callbacks | Firing `OnDisplay` on `DisplayBottomSheet`/`DisplayModalBottomSheet`/`DisplayDialog` when the overlay actually enters composition (not when it's merely registered, that's `OnSuccess`, earlier), and `OnDismiss` once it has left the screen by any path, a new state of the screen included. Kept by `ScreenTileHolder` with each overlay. |
| `MosaicSerializer` | Resolving polymorphic JSON to the right concrete type, extensible by third parties. |
| `DrawableResourcesHolder` | The `Image` tile resolving a name to an app-bundled asset. |
| `CameraManager` | Abstracting the device camera behind one platform-agnostic `takePicture()`, for `TakePicture`. Bound per-platform, not app-wide. Returns null when the user cancels and must throw when the camera cannot be used (missing, permission refused), which `TakePicture` reports as `onFailure`. |
| `DataProcessor` | Extension point for `ProcessData(processWith = id)` — a Koin-multibound interface (`id` + `process(data)`), resolved via `getAll<DataProcessor>()` and matched by `id`. Third parties add their own via `additionalKoinModule`. |
| `MosaicHeadersPlugin` | Stamps **every** outgoing request — `SendNetworkRequest`, `UploadFile`, all 3 downloads, `GetScreen`/`RefreshScreen`, the initial-graph fetch, the cache-version check, no exceptions, no opt-out — with 9 `x-mosaic-*` device/platform headers, read live from `Platform`. A backend author can always rely on these being present. A tenth, `x-mosaic-app-version`, goes along only when the app passed `appVersion` to `MosaicApplication`. |
| `MosaicColors` | Runtime-swappable theme, driven by `SetTheme`/`ResetTheme`. |
| `MosaicColorMode` | Runtime-swappable light/dark/system color mode, driven by `SetColorMode`. |
| Cache TTL + fallback | Showing a cached screen or graph without a request while its `ttl` lasts, and falling back to the cache when the server cannot be reached. |
| `BuildContext` (server) | Propagating a DSL-authored ambient value through nested builders without explicit parameters. |
| `TemplateProcessor` | The `<\|path\|>` template engine behind `TransformData`/`UpdateTiles`. |
| `ThresholdReachedEffect` | Infinite-scroll pagination's "don't re-fire until the list grows" guard. |
| `MosaicRuntimeObserver` | Optional Koin binding told, in order, when a tile fires a trigger (whether or not one of its events listens), an event starts (with the tile that owns it, when a tile started it) or finishes, and an event fires a trigger; absent by default, used by `mosaic-server-test` for its timeline. |
| `MosaicEventClock` | Optional Koin binding with `suspend fun delay(duration)`: the clock `StartCountdownTimer` and `StartTimeLoop` wait on; absent by default (the coroutine `delay`), bound by `mosaic-server-test` to its virtual clock. |
| `GenericBuilder`/`GenericBuilderScope` (server) | Shared machinery every tile/event builder needs. |

---

## 5. Implicit mechanisms — conventions, not classes

No dedicated class enforces these — a typo or a missed step fails silently (it compiles, it serializes, it just never fires):

- **Event chaining / trigger matching** — a parent event fires a trigger value; the framework scans its own `events` list for children whose `trigger` matches *exactly* (`data class` equality, not a listener registry) and runs only those. This is the entire mechanism behind every multi-step flow in the DSL, and the primary extension point for custom code (`dispatchEvent`/`triggerEvent` on the tile side, `onTrigger` on the event side).
- **`incomingData` propagation** — each `onTrigger(trigger, data)` call passes `data` along; the matching child receives it as its own `incomingData`. No shared mutable context anywhere.
- **The `field ?: incomingData` fallback** — several event schemas accept either a literal value or fall back to `incomingData` when the field is omitted (`SendData.data`, `UploadFile.url` fed by staging).
- **Local `TileEvent` + remote `EventTrigger` on the same interaction** — every stateful input tile (`Checkbox`, `RadioButton`, `Tabs`, …) updates its own UI synchronously *and* fires a remote trigger, on the same tap. The renderer calls `dispatchEvent` (synchronous) before `triggerEvent` (which only schedules), so the events see the new state; that order is part of the contract from 2.0.1.
- **`TileGroupEvent`** — `RadioButton`'s mutual-exclusion mechanism: a plain `groupId` field, no central group registry, every matching-type tile in the tree gets asked and decides for itself whether to react.
- **Animation control (tiles + events over the screen broadcast channel)** — the five animation events (`PlayAnimation`, `PauseAnimation`, `ResumeAnimation`, `StopAnimation`, `SeekAnimation`) never touch a tile directly: each broadcasts an `AnimationScreenTilesBroadcastData` carrying the target `tileId` on the screen channel and fires `onSuccess`, the same fire-and-forget pattern as `ScrollColumnTile`. `AnimatedTransform` owns an `AnimationController` (a 0..1 time position driven by Compose `animate`, with iterations, direction, speed and pause/resume) and fires `OnAnimationStart/Repeat/End/Cancel`; `AnimatedVisibility` reacts only to `PlayAnimation` (show, or hide with `reverse`); `AnimatedContent` follows `currentKey` and ignores the events. A command for an id no tile carries is dropped.
- **Two-phase overlay dismissal** — a bottom sheet/dialog flips `isDismissing` first, plays its exit animation, and only then is actually removed from the tree — because Compose recomposition is instant but the animation is a suspend call.
- **`GetScreen` → `ChangeScreenState`** — fetching a screen's content and installing it are deliberately two separate events, fused by default in `RefreshScreen` and in the `initialEvents` default of every `entry{}`.
- **Infinite-scroll pagination** — no dedicated event; four pieces wired by convention. `SendNetworkRequest` nested in a `LazyColumn`/`LazyRow`'s own `events`, `trigger = onScrollThresholdReached()`, fetches the next page; its response (an `EventList`, decoded via `ProcessData(processWith = "EVENT_RUNNER")`) swaps a loading placeholder for real content (`RemoveTiles`+`AddTiles`) *and* rewrites that same `SendNetworkRequest`'s own `url` for the next page (`UpdateEvents`) — skip the rewrite and every scroll re-fetches the same page forever. See `mosaic-server` skill for the full worked recipe. Layout gotcha: put `weightVertically(1f)` on a wrapping container, not on the lazy tile itself, or it never actually scrolls internally and `scrollThreshold` never re-fires.
- **`StyleSchema` application order** — a fixed sequence (`windowInsets → margin → size → aspectRatio → align/matchParentSize → zIndex → graphicsLayer (alpha, rotate, scale, translate) → blur → shadow → clip → background → onClick (+ hand pointer) → border → padding`) that determines how margin/padding/background/border interact visually.
- **Overlay appearance** — the Display* overlay events take an optional `appearance` (shape, colors, elevation; sheets also `maxWidth`, `dragHandle` and, modal only, `scrimColor`; snackbar its colors and shape) that travels runner → overlay editor → screen holder → `ScreenTileRenderer`; absent keeps the current look.
- **Badge slot** — `Icon` and `IconButton` take a `badge` tile (typically a `Badge`) drawn at their top end like a `BadgedBox`; the bar and rail items and the tabs take a `badgeText` instead (`null` none, empty string a dot, other text). The badge tile is a child of its host, findable by id and updatable with `UpdateTiles`.
- **Screen-level `TopAppBar` scroll behavior** — a `TopAppBar` with `scrollBehavior` (`pinned`, `enterAlways`, `exitUntilCollapsed`) collapses or hides as any vertical scrollable tile of the same screen scrolls: the screen applies the bar's `nestedScrollConnection` to its content area through `LocalTopAppBarScrollBehaviorHolder`, so no scrollable tile needs a field; the last bar wins.
- **`Modifier.size()` + `LocalXScope` availability** — `weight`/`span` sizing, `style.align` and `style.matchParentSize` only work inside the matching container type (`Box` for a 2D `align` and `matchParentSize`, `Column` for a horizontal `align`, `Row` for a vertical `align`); otherwise they're silently ignored.
- **Component appearance schemas** — `*ColorsSchema`/`*ElevationSchema` mirror Compose's own `colors`/`elevation` types (one schema per Compose type), every field nullable and absent from the JSON until set; the client applies them over the variant's own Material 3 default, so a field left out keeps the Compose default. Elevation recipes are the one place Material defaults are copied, guarded by a test that compares them with Compose.
- **Test tags** — every built-in renderer tags its root with `.testTag(tileSchema.id)` (right before `styledWith`), and tiles with id-carrying items (`Menu`, `DropdownList`, `Tabs`, navigation bars/rails, segmented buttons, `SplitButton`, `FloatingActionButtonMenu`) tag each item with `itemTestTag(tileId, itemId)` = `"<tileId>/<itemId>"`. Exceptions: `ButtonGroup` items (no `modifier` in Compose's API) and `RichText` links (text ranges). Required for every new tile (Rule 12 of `AGENTS.md`); it is how `mosaic-server-test` finds things by id. The app-level failure screen is tagged `APP_FAILURE_TEST_TAG` (`"mosaic::failure"`), its retry button `APP_FAILURE_RETRY_TEST_TAG` (`"mosaic::failure/retry"`).
- **`@Triggers` annotation** — declares the triggers a schema fires (`AnnotationRetention.BINARY`), visible to humans and read by the `mosaic-ksp` processor, which generates `BuiltInTriggerRegistry` (node wire name to its fired triggers, plus the item list of an item trigger via `@ItemTrigger`) for backends and tools; nothing reads it at runtime inside `mosaic-client`.

---

## 6. Where to go next

- **`skill/mosaic-server`** — writing screens with the DSL: the complete, self-contained catalog of every tile and event (parameters, DSL snippets, triggers, behavior), plus imports, style utilities, event-chaining patterns, data flow, broadcasts, network requests, and reusable compositions.
- **`skill/mosaic-client`** — bootstrapping a client app, and extending it with custom tiles/events: full file-by-file templates, and exactly which of the mechanisms in §4/§5 above a third party can actually reach.
- **`skill/mosaic-server-test`** — testing a backend with the real client running offscreen: `mosaicTest`, `ktorServer`/`lambdaServer`, tiles by id, requests, timeline, saved data, goldens, simulated devices/networks/resources, the screen validators, custom tiles/events/triggers and single renderers; with its pitfalls and limitations.

In the repository, `.agents/context/parity-matrix.md` maps every tile to the Compose/Material 3 composables it renders and the status of each parameter.

Both of those skills are self-contained — they don't require this one to be loaded, but this one is the fastest way to understand *why* something in either of them works the way it does.
