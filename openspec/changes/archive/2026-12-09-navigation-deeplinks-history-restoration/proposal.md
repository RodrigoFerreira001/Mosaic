# Proposal

## Why

Mosaic's navigation is an in-memory stack that only the running process knows about. On the web, the address bar, the back/forward buttons and a page reload mean nothing to it. On Android, a link cannot open a specific screen, and process death loses everything the screens were opened with. Two more gaps follow from how screens get their data today. A screen's data is often staged in global one-shot holders (`NetworkParametersHolder`, `DataMailer`) in the *origin* screen before `Navigate`, so the destination cannot reload itself from what the navigation entry carries. And nested graphs (`NestedNavigationGraph`, the `AdaptiveNavigation` tabs) own back stacks that no outside party can address or restore. A first WasmJs attempt (2026-10-08) was rolled back for exactly these reasons. We are on the 2.0.0 line, so the navigation model can change instead of being worked around.

## What Changes

- Server-declared **deep links**: a `Graph` entry can declare URL patterns (path and query, typed placeholders) that resolve to a *route*, meaning an ordered list of navigator steps (`root` and any nested `navigatorId`) with a synthetic back stack. Entry points: initial URL on web, Android `Intent` data (cold start and `onNewIntent`), a programmatic/desktop initial link.
- **Two browser navigation modes** on WasmJs, selected by configuration: *chronological* (every navigation is a browser history entry; back/forward and address-bar edits drive the app) and *hierarchical* (browser back pops the in-app stack; the URL mirrors the current location; address-bar edits are still handled as deep links).
- **Back stack restoration** across configuration change, process death (Android) and page reload (web) for the root stack *and* every nested stack, with state that is identical in meaning on every platform.
- **Self-sufficient navigation entries**: a screen must be loadable from `screenId` + navigation data alone. `GetScreen`/`RefreshScreen` learn to send the entry's navigation data as query parameters, so staging into `NetworkParametersHolder` before `Navigate` stops being required (and stops being the pattern in the showroom).
- **BREAKING (2.0.0, no version bump in this change):** every back stack entry carries a stable instance identity; `NavigationController`/`NavigatorsHolder` registration changes shape; `GetScreen`/`RefreshScreen` send navigation data as query parameters by default; `MosaicApplication` gains a navigation configuration; showroom screens that stage parameters before `Navigate` are rewritten.
- Tests per feature: unit (JVM), Compose UI (JVM), Android emulator (process death, intent deep links), and manual verification in Chrome through the address bar for both browser modes.

## Capabilities

### New Capabilities
- `navigation-deep-links`: how URL patterns declared by the server resolve to routes across root and nested navigators, with synthetic back stacks, fallbacks, and platform entry points.
- `browser-history-navigation`: how the WasmJs target keeps the browser URL, history, back/forward and address bar in step with navigation, in chronological and hierarchical modes.
- `navigation-state-restoration`: how the full navigator tree (root and nested stacks, with their arguments) survives configuration change, process death and reload, and what is explicitly not restored.
- `screen-navigation-arguments`: the contract for what a navigation entry carries, how a screen loads itself from it, and how it relates to URLs and to the global one-shot holders.

### Modified Capabilities
<!-- None: no existing spec under openspec/specs covers navigation events, graphs or nested graphs. -->

## Impact

- **mosaic-core**: `GraphResponse`/`GraphModel` entries gain optional deep link declarations (defaulted, wire-compatible); a deep link schema; `GetScreen`/`RefreshScreen` schema field for navigation-data query parameters; KDoc and `@Triggers` unchanged unless a trigger is added.
- **mosaic-server**: `Graph`/`entry` DSL gains deep link declaration; `GetScreen`/`RefreshScreen` builders gain the new parameter; KDoc.
- **mosaic-client**: navigation foundation (controller, holder, entry key, snapshot, deep link matcher, route resolver, pending-route queue), `MosaicApplication` root and `NestedNavigationGraph` renderer, `GetScreen`/`RefreshScreen` runners, platform source sets (wasmJs browser binding and storage, Android intent bridge), new dependency `com.github.terrakok:navigation3-browser` in the wasmJs source set.
- **sample-server**: initial graph deep links (including per-tab `home/*`), showroom detail pages for `Navigate`, `NavigateUp`, `NavigateClearingStack`, `GetScreen`, `RefreshScreen`, `NestedNavigationGraph`, `SetIncomingDataToNetworkParamsHolderQueryParameters` rewritten, new showroom page documenting deep links and browser modes.
- **sample-client**: `AdaptiveNavigation` highlight derived from the restored stack instead of the schema; Android manifest intent filter and `onNewIntent` bridge; web entry configuration of the browser mode; desktop initial link argument.
- **Rule 8/10 sync targets impacted**: KDoc of `NavigateEventSchema`, `NavigateUpEventSchema`, `NavigateClearingStackEventSchema`, `GetScreenEventSchema`, `RefreshScreenEventSchema`, `NestedNavigationGraphTileSchema`; `.claude/context/events-catalog.md`, `tiles-catalog.md`, `parity-matrix.md` (the `NestedNavigationGraph` row), `architecture.md`; skills `skill/mosaic`, `skill/mosaic-client`, `skill/mosaic-server` (+ references); showroom detail builders; `README.md`; `ROADMAD.md` (the WasmJs browser navigation item is closed by this change); `AGENTS.md` if counts or module notes change.

**Out of scope:** a server-driven event to navigate to a URL; path-based web URLs (the web URL is the fragment, so no server-side SPA fallback exists or is added); iOS deep link wiring in a sample (the common API supports it, no iOS sample app exists); the Android Up-restarts-in-a-new-task pattern (the synthetic stack is built at creation, so Back and Up coincide); persisting `ApplicationDataHolder`, `DataMailer` or screen data across restoration; a Mosaic version bump; changing `NetworkParametersHolder` itself.
