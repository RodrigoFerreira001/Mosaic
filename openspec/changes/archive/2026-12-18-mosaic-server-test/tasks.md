# Tasks

## 1. Read the seams and extract the shared harness

- [x] 1.1 Read, in code, where the client asks for permissions, camera, connectivity, memory and `Platform`, how window size class is derived, and which Koin bindings (`HttpClient`, `MosaicFileSystem`, database) a host can override; write the findings into `design.md` Open Questions or Decisions and verify nothing is left as an assumption
- [x] 1.2 Create the `mosaic-server-test` module (build file, `settings.gradle.kts`, catalog entries for `ktor-server-test-host` and screenshot dependencies read from the official sources) and verify `./gradlew :mosaic-server-test:compileKotlin` passes
- [x] 1.3 Move `RestorationHarness`, `FakeMosaicRepository` and the render helpers out of `mosaic-client/src/jvmTest` into the shared location, keep the client tests using them, and verify the full `mosaic-client` jvmTest suite still passes with the same count

## 2. Transport and session core

- [x] 2.1 Implement the `Server` abstraction with the lambda adapter and the Ktor `testApplication` adapter, JSON text on both sides, and a test per adapter proving a payload round-trips and an unmatched route returns an error
- [x] 2.2 Implement the recorded-request log and the `x-mosaic-*` header assertions, with tests for order, query, body and unmatched requests
- [x] 2.3 Implement `mosaicTest { }` start, close and isolation (clean app per session, cleanup on failure), with tests for two sessions in one class and a failing session followed by a passing one
- [x] 2.4 Implement tile lookup by id and the visible, hidden, text and enabled assertions with the failure messages in the spec, and test every message

## 3. Driving and inspecting

- [x] 3.1 Implement click, long press, type and scroll, running through the real handlers, and test a click chaining into a request and a navigation
- [x] 3.2 Implement back, deep link opening, current screen and back stack, and test back, a declared deep link and the stack order
- [x] 3.3 Implement the events and triggers timeline and test the order of an `onSuccess` chain
- [x] 3.4 Implement saved-data read and seeding for plain and segmented data and test both directions
- [x] 3.5 Implement background, foreground, process death and restore on top of the shared restoration harness, and test restoring a two-deep stack

## 4. Virtual time, device and network

- [x] 4.1 Implement the `VirtualClock`, `advanceTimeBy` and `waitForIdle` with the bounded real-time guard, and test that a 3G profile finishes far faster than its simulated time and that time is held until advanced
- [x] 4.2 Implement `NetworkProfile` (latency, bandwidth, offline, seeded failure rate, schema and default timeouts, presets, changing mid-test) and test each spec scenario including the same-seed repeatability
- [x] 4.3 Implement `DeviceProfile` (size, density, orientation, window size class, font scale, dark mode, locale, insets, platform and version headers, presets, field override) and test adaptive branches on phone and tablet, dark mode, font scale and the headers
- [x] 4.4 Implement rotation during a test and verify that text typed before the rotation survives it and the layout changes

## 5. Device resources

- [x] 5.1 Implement the disk quota across saved files, downloads and the database and test over-quota, within-quota and freed-space scenarios against the real file events
- [x] 5.2 Implement permissions, camera and connectivity switches as found in task 1.1 and test the failure trigger of each denied case
- [x] 5.3 Record in the module documentation whether the client reacts to memory, and add a memory API only if it does; verify the documentation states the outcome

## 6. Screenshots and server-only utilities

- [x] 6.1 Implement capture of the screen and of one tile at the profile size, and test the dimensions
- [x] 6.2 Implement golden comparison with tolerance, difference output and record mode, and test match, within tolerance, mismatch, record and missing golden
- [x] 6.3 Implement the schema tree assertions, JSON round trip, duplicate id and event-chain checks against the trigger registry, and test each pass and fail scenario in the spec

## 7. Adopt it in the sample and in the docs

- [x] 7.1 Migrate `SampleGraphDeepLinksTest` and the other `sample-server` tests to the framework and add the full-flow test (home, detail, event, back) offline and on 3G; verify `./gradlew :sample-server:test` passes
- [x] 7.2 Write `skill/mosaic-server-test/` (when to use it, the API, recipes, headless flag, golden workflow, pitfalls found) and add pointers in `skill/mosaic/` and `skill/mosaic-server/`; verify every snippet compiles by running it in a test
- [x] 7.3 Update the Module Structure table in `AGENTS.md`, `README.md`, `.agents/context/architecture.md`, `.agents/context/handoff.md` and `ROADMAD.md`, and add the dependency snippet to the Get Started page in `sample-server`; verify with a `grep` that no list of modules still omits the new one
- [x] 7.4 Add the module to `.github/workflows/publish.yml` and the `publish-local` target of the `Makefile`, with `mavenPublishing` in the module build, and verify `make publish-local` publishes it and a scratch project resolves it from Maven local

## 8. Integration checks

- [x] 8.1 Run the new module's tests, the `mosaic-client`, `mosaic-core`, `mosaic-server` and `sample-server` suites one module at a time with a time limit, and the Wasm, iOS-simulator-klib and Android compile checks; report counts and failures as seen, and stop only the processes this task started

## Workflow follow-up

- Archive the change only when the maintainer asks, then propose `kover-coverage`.
