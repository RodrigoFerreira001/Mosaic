# Design

## Context

State on 2026-12-20:
- **`mosaic-core`:** 378 common files; one small `actual` per platform; 46 common tests, run today on the JVM and Wasm.
- **`mosaic-client`:** 962 common files; 13–14 platform files per target (~3.2k lines); 12 common tests and 68 JVM tests; no Android, iOS or Wasm tests.
- **The other modules:** `mosaic-server` has 209 files and 43 tests, `mosaic-ksp` has 1 file and no tests, `mosaic-server-test` has 23 files and 20 tests, and the Gradle plugin has 11 tests.
- **Build stack:** Kotlin 2.4.21, AGP 9.3.2, Compose 1.13.0, coroutines 1.11.0, Xcode 26.2. The KMP modules use `com.android.kotlin.multiplatform.library`.
- **Compose UI tests** already use the v2 API.

Facts from the official documentation (read 2026-12-20):
- **Kover 0.9.11:**
  - It measures JVM and Android host tests only.
  - It supports `com.android.kotlin.multiplatform.library`.
  - It aggregates with `dependencies { kover(project(...)) }`.
  - It verifies with `kover { reports { verify { rule { minBound(…) } } } }` over `LINE` and `BRANCH`.
- **Android KMP plugin:**
  - Host tests are enabled with `android { withHostTest { isIncludeAndroidResources = true } }`, source set `androidHostTest`.
- **Compose Multiplatform testing:**
  - `org.jetbrains.compose.ui:ui-test` goes in `commonTest`, and the test runs `runComposeUiTest` from the `v2` package.
  - Tasks: `jvmTest`, `testAndroidHostTest`, `iosSimulatorArm64Test`, `wasmJsTest`.
  - Robolectric needs `@RunWith(RobolectricTestRunner::class)`, which common code cannot carry. The documented way is an `expect abstract class` base test whose Android host `actual` carries the runner; this needs `-Xexpect-actual-classes`.
- **kotlinx-coroutines-test** is multiplatform and gives virtual time.

## Goals / Non-Goals

**Goals:**
- The common suite runs on the four platforms.
- Every `actual` is tested on its platform.
- 100% line and branch coverage on what Kover measures.
- Nothing registered is left without its test.

**Non-Goals:**
- Device and emulator tests.
- Coverage numbers for iOS and Wasm.
- New infrastructure beyond what these goals need.

## Decisions

### 1. Test source sets

| Source set | Runs on | What goes in it |
|---|---|---|
| `commonTest` | JVM, Android host (Robolectric), iOS simulator, Wasm browser | All logic and UI tests that need nothing platform-specific |
| `jvmTest` | JVM | JVM `actual`s, plus what needs JVM-only tools: `mosaic-server-test` flows, screenshot goldens, the completeness check |
| `androidHostTest` | Robolectric | Android `actual`s, including camera and permission handling through Robolectric's activity results and permission control |
| `iosTest` | iOS simulator | iOS `actual`s |
| `wasmJsTest` | Headless browser | Wasm `actual`s: storage, XHR timeouts, transfers, browser history, session storage |

How the suites are set up:
- Common UI tests extend one `expect abstract class` base, as the Compose documentation prescribes. It is the only expect class added.
- `checkComposeUiTestConfigurationForWasmJs` is turned back on in `mosaic-client` and configured, since the module now has Wasm UI tests.
- Existing `jvmTest` tests that need nothing JVM-only move to `commonTest`.

### 2. Coverage

- Kover goes in each module, and the root aggregates them.
- The minimum for line and branch starts at the baseline and only goes up until it reaches 100.
- Exclusions are listed in the root Kover configuration, each with a one-line reason (the only comment Rule 9 allows here). Only generated code, `@Preview` functions and compiler-generated branches confirmed unreachable may be excluded.

### 3. Completeness check

`CompletenessTest`, a JVM test in `mosaic-client`, checks names; no annotations and no new module:
- **Tiles and events:** every schema in `MosaicSerializer`'s default tile and event maps must have its own behavior test class named after it (`ButtonTileSchema` → `ButtonTileTest`, `TriggerEventEventSchema` → `TriggerEventEventTest`) somewhere in the framework's test sources. That class holds the component checklist.
- **Triggers:** every trigger in the default trigger map must be used by at least one test, by class name or by its `EventTriggers` factory. A trigger is fired by tiles and events, and that is where firing it is asserted; a class per trigger would add files without adding checks.
- **Platform code:** every platform source file with an `actual` must have a test file `<base name><Platform>Test.kt` in its platform's test source set: `UseCase.jvm.kt` is tested by `UseCaseJvmTest.kt` in `jvmTest`, and likewise `Android` in `androidHostTest`, `Ios` in `iosTest` and `WasmJs` in `wasmJsTest`. The platform suffix keeps the class apart from a common test of the same base name, since both compile into the same platform test.

While the work is in progress the check prints what is missing and passes; task 5.1 makes it fail.

Mechanisms and spec scenarios are not tracked by a separate check. 100% coverage means the code that implements them is reached; the quality rule and review make sure each test asserts its behavior. The component checklist (spec `test-completeness`) covers parameters and triggers.

### 4. Quality rule

A new rule goes in `AGENTS.md`:
- assert observable behavior;
- use real collaborators or fakes, never assertions on mocks;
- no production code added only for tests;
- virtual time only;
- see the test fail first;
- a flaky test is a defect;
- report bugs, never weaken a test to pass.

### 5. Automation

`.github/workflows/tests.yml` runs on pull requests to `main` with two jobs:
- **Linux:** JVM, Android host and Wasm tests, `koverVerify` and the completeness check.
- **macOS:** `iosSimulatorArm64Test`.

`make test` runs every suite and `make coverage` builds the reports and prints their location. The iOS simulator runtime is installed locally once with `xcodebuild -downloadPlatform iOS`.

### 6. Order

1. Setup and baselines.
2. Then `mosaic-core`, `mosaic-ksp`, `mosaic-server`, `mosaic-server-test` and the Gradle plugin.
3. Then the client engine, event runners by category and tile renderers by category.
4. Then the platform `actual`s.
5. Then the gates go to 100%.

Each step can be committed on its own.

## Risks / Trade-offs

- **[Size of the client: 89 tiles, 74 events]** → split by category, one commit each.
- **[A test exposes a defect]** → reported with the test; the work continues elsewhere.

## Decisions taken during apply

- **Branch gate (2026-12-21, revised the same day):** lines are a hard gate at 100% everywhere. Branches are a hard gate at 100% in `mosaic-server` and the Gradle plugin (`mosaic-ksp` and `mosaic-server-test` were later set to the reached value, see their entries). In `mosaic-core` and `mosaic-client` the branch minimum is the value the behavior tests reach with Mosaic's own JSON, set at the end of the burn-down and never lowered. Measured on `ButtonColorsSchema`: behavior tests with Mosaic's JSON (each field present and absent, round trip) take 17 of its 34 branches; 16 more are only taken by encoding with `Json { encodeDefaults = false }`, a configuration `MosaicSerializer` never uses (it encodes with `encodeDefaults = true`). They belong to the write code kotlinx.serialization generates, and Kover filters by class, not by branch. No test is written only to take them.
- **Mutation testing (2026-12-21):** left out for now. The PIT Gradle plugin needs Java source sets, which the multiplatform modules do not have.
- **`mosaic-ksp` tests (2026-12-21):** the KSP 2.3.12 documentation covers only the command line, so the processor is tested with kotlin-compile-testing (`dev.zacsweers.kctfork:ksp` 0.14.0, built for Kotlin 2.4.20 and KSP 2.3.12, KSP2 only). Fixtures compile for real, in process, with the real `mosaic-core` on the classpath; the test loads the generated registry and checks its nodes, and checks the error of each invalid case. The test task runs on Java 21 (the library needs 17 or later, and `mosaic-core`'s JVM classes target 21); the published jar stays Java 11. Gate: line 100%, branch at the reached value (71%), by the maintainer's decision: the missed branches are defensive `?.`/`as?` over the KSP API (a null qualified name, a null containing file, an annotation argument of an unexpected type, `@Triggers` off a class, which its `@Target(CLASS)` prevents) that valid Kotlin never reaches.
- **Trigger named through a `typealias` (2026-12-21):** the processor read the alias declaration, which has no `@SerialName`, and failed with a misleading message. By the maintainer's decision it now refuses an alias with a message saying `@Triggers` takes the trigger class itself.
- **`mosaic-server` tests (2026-12-21):** one test per DSL sets every parameter off its default and compares the built schema with one written out in full; a second one, with only the required parameters, checks the defaults. The expected value comes from the core schema's fields, not from the builder's `build()`. Gate: 100% lines and branches.
- **`mosaic-server` DSL fixes (2026-12-21, approved by the maintainer, breaking, no deprecated alias):** in `PullToRefresh`, `tiles` is now the last parameter, so a trailing lambda is the content (before, it bound to `indicator`). `keyboardOptions(howKeyboardOnFocus)` is renamed `showKeyboardOnFocus`. Two error messages had typos: TopAppBar "at least on title" and DropdownList "must contains". Single-tile slots now always keep the last tile of their block. Before, search bar icons, rail header and footer, the drawer item badge and the input chip avatar kept the first tile. The client renders the one schema it receives, so only the builders change. This also removes the seven dead `?.` branches.
- **Gradle plugin tests (2026-12-21):** TestKit builds run in a separate daemon that Kover does not instrument, and `withDebug(true)` breaks the Kotlin DSL of the test build. So the plugin's wiring (extension defaults, task inputs, `finalizedBy` on the distribution task, the error messages) is tested in process with `ProjectBuilder`, the Gradle API for plugin unit tests. TestKit stays for the end-to-end build, and the generator is tested directly. Gate: 100% lines and branches.
- **`mosaic-server-test` tests (2026-12-21):** gate 100% lines, branch at the reached value (98%), by the maintainer's decision. 8 branches stay uncovered:
  - 5 are generated by the Compose compiler in `Content()`, `App()` and `SystemTheme()` (skip and tracing paths, not in the source);
  - 1 is in `awaitAppStarted`, the case of a timer pending while the server answers during start-up, which only a handler waiting real time reaches;
  - 2 are the fallback for a request without `HttpTimeout`. It is reached only by a custom runner that calls the harness `HttpClient` directly, since every request of the Mosaic client carries the plugin.
- **`MOSAIC_RECORD` (2026-12-21):** an environment variable cannot be set inside the test JVM, so a separate `recordEnvironmentTest` task (part of `check`) runs `RecordEnvironmentTest` with `MOSAIC_RECORD=true`; the default `test` task excludes it.
- **`mosaic-server-test` fixes (2026-12-21, approved by the maintainer):**
  - An infinite timeout (`requestTimeoutMillis = Long.MAX_VALUE`, Ktor's `INFINITE_TIMEOUT_MS`) was treated as the 20 s default. It now never expires, as on the real client. A request without `HttpTimeout` has no timeout either. Before, it fell back to 20 s.
  - `MosaicTile.requireInteraction()`, an internal method only tests used (Rule 13.3), is removed. The tests find the node by its tag through the session's compose test rule.
- **`mosaic-server-test` dead branches rewritten (2026-12-21), behavior unchanged:**
  - `?.`/`?:` on values that are never null: the saved-state registry is now `lateinit`, `beforeFirstRequest` is `lateinit`, and an event's trigger is read straight from its JSON.
  - The window grows through a tracked side.
  - The chunk loop is a `while`.
  - The deep link uses `emit`, so it no longer has to check a `tryEmit` that could not fail.
  - The record switch uses `equals("true", ignoreCase = true)`.
  - The session builds the tile's display name, so `replaceFirstChar` is gone.
  - The unused `MosaicTile.id` is removed.
  - `assertEnabled`/`assertDisabled` read the first clickable node, without the `SetText` alternative: text fields are clickable too, which the disabled `TextField` test shows. The showroom text says so.
  - The module does not generate a `Res` class (`generateResClass = never`): it has no resources.
- **Failure seen once, cause found (2026-12-21):** in one full `mosaic-server-test` run, `ScreenshotTest` "a recorded capture matches itself on the next run" failed with "The app showed no screen within 15000 ms of starting. Requests: (none)".
  - **The cause is the Mac's idle sleep.** The power log (`pmset -g log`) shows the machine sleeping from 12:30:33 to 12:31:42 (69 s), on battery with the display off. The class started at 12:30:33 and took 70.4 s, against 4.5 s in every other run.
  - **Reproduced:** stopping the test process with `kill -STOP` for 20 s at the start of `start()` gives the same message.
  - **Ruled out:** a leak in the suite. 300 starts in a row, alone and after the whole suite, all passed, with the thread count steady.
  - **Fix:** the session's real-time waits (`start`, `waitForIdle`, `waitUntil`) measured their deadline with `System.currentTimeMillis()`, which jumps after a sleep or a clock adjustment. They now use `System.nanoTime()`, a monotonic clock.
  - **Not checked on this machine:** that `nanoTime` also leaves out the time asleep. The maintainer closed the investigation without that check.
- **`mosaic-client` common tests (2026-12-21, task 3.1, the recommended option followed while the maintainer was away):**
  - **Harness copied, not shared:** `mosaic-client/src/commonTest/.../test/support` holds an internal copy of the renderer harness (`renderTile`) and of the restoration harness. `mosaic-server-test` is unchanged, and no new artifact is published. The Ktor `MockEngine` dependency moved to `commonTest`.
  - **One `runComposeUiTest` per test:** on Wasm `runComposeUiTest` returns a promise, so a test must return it, with every assert inside. A test that called it from a block body passed without checking anything. This was confirmed with a sabotaged assert in `ChildPositionRenderersTest`, which passed in the old form and fails in the new one. `setContent` runs once per test, so variants are compared by swapping the tile inside the same test:
    - `renderTile` returns a function that replaces the tile shown; the new tile starts with fresh state (`key`).
    - `TileSwitcher` and `tileTest` wrap that so each test stays one `tileTest { … }`.
    - `measureEach` renders a list of tiles in turn and hands every measure to `verify`.
    - `anyTileRenderer` shows tiles of different kinds through the child renderers.
    - A sabotaged switcher (the tile never replaced) makes 6 of the 13 date picker tests fail.
  - **Web resources:** Karma does not serve `kotlin/composeResources`, so every Material Symbols icon rendered as its fallback text. `karma.config.d/compose-ui-test.js` serves them and raises Mocha's 2 s timeout to 60 s, the limit of `runComposeUiTest`. The browser loads fonts and images asynchronously. `awaitWebResources()` (expect/actual) is therefore a real wait on Wasm, until three consecutive captures match, at most 10 s, giving the event loop back between them. On the other platforms it returns at once. This is the one deviation from virtual time (Rule 13.4), and it applies to browser IO only.
  - **Application tests off Wasm:** `DeepLinkNavigationTest`, `NestedDepthNavigationTest` and `StateRestorationTest` start the whole `MosaicApplication` and wait with `waitUntil`, which in the browser is a synchronous busy wait that blocks the thread the app needs to load its storage and graph. The `wasmJsBrowserTest` task excludes `dev.catbit.mosaic.client.application.*`. These tests run on JVM, Android and iOS.
  - **Android:** the Robolectric test base has `@GraphicsMode(NATIVE)` (captures were empty without it) and initializes FileKit Core by hand, since App Startup does not run. `MosaicHeadersPluginTest` stays in `jvmTest`: on Android the `Platform` object needs `Build.VERSION.RELEASE` and the Koin `Context`.
  - **Platform-neutral asserts:** `encodeToString<TileSchema>` resolves the interface serializer by reflection only on the JVM, so tests use `PolymorphicSerializer(TileSchema::class)`. The date picker test finds the selected day by its parts, not by the US label, because the iOS simulator formats "Friday, 17 May 2024".
  - **Framework bug found and fixed (approved by the maintainer):** `CancellableEventsHolder.cancelEventsOwnedBy` removed entries from the map while iterating its `entries`. On Kotlin/Native that throws `ConcurrentModificationException` and leaks the second job; the JVM tolerates it. The method now iterates a filtered copy. `MosaicScreenStateHolder.onStop()` calls it. The unchanged `CancellableEventsHolderTest` had hung on iOS.
  - **Android failures of the second round (2026-12-21, fixed at the maintainer's request):**
    - `StyleBlurRendererTest` rendered twice in one test. JVM, iOS and Wasm accept a second `setContent`; Android refuses it. It now goes through the tile switcher.
    - On Android a popup is a window of its own. Three tests read a popup in the coordinates of the main window:
      - the menu offset, measured with `boundsInWindow`, which is relative to the popup's own window;
      - the search bar dropdown, a capture of the popup compared with the field;
      - the search bar suggestion, clicked at a fixed point.
      They now measure on screen (`positionOnScreen`), and the suggestion is clicked through its tile id.
    - A tap outside a popup reaches it on Android as an `ACTION_OUTSIDE` event that the system sends and a host test never does. The test helper `tapOutsidePopup` (expect/actual, test source sets only) delivers that event to the popup window on Android, and taps the main window on the other platforms. The menu and tooltip tests use it; each also checks that nothing is dismissed when dismissing is turned off.
    - `AnimationControllerTest` "the spec delay runs at the start of every iteration" asked for the progress within 12 ms, less than one 16 ms frame. Android rounds the test clock to a frame differently. The tolerance is now two frames, and the later asserts still check the delay of each iteration. Moving the delay into the `tween` was tried and reverted: it only moves the one-frame lag to the other platforms.
  - **Android captures that showed only the window background (27 tests, resolved 2026-12-21).** Earlier notes blamed "the third heavy test"; probing showed two separate causes, neither in Mosaic:
    - **Single-line text fields on SDK 37 (20 tests).** With Robolectric 4.18.1 on SDK 37, the default because it follows `compileSdk`, the first single-line `BasicTextField` of a process draws, and every later one draws nothing. Its ancestors' drawing is lost too, while siblings in other branches draw. It reproduces with a bare `BasicTextField(singleLine = true)` and no Mosaic code. Multi-line fields, horizontally scrolled text and SDKs 34–36 draw normally. The tabs, sliders, pickers and navigation tests failed because an earlier test in the same process had drawn a text field. The Android host tests now run on SDK 36 (`src/androidHostTest/resources/robolectric.properties`, with the reason); move it up when Robolectric fixes SDK 37.
    - **Capturing another window's root (7 tests).** On Android a dialog or popup is a window of its own, and `captureToImage` on that window's root node returns the main window's pixels in those bounds, on every SDK. Capturing the `isDialog()`/`isPopup()` node returns the dialog's or popup's own pixels, on all four platforms. The time picker, date picker and dropdown tests capture that node now.
    - Android: 547/547.
- **3.2 engine, decisions (2026-12-22, approved by the maintainer):**
  - **Bug fixed:** `TilesManager.removeTile(tileId, groupingTileId)` named the child in its "No tile with id … found" error when the group was missing; it now names the group, like the other five group operations. `TilesManagerTest` checks all six.
  - **Dead code removed, breaking, no deprecated alias:** `EventManager.triggerEvents` had no caller, so `EventManager.attachTilesEventHolder`, the `TilesEventHolder` interface and `getEventsByTrigger` on `TilesManager`, `TileHolder` and `ScreenTileHolder` went with it. Their KDoc said they ran screen-level triggers such as `onDisplay()`; those go through `TileRenderingScope.triggerEvent`, fired by the screen tile's renderer. `architecture.md` says so now.
  - **Browser history binding moved to platform code:** the block of `MosaicApplication` that binds navigation to the browser history only ran on Wasm (`platformBrowserApi()` is `null` elsewhere), and Kover measures only the JVM and Android. It is now `BrowserHistoryBinding`, an `expect` composable whose Wasm `actual` holds it (tested in 4.3); the other `actual`s do nothing.
  - **Previews removed:** the two `@Preview`s of `MosaicApplication` were the only ones in the modules. Kover excluded the annotated functions but not the lambdas inside them, which compile to separate methods. The loading and failure screens are tested by `ApplicationStartupTest`. With no preview left, the client's preview tooling dependencies and the Kover `@Preview` exclusion are removed.
  - **Test support:** `mosaicTestKoin()` builds the client's real Koin graph (`MosaicModules`) with a `RecordingLogger`, for engine tests that need real holder builders, runners and serializer.
  - **Unused default removed:** `EventManager.runEvent` and `runEvents` took `data: Any? = null`, but every caller passes `data`, and `EventManager` is not in the Koin graph, so a host never calls it. The default is gone; `originTileId` keeps its default, which `EventRunningScope` relies on.
  - **Unreachable branch removed:** `NavigationLinkHandler.resolveLink` read the nullable `resolver` field, so its `when` had a `null -> null` case. It is only called after a resolver exists: `startWith` has just built one, and `receive` holds the link while there is none. The resolver is now passed in as a non-null parameter, and the branch is gone. Behavior is unchanged; `NavigationLinkHandlerTest` covers both paths and the held link.
  - **More test support:** `TestScreen` builds a screen's `MosaicScreenStateHolder` the way `MosaicScreen` does, through the Koin factory after registering its extras. `ScriptedEvent` with `scriptedEvents(onBuild, script)` is a custom event as a host would add one, so the scopes a custom runner or holder builder gets are tested from that side.
  - **Dead types removed:** `LazyColumnRenderingScope` and `LazyRowRenderingScope` (in `foundation/models`) were not referenced anywhere; their own KDoc said so. Both files are deleted.
  - **Browser binder tests moved to common code:** `BrowserNavigationBinderTest` and `FakeBrowserApi` were in `jvmTest` because they used `runBlocking` with real delays. They now use `runTest` with virtual time and run on the four platforms. The old reload test stood on the `base` entry, so it never took the reload path; it now reloads on the top entry. New tests cover a chronological reload and a nested navigator that registers with or without a move.
  - **Compose skip lines:** in a composable with default parameters, the declaration line holds Compose's `skipToGroupEnd`, which runs only when a parent recomposes and the composable is skipped. That happened for `MosaicTheme`, `MosaicScreen` and `MosaicApplication` only. Their tests now recompose the parent and check what the skip guarantees: the screen keeps its state, the theme keeps its colors, and the app does not load the graph again.
  - **Unused `where` default:** `TileHolder.addChild`'s `where = InsertionPosition.End` had no caller relying on it (both `TilesManager.addTile` overloads pass it), so it was removed, in line with the `EventManager` `data` default. `addChildren` keeps its default: both `replaceTiles` overloads rely on it.
  - **Local providers:** `LocalProvidersTest` pins what the KDoc promises: `LocalTileRendererManager` and `LocalScreenTilesBroadcastChannel` fail with their own message outside a Mosaic screen, and `LocalGridScope` is `null` outside a `Grid`.
  - **`when` throws inside composables.** For an exhaustive `when`, the compiler emits `throw NoWhenBranchMatchedException()`, which cannot run. Kover's filter drops it in plain functions; inside a `@Composable` it does not. JaCoCo does not drop it either (measured on `mosaic-client`: the two lines stay missed and line coverage falls from 55.2% to 50.0%). Fix, approved by the maintainer: a `when` that only computes a value moves to a plain function (`MosaicTheme`: `ColorMode.isDark(systemIsDark)`); a `when` that picks a composable becomes a plain function returning the composable lambda (`MosaicApplication`: `contentFor(...)`), keeping exhaustiveness. Both lines left the report. The earlier count of 48 lines in 27 files was wrong: crossing every `NoWhenBranchMatchedException` in the JVM bytecode with the report shows the other 45 sit in functions or branches with no test yet (their neighbouring lines are missed too). Each is checked again when 3.3–3.5 cover it, and gets the same rewrite only if the throw is the one line left.
- **3.3 data layer (in progress).**
  - **Real storage in common tests:** `withTestStorage` gives each test the client graph over the platform's real storage, with a database of its own (a fresh application id) and the storage migration run first. Like `MosaicApplication`, it starts the graph as the global Koin context: Android's `Platform` reads `Context` from it, and `platformTestModule` supplies the `Context` the host app would. On the JVM, `PlatformUiTest` points `FileKit` at a temporary directory. Two test-only build changes make the real database run: Karma sends COOP/COEP (SQLite over the origin's private file system needs a cross-origin isolated page, as the PWA's service worker provides), and `androidHostTest` adds the JVM build of `sqlite-bundled`, which carries the host's native library for Robolectric.
  - **Network boundary:** `FakeServer` answers the graph's `HttpClient` through Ktor's `MockEngine`; the configuration `MosaicModules` adds (timeouts, content negotiation, headers plugin) stays real.
  - **Bug fixed (approved):** `MosaicNetworkImpl` decoded responses with `Result.map`, which does not catch, so a `2xx` body that did not decode threw out of `getInitialGraph`/`getVersion`/`getScreen` instead of failing the `Result`. The repository's fallback to a cached graph or screen never ran: with a valid cache, an incompatible answer made startup fail. Now `mapCatching`.
  - **KDoc fixed (approved):** `getVersion` claimed a short timeout and not blocking the graph; it uses the default timeouts and the graph waits for it. `hasInternetConnection` claimed a captive-portal endpoint; it GETs `<baseUrl>/version` for 5 seconds and only a `2xx` counts.
  - **Web transfers (approved, option kept by the maintainer):** downloads and uploads on Wasm stay on `XMLHttpRequest`, so the browser's only thread is not held by Ktor reading the body (Wasm has no `Dispatchers.IO`; the Ktor 3.4 change that runs `HttpStatement` blocks on the engine dispatcher does not help a single-threaded target). They now carry the same `x-mosaic-*` headers, read from the client through `HttpClient.mosaicHeaders()` (the plugin registers its header provider in the client's attributes), and the same default request timeout, `DefaultRequestTimeoutMillis` (20 s), shared with `MosaicModules`. Before, they sent neither, and without a timeout of their own they never timed out.
  - **Repository and files over the real storage:** `MosaicRepositoryTest` and `MosaicFileSystemTest` run in `commonTest` against the real database and files root (`withTestStorage` empties the root before each test), so the JVM-only `FileRepositoryTest`, built on a `java.lang.reflect.Proxy`, is gone. The storage migration stays in `jvmTest`: only the JVM has an old layout to migrate.
  - **Unreachable branch simplified:** in `StorageMigration.migrateFiles`, `backend.list(legacyRoot) ?: return true` could never take the `null` side (the new files root is created inside the old root before the listing). It is now `.orEmpty()`, with the same result.
  - **Host extensions in the DI:** `HostExtensionTest` registers a tile and a trigger the way a host app does (`tileDefinitions`, `eventTriggerDefinitions`), decodes them from server JSON through the graph's `MosaicSerializer` and renders the tile, whose trigger runs its event. `mosaicTestKoin` and `TestScreen` take those two lists.
  - **Left for later:** the use cases are thin pass-throughs that the event runners call, so they are covered in 3.4 through the events. The default `{}` callbacks of the network and repository transfer methods only run when a transfer succeeds or reports progress, which is a platform `actual` (4.x). So do the calls into `downloadPlatformFileToPublicStorage` and `uploadPlatformFile` (on the JVM the first writes to the user's Downloads folder, on the web both go through `XMLHttpRequest`), `openExternalLink` and the Room database constructor.
  - **TTL fixed (approved):** the repository used the `ttl` backwards: while it was in the future it asked the server, and once it had passed it served the cached copy forever without asking, so a short `ttl` froze a screen. Now a cached graph or screen whose `ttl` is in the future is returned without a request (a screen served this way still consumes the staged network parameters, which are part of its cache key). Without a `ttl`, with an unreadable one or an expired one, the server is asked; the fallbacks are unchanged (the graph falls back to the cache on any failure, a screen on any failure except an error response). A screen without a `ttl`, the common case, behaves as before. KDoc (`Graph`, `Screen`, `GraphResponse`, `ScreenResponse`, `GetScreen`, `RefreshScreen`), the catalog, the `mosaic` and `mosaic-server` skills, `architecture.md` and the showroom (the mechanism page, the `DropCaches` callout, the `GetScreen`/`RefreshScreen` notes) were rewritten and the pages checked in the Wasm client at 1440x900 and 390x844.
  - **Successful downloads go to 4.x:** they exercise each platform's `actual`; on Wasm they do not pass through `MockEngine`.
- **3.4 event runners, one category per commit.**
  - **Harness:** `EventHarness` (commonTest) is a real screen whose `ScriptedEvent`s record each run with the incomingData it got; children named `onSuccess`/`onFailure` show which trigger fired and with what data, and the runtime observer lists every trigger fired even when nothing listens.
  - **Category `event` (CancelEvents, RunCancellableEvents, RunEvents, TriggerEvent, UpdateEvents).**
    - **Bug fixed (approved):** `runSafely` caught `CancellationException`, and the `EventManager` runs every event through it. A cancelled job (`CancelEvents`, a new job under the same id, `tieToScreenLifecycle`) logged the cancellation as an error and went on with the next events of the list, and a chain on a screen leaving the back stack did the same. `runSafely` now rethrows a cancellation; the chain stops where it was cancelled. Suites after the change: client JVM 903, Android 787, iOS 787, Wasm 772, core 1044, server-test 215, sample-server 66, no failures.
    - **KDoc fixed (approved):** `TriggerEvent` promised `OnFailure` with the `Throwable` when the target throws; the event manager catches and logs what an event throws, so `TriggerEvent` fires `OnSuccess`. `OnFailure` only happens for an unknown id. Schema and builder KDoc, catalog, skill and showroom updated.
  - **Category `tiles` (AddTiles, CheckIfTileContainsChildren, GetTileChildrenCount, ReloadLazyTiles, RemoveTiles, ReplaceTiles, UpdateTiles, WipeTiles).** No defect. Docs completed: RemoveTiles, ReplaceTiles and WipeTiles on a tile with no children list change nothing and fire OnSuccess, as AddTiles already said; KDoc, catalog, skill and showroom now say it for the three.
  - **Category `data` (CheckForReceivedData, EvaluateData, GetData, ProcessData, RemoveData, SendData, TransformData, UpdateData).** No defect, no divergence.
    - **Harness:** `eventTest(storage = true)` runs the screen over the real platform storage as `withTestStorage` does (own database, migration run, global Koin); classes using it extend `PlatformUiTest`. The data runners take the database use cases up front, so even a holder-only update needs the storage ready, as in the app. `runToEnd` waits for the runtime's `onEventFinished` of the event, since these runners leave the main thread on `Dispatchers.IO`. A failing database is the `FakeMosaicRepository` bound in place of the real one.
    - **EvaluateData:** every operation is checked by a table of value, operation and expected answer, including a value of the wrong type.
  - **Category `time` (StartCountdownTimer, StartTimeLoop).** No defect. Doc made precise: the last tick of a countdown is `step` only when `initial` is a multiple of it, otherwise the first value above it, and an `initial` below `step` fires only `OnTimeFinish`; the showroom page already said so, the KDoc, catalog, skill and a callout now do too.
  - **Category `theme` (SetTheme, ResetTheme, SetColorMode).** Defect, fixed with approval: `String.toColor()` only checked that the text was hex, so a hex of another length (`#12`, the CSS short form `#FFF`, more than 8 digits) became a raw ARGB number, against the `ColorSchema.Hex` and `SetTheme` contract of 6 or 8 digits or `Color.Unspecified`. It now returns `Color.Unspecified` for any other length; the showroom text that described the raw-number reading was rewritten.
  - **Categories `menu`, `popup`, `pull_to_refresh` (ToggleMenu, TogglePopup, StopRefreshing).** No defect, no divergence. The three only change the tile holder's state, so they are tested without a UI: the flip or the stop, a tile of another type ignored with `OnSuccess`, and `OnFailure` with `TileNotFoundException` for an unknown id.
  - **Category `navigation` (Navigate, NavigateClearingStack, NavigateUp).** Two divergences, settled with Rodrigo. (1) The docs said `null` values are dropped from `incomingData` and `data` alike; only the map-shaped `incomingData` loses them, while a `null` inside `data` makes the event fail to decode (the DSL does not compile one). The docs now say so. (2) `Navigate` used the controller's default `launchSingleTop = true` without exposing it, so navigating to the screen on top did nothing (no push, no `popUpTo`, no new data) while the docs said the destination is always pushed. `NavigateEventSchema` gained `launchSingleTop` (default `true`, the old behavior), wired through the DSL and the runner, with a showroom card; a `popUpTo` target missing from the stack popping nothing is documented too.
  - **Category `system` (BroadcastToSystem, CheckIfHasInternetConnection, DropCaches, OpenExternalLink).** No defect. `OpenExternalLink` opens a real browser on JVM and iOS, so its test lives in `androidHostTest`, where Robolectric records the `ACTION_VIEW` intent and `ActivityHolder` without an activity gives the failure branch; the other platforms' `openExternalLink` actuals stay in 4.x. `CheckIfHasInternetConnection` runs with the global Koin context (`storage = true`), as the app does: Android's `Platform` reads the `Context` from it for the Mosaic headers, and without it the request never left, so the not-connected tests passed for the wrong reason until they also asserted the request reached the server. The schema KDoc now says what the check is (`GET {baseUrl}/version`, 5 s), as the catalog already did.
  - **Category `security` (RequestPermission).** No defect. The runner is tested over a `PermissionManager` that records the request and gives each of the three outcomes; that interface is the OS boundary, and each platform's real manager is left to 4.x.
  - **Wasm storage teardown (found with the `screen` category).** Two defects outside Mosaic's runtime logic, fixed with approval. (1) Room 3's `close()` busy-waits on the browser's only thread for the invalidation refresh every write launches, so closing right after a write froze the page; the test teardown now takes the single web connection before closing (`closeWhenIdle`). (2) Room never terminates the SQLite `Worker`, and past ~120 live workers SQLite cannot open a database; the worker is now a Koin single terminated on `stopKoin`. With both, the full Wasm suite runs to the end (it used to stop at 571 tests). The worker's `close` also ignored id 0 (a truthiness check); fixed in `@catbit.dev/sqlite-wasm-worker` 1.0.1 and covered by `SqliteWasmWorkerTest`.
  - **Category `screen` (ChangeScreenState, GetScreen, RefreshScreen).** No defect; one documentation gap, filled. A `GET` that carries a body (its own or a staged one) fails with `GetRequestWithBodyException` before anything is sent, and the staged parameters are still cleared; that was documented for `SendNetworkRequest` only, so the KDoc, catalog, skill and showroom of `GetScreen`/`RefreshScreen` now say it, and both pages demo it. The tests run over the real storage and a `MockEngine` server (`ScreenServer.kt`): request shaping, navigation arguments, staged parameters, the cache fallback and `ttl`, status listeners, and the screen states. `OnDisplay` (fired by `ScreenTileRenderer` each time a state is shown) is left to the renderer tests in 3.5. Running this category on Wasm is what exposed the storage teardown defects above.
  - **Category `scroll` (ScrollColumnTile, ScrollRowTile, ScrollPagerTile).** No defect, no divergence. The three runners only publish a command on the screen's broadcast channel and fire `OnSuccess`, so their tests listen to that channel the way a mounted tile does: each `Where` becomes the matching command with the event's `tileId`, `smoothly` reaches every target, `incomingData` is ignored and `OnSuccess` fires with nothing listening. How a `Column`, `LazyColumn`, `Row`, `Pager` or `Carousel` reacts to the command (pixel offset or index, clamping) is the receiving tile's behavior and is tested with its renderer in 3.5.
  - **Category `animation` (PlayAnimation, PauseAnimation, ResumeAnimation, StopAnimation, SeekAnimation).** No defect, no divergence. Same shape as `scroll`: each runner publishes its command on the screen's channel and fires `OnSuccess`, so the tests listen there (the `listen` helper moved to `test/support`) and check the command, the defaults (`fromStart` true, `reverse` false, `speed` 1, `reset` true), that `incomingData` is ignored and that `OnSuccess` fires with nothing listening. The documented edge cases (a `fraction` clamped to 0..1 or not a number, a `speed` of zero or less) are applied by the animated tile, not the runner, and are tested with `AnimatedTransform` in 3.5.
  - **Category `overlays` (Display/Dismiss of Dialog, BottomSheet, ModalBottomSheet, Snackbar, NavigationDrawer).** One defect and one feature, both approved. Defect: `OnDisplay` callbacks lived in the app-wide `OverlayDisplayCallbackHolder`, keyed by kind and id, so a second `Display` of the same id before the first overlay composed replaced the first callback and its failure then cancelled it; the first overlay never fired `OnDisplay` (seen on the four platforms). Feature: the three `Display` events of overlays with an id fire `OnDismiss` once the overlay has left the screen by any path, a new state of the screen included. Both are one change: the callbacks are kept by `ScreenTileHolder` with the overlay, under a random `instance` that the renderer reports back with `OnOverlayDisplayed`/`OnDismissOverlayFinished`, so a late report of an earlier overlay never reaches a newer one under the same id; `OverlayDisplayCallbackHolder` is gone. The callbacks run after `TilesManager` published the new state, so an `OnDismiss` child can display the same id again; `TilesManager.setup` makes the previous holder's shown overlays fire `OnDismiss`. False positives are guarded by tests seen failing under sabotage: never for an overlay that was not shown, never twice, not for a failed display, not again when the screen leaves the composition and comes back. `mosaic-server-test` records it as a trigger of the `Display` event (`TimelineTest`). A showroom text was wrong before this change and is corrected from what the Wasm client showed: a `DismissDialog` chained on another's `OnSuccess` still finds the closing dialog and succeeds. Snackbar and drawer runners only broadcast, tested like `scroll`.
  - **Category `file` (SaveFile, GetFile, ListFiles, DeleteFiles, OpenFilePicker).** One defect, fixed with approval: `OpenFilePicker` caught `CancellationException`, so cancelling the event while the picker was open fired `OnFailure`. The runner now uses `runSafely`, which lets a cancellation through; `cancelDuring` in `EventHarness` tests it, here and in the next two categories. One documentation divergence, fixed: deleting the root deletes only the files directly in it, as the `client-file-storage` spec says, while the KDoc, catalog, skill and showroom said every file. The system pickers only exist outside the app, so `OpenFilePicker` is tested in `androidHostTest`, where `SystemPicker` answers the activity-result request FileKit sends; the other platforms' pickers are FileKit's.
  - **Category `image` (TakePicture, GetImageFromGallery).** Same cancellation defect as `file`, same fix. The compression library had several more, so it was replaced (decided by the maintainer).
    - **What was wrong with `cmp-imgcompress` 0.0.3:** on Desktop every compression failed (`NoSuchMethodError`, built against an older Skiko), on iOS it returned the original bytes, `downscaleOnly = false` did not enlarge, `maintainAspectRatio = false` did nothing, and `maxLongEdgePx = null` meant 2560 on three platforms. 0.0.4 fixes only iOS. No alternative covers the four platforms: FileKit does not compress on the web nor write WebP, Kompressor and Komig are Android and iOS only, ImageKodec is five months old and built with Kotlin 2.5.
    - **Mosaic's own compressor:** `compressImage` holds the size rules and the target-size search in common code; `decodeImage` is `Bitmap` on Android and Skia on the others, in a new `skikoMain` source set. The browser's canvas was discarded because Safari cannot write WebP with it. The EXIF orientation is applied on every platform. `byTargetSize` now gives the best quality that fits, or quality 0 when none does.
    - **Removed, breaking:** `toCompressionConfig`, `toResizeOptions` and `sniffImageMimeType`, public extensions that exposed the library's types or had no caller left.
    - **Tests:** `ImageCompressionTest` (common) checks every contract by the size and the pixels of the result, the eight EXIF orientations included. `TakePicture` runs over a fake `CameraManager`, the OS boundary; `GetImageFromGallery` runs in `androidHostTest` with `SystemPicker`.
