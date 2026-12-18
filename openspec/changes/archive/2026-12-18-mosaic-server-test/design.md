# Design

## Context

See proposal.md for the motivation. What the code offers today (read, not assumed):

- The client already runs offscreen in tests: `runComposeUiTest` on Desktop (`compose.uiTest` and `compose.desktop.currentOs` in the `jvmTest` source set of `mosaic-client`). `RestorationHarness` mounts the real `MosaicApplication` and implements save, process death and restore; `TileRendererTestHarness` renders one tile; `FakeMosaicRepository` replaces `MosaicRepository`. All are `internal` to the test source set, so no other module can use them.
- The client's HTTP goes through one `HttpClient` that `MosaicModules` takes from Koin (`single<HttpClient>` per platform) and wraps with timeout, content negotiation and `MosaicHeadersPlugin` before building `MosaicNetworkImpl`. A host can override that binding through `additionalKoinModule`, and `ktor-client-mock` is already used in `mosaic-client` tests.
- `MosaicRepositoryImpl` (network, Room database, file system) sits on top. `FakeMosaicRepository` cuts everything below the repository, which means caching, headers, decoding and file storage are never exercised.
- The `x-mosaic-*` headers come from the `Platform` `expect object`, which a test cannot replace.
- The backend side has `mosaic-server` (DSL, JVM, tests on JDK 21) and the sample server is Ktor.

## Goals / Non-Goals

**Goals:**
- The whole real client below the UI, including repository, network decoding, file system and database, runs in the test; only the HTTP engine, the clock and the platform seams are replaced.
- Deterministic tests: virtual time for everything the framework simulates, no real sleeping, no flakiness from animations.
- A public, stable, small API that a backend developer (or an agent following the skill) can learn from one page.
- The same harness code serves `mosaic-client`'s own tests, so it is not written twice and `kover-coverage` can build on it.

**Non-Goals:**
- Running on iOS, Android or Wasm runtimes, or driving real devices.
- Pixel-exact equality across operating systems and GPUs; goldens are per host with a tolerance.
- Simulating things the client does not react to.
- Changing production client behavior or the wire format.

## Decisions

### 1. Replace the HTTP engine, not the repository

The module supplies a Ktor `MockEngine`-based `HttpClient` through the Koin override, so `MosaicNetworkImpl`, `MosaicRepositoryImpl`, the headers plugin, serialization, caching and the database all run for real. A repository fake would be simpler but would hide exactly the bugs a backend developer needs to see (a payload that does not decode, a missing header, a cache that serves stale data).
Alternative considered: keep `FakeMosaicRepository` as the default. Rejected; it stays only as an internal helper for client unit tests that do not need the stack.

### 2. Server adapters: Ktor `testApplication` and lambdas

The engine forwards each request to a `Server` abstraction with two implementations. `ktorServer(module)` runs the developer's application in `testApplication` and relays requests to its test client (real routing, real JSON). `lambdaServer { graph(...); screen("id") { ... } }` answers from DSL lambdas and serializes with the framework serializer. Both produce JSON text, never schema objects, so a schema that fails to round trip fails the test.
Alternative considered: only lambdas. Rejected; most backends already have routes, auth and parameters worth testing.
`ktor-server-test-host` becomes an `api` dependency of the module so the developer does not need the version.

### 3. Virtual time with one clock the framework owns

The compose test clock (`mainClock`, `autoAdvance = false`) drives the UI, animations and effects. A `VirtualClock` owned by the session drives the simulated network and the timeouts: the transport suspends on `clock.delay(ms)`, which completes only when the test advances time or when `waitForIdle()` finds nothing else to do and jumps to the next pending timer. The two clocks advance together under one `advanceTimeBy`.
Why not `kotlinx-coroutines-test` `runTest`: the client launches on real dispatchers (`Dispatchers.IO` in runners), which `TestCoroutineScheduler` does not control, so virtual time there would be partial and misleading.
Known hazard from this repository: a `runBlocking` broadcast on the test thread with `autoAdvance = false` deadlocks, because the broadcast channel has no buffer. Every helper that sends into the client runs off the test thread. The framework wraps this so developers never meet it.

### 4. Device simulation through the seams that exist

Size, density, orientation, font scale, dark mode, locale and insets are applied around the real `MosaicApplication` with the compose test window size, `LocalDensity`, `LocalConfiguration`-style locals and the client's own `MosaicColorMode`, the way `TileRendererTestHarness` already does for density. Window size class is derived from the dp size the same way the client derives it for `AdaptiveVisibility`. Rotation is a state change of the same inputs, not a recreation, so state survives.
`Platform` is an `expect object` and cannot be swapped, so the platform name, device and app version in the profile are written into the `x-mosaic-*` headers by the transport after the plugin runs (and the plugin's `appVersion` is set through the existing Koin value). If a client code path reads `Platform` directly for behavior, it is listed as a finding rather than worked around.

### 5. Disk, permissions, camera, connectivity

Files and database already sit behind `MosaicFileSystem` and a Room database. The session binds an in-memory (or temp directory) file system whose writes are charged against the quota, and a database in a temp directory that is deleted on close, both through the same Koin override. Permissions, camera and connectivity are read through the client's own abstractions; the first implementation task reads exactly where each event asks and lists what is injectable. Memory is only added if that reading finds a reaction to it.

### 6. Public surface and module layout

`mosaic-server-test` is a JVM module that depends on `mosaic-core`, `mosaic-server` and the JVM target of `mosaic-client`, and re-exposes `compose.uiTest` as `api`. The shared harness classes move out of `mosaic-client/src/jvmTest` into a `testFixtures`-style location the client's own tests also consume, so there is one implementation. Entry point is a single function, `mosaicTest(server, device, network) { ... }`, with a receiver that has only the verbs in the spec; internals stay `internal`.
Alternative considered: ship it as a `jvmMain` of `mosaic-client`. Rejected; it would put `compose.uiTest` and Ktor test dependencies on every consumer of the client.

### 7. Screenshots

Capture uses compose ui-test `captureToImage` at the profile's size. Goldens live under `src/test/resources/mosaic-goldens/` of the consumer, named by test. Comparison is a per-channel threshold plus a ratio of differing pixels. Record mode is the `MOSAIC_RECORD=true` environment variable or the `mosaic.record=true` system property of the test JVM (Gradle does not forward its own `-D` options to the test JVM, so the variable is the documented switch). Text rendering differs across hosts, so the docs say goldens are per operating system and recommend recording in CI.

### 8. Server-only utilities live in the same module

They have no client dependency and are exposed as plain functions so a test can use them without a session. They reuse `MosaicSerializer` and the `BuiltInTriggerRegistry` KSP output, so they stay in step with the framework with no second table.

### 9. Seams read in code (task 1.1)

Every line below was read in `mosaic-client` (compose 1.13.0, ktor 3.6.0, koin 4.2.2, filekit 0.16.0 in `gradle/libs.versions.toml`).

**Koin overrides a host can make.** `MosaicApplication` loads `MosaicModules(...).modules`, whose last entry is `dependencyInjectionConfig.additionalKoinModule`, after `platformModule`. A binding of the same type there replaces the framework one. On JVM `platformModule` binds `HttpClient` (`HttpClient(OkHttp)`), `PermissionManager` (`JvmPermissionManager`, always `Granted`), `CameraManager` (`JvmCameraManager`, opens a Swing webcam dialog) and `MosaicRoomDatabase` (Room at `StorageMigration.databasePath()`). `dataModule` binds `MosaicFileSystem` (`MosaicFileSystemImpl`, public, constructor public) and builds `MosaicNetwork` from `get<HttpClient>().config { HttpTimeout(20 s), ContentNegotiation, MosaicHeadersPlugin }`, so an overridden `HttpClient` still gets the framework's timeout, JSON and headers. `StorageMigration` is `internal` and cannot be replaced from another module.

**Files and database location.** On JVM, `StorageLayout` reads `FileKit.filesDir` on every access (getter), and `PlatformFileHandler.root` reads `StorageLayout.filesRootPath` on every access too. `PlatformWrapper` only calls `FileKit.init(applicationId)` when FileKit is not initialised yet. So a session isolates files and the database by initialising FileKit on a temporary directory before mounting the app and by using a unique `applicationId` per session (the database name is `${applicationId}_database.db`; the legacy-migration source is `user.dir`, which has no file of that name). No production change. Whether FileKit 0.16.0's JVM `init` accepts a files directory is checked by compiling it in task 1.2.

**Disk.** Every file event and `DownloadFileToDisk` (`fileSystem.saveFileStreaming`) go through the `MosaicFileSystem` binding, so a quota-charging decorator over `MosaicFileSystemImpl` covers saved files and downloads. A full disk is recognised by `Throwable.isInsufficientDiskSpace()` (message markers such as "no space left"), so the decorator throws an `IOException("No space left on device")`. The Room database has no such seam; the quota reaches it through SQLite's `PRAGMA max_page_count`, set from the space left when the session opens the database (override of `MosaicRoomDatabase`), which fails writes with SQLite's own "database or disk is full".

**Permissions and camera.** `RequestPermissionEventRunner` and `TakePictureEventRunner` take `get<PermissionManager>()` and `get<CameraManager>()`. Both are overridden by the session; the camera is always overridden, because the JVM one opens a window. `CameraManager.takePicture` throwing is the documented "camera cannot be used" path (fires `onFailure`).

**Connectivity.** `CheckIfHasInternetConnectionEventRunner` calls `MosaicNetwork.hasInternetConnection()`, which is a `GET $baseUrl/version` with a 5 s timeout through the same `HttpClient`. Connectivity is therefore simulated in the transport (connection failure for every request while off), separately from the network profile's own offline switch.

**Memory.** No code in `mosaic-client` reads available memory or reacts to memory pressure (searched for memory/trim/low-memory readers; only in-memory stores and `ToMemory` downloads exist). So no memory API is added (task 5.3).

**`Platform`.** Only `MosaicHeadersPlugin` reads `Platform` in `mosaic-client`; no behavior depends on it. The plugin `append`s the headers in `onRequest`, so the transport sees them and rewrites `x-mosaic-platform-name`, `x-mosaic-screen-size`, `x-mosaic-screen-density`, `x-mosaic-locale` and `x-mosaic-dark-mode` from the profile before recording and forwarding. `x-mosaic-app-version` comes from `MosaicApplication(appVersion = ...)`, which the session passes from the profile. Finding to report: on JVM `Platform.device` and `Platform.darkMode` run `Runtime.exec(arrayOf("sysctl -n hw.model"))`-style calls with the whole command line as the program name, which cannot start, so they always fall back to `"Unknown JVM Device"` and `"false"`, and each request pays a failed process spawn.

**Window size class.** `AdaptiveVisibilityTileRenderer` reads `currentWindowAdaptiveInfoV2().windowSizeClass` and compares with the `WindowSizeClass` `*_LOWER_BOUND` constants. The session drives it by providing the window size (`LocalWindowInfo` container size) and constraining the content to the profile's dp size; rotation swaps that state, so the composition is kept.

**Dark mode, font scale, locale, insets.** `MosaicTheme` resolves `SYSTEM_DEFAULT` with `isSystemInDarkTheme()`; the session provides the desktop system theme local when compose exposes it, and otherwise reports it as a finding rather than calling `MosaicColorMode.setMode`, which is what the `SetColorMode` event changes. Font scale goes through `LocalDensity(density, fontScale)`. No client code reads a locale outside the header; compose components that format dates use the JVM default locale, which the session sets for its duration and restores. Insets: renderers read `WindowInsets` (`StyledWith`, app bars, navigation bars, `MenuTileRenderer`), which are zero on desktop and have no public override in compose desktop; the profile keeps the field for the headers and documents that insets do not reach layout, reported as a finding.

**Timeline.** No existing hook observes events or triggers: `EventRunnerManager` only logs at DEBUG, `EventRunningScope.onTrigger` filters `triggerOwner.events` and calls `eventManager.runEvent`, and `TileRenderingScope.triggerEvent` sends a `UIEvent.EventSchemaHolderUIEvent`. Recording a timeline with the originating tile or event id needs a small optional observer in `mosaic-client`, looked up with `getOrNull` from Koin and called from those three places; absent, nothing changes. This is a production seam and is proposed to the maintainer before it is written.

**Saved data.** Plain and segmented data live in `MosaicRepository` (public) over the Room database. Reading uses the running app's `MosaicRepository`. Seeding before start needs no seam: the transport holds the `/initialGraph` request until the seeds are written through the repository.

**Shared harness.** `RestorationHarness` (`Recreation`, `mosaicContent`, `recreate`), `FakeMosaicRepository` and `TileRendererTestHarness.renderTile` only use public client API (`MosaicRepository`, `NavigatorsHolder`, `MosaicNavigationConfig`, `LocalTileRendererManager`, `LocalScreenTilesBroadcastChannel`, `TileRenderingScope`). `MosaicApplication` starts a global Koin (`KoinApplication`), so sessions cannot run in parallel in one JVM.

## Risks / Trade-offs

- [Compose ui-test on Desktop needs a display stack or headless AWT] → the module's tests run with `-Djava.awt.headless=true` and the skill documents it. Found during the apply: on a headless JVM `Platform.screenSize`/`screenDensity` called `Toolkit`, which throws `HeadlessException`, so every client request failed. Fixed with the maintainer's approval (2026-12-17): both return `unknown` when `GraphicsEnvironment.isHeadless()`; documented in `MosaicHeadersPlugin`, the `mosaic-server` skill and the showroom's headers table.
- [Test startup cost of the full client] → one session per test class is not allowed (isolation), so measure and keep startup low; report the number in the task that implements it.
- [Opening the harness exposes internals that become API] → keep the public surface to the spec verbs, mark the rest `internal`, and cover the surface with the module's own tests.
- [Virtual time and real dispatchers can disagree] → the session waits for the client to be idle by observing its own loading and busy state before jumping the clock; a test that never idles fails with a message after a bounded number of real milliseconds rather than hanging.
- [Goldens flake across hosts] → tolerance, per-OS goldens, record mode.
- [A client path reads `Platform` or system state directly] → listed as findings in the final report, never worked around silently (project rule).
- [The sample server tests migrate and break] → they move one at a time and the old assertions are kept until the new ones pass.

## Migration Plan

Additive. Order: extract the harness and keep the client suite green, then build the module bottom up (transport, session, interactions, profiles, resources, screenshots, server utilities), then migrate the sample tests, then docs and skill, then publication wiring. Rollback is deleting the module and reverting the extraction; no runtime behavior changes.

## Open Questions

- Exact dependency coordinates and versions for `ktor-server-test-host`, `compose.uiTest` re-exports and Skia screenshot comparison: read from the version catalog and official docs during the first task, not from memory.

Resolved with the maintainer (2026-12-17):
- Timeline: add the optional observer to `mosaic-client` (public interface, looked up with `getOrNull`, called from `EventManager.runEvent`, `EventRunningScope.onTrigger` and `TileRenderingScope.triggerEvent`; no behavior change when absent).
- Shared harness: lives in `mosaic-server-test` as public support API; `mosaic-client`'s `jvmTest` depends on `project(":mosaic-server-test")`. Kotlin Multiplatform has no `testFixtures` source set.
- Insets and system dark mode: best effort with no production seam. Dark mode through the compose desktop system-theme local if it compiles, otherwise a finding; insets reach only the headers and the documentation, reported as a finding.
