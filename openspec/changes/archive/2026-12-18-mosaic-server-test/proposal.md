# Proposal

## Why

A backend developer who builds screens with `mosaic-server` has no way to test the product they ship. The DSL output is a tree of schemas, but what the user lives is the client running that tree: events chaining, triggers firing, navigation, saved data, layouts at a given screen size, a slow or missing network. Today the only options are asserting on raw schemas, which proves nothing about behavior, or running a real app on an emulator, which is slow and cannot be scripted from a backend test suite. The framework's own client tests already prove the client can run offscreen with compose ui-test on Desktop, but those harnesses are `internal` to `mosaic-client` and cannot be reused. Coverage work (`kover-coverage`) also needs this harness first, so tests are not written twice.

## What Changes

- New published module `mosaic-server-test`, a `testImplementation` for backend projects. It runs the **real** Mosaic client (holders, event runners, navigation, renderers, repository, serializer) offscreen through compose ui-test on Desktop, wired in process to the developer's server. No window, no emulator, no Compose code written by the developer.
- A session API, `mosaicTest(server, device, network) { ... }`, to start the app, find tiles by id, assert on them, click, type, scroll, go back, open deep links, wait for idle, advance virtual time, inspect the current screen and back stack, read the timeline of events and triggers that fired, read and seed saved data, send the app to the background, and kill and restore the process.
- `DeviceProfile`: screen size, density, orientation (rotatable mid-test), window size class, font scale, dark mode, locale, platform, app version, insets, with `phone()`, `tablet()` and `desktop()` presets.
- `NetworkProfile`: latency, bandwidth, offline, failure rate and request timeouts on **virtual time**, with `wifi`, `fourG`, `threeG`, `flaky` and `offline` presets.
- `DeviceResources`: disk quota (writes, downloads and the local database fail when it is exceeded), permissions, camera and connectivity. Memory pressure only if the code has something that reacts to it (verified while implementing, reported as a finding if not).
- In-process transport with real JSON on both sides and a recording of every request, with two adapters: the developer's Ktor module through `testApplication`, and plain lambdas per screen for DSL-only users.
- Screenshots: capture, compare against a stored golden with a tolerance, and a record mode to write goldens.
- Server-only utilities that need no client: schema tree assertions, JSON round trip of a screen, duplicate id detection, and validation of an event chain against the built-in trigger registry.
- Move the reusable parts of the `mosaic-client` jvmTest harnesses (`RestorationHarness`, `FakeMosaicRepository`, `TileRendererTestHarness`) into a stable public API that the new module and the client tests share.
- New skill `skill/mosaic-server-test/`, with pointers in the `mosaic` and `mosaic-server` skills, so any agent can write these tests.
- The sample server's tests move to the framework, plus a full-flow test (home, detail, event, back) offline and on 3G.

## Capabilities

### New Capabilities
- `server-test-session`: running the real client against a developer's server in process, driving and inspecting it, and the recorded transport.
- `test-device-profile`: simulated device characteristics and their presets, including rotation during a test.
- `test-network-profile`: simulated network conditions on virtual time.
- `test-device-resources`: simulated disk quota, permissions, camera and connectivity.
- `test-screenshots`: capturing and comparing screenshots, and recording goldens.
- `test-server-assertions`: client-free checks over built screens, events and triggers.

### Modified Capabilities
<!-- None: no existing client or server requirement changes. The harness extraction keeps behavior. -->

## Impact

- **Affected modules:** new `mosaic-server-test`; `mosaic-client` (jvmTest harnesses become a public test-support surface, with whatever small seams the transport swap needs, none changing runtime behavior); `sample-server` (tests and the Get Started snippet); `mosaic-core` and `mosaic-server` read only.
- **Build and publication:** `settings.gradle.kts`, `gradle/libs.versions.toml`, `.github/workflows/publish.yml`, the `publish-local` target of the `Makefile`, `mavenPublishing` in the new module.
- **Docs (Rule 10):** the Module Structure table in `AGENTS.md`, `README.md`, `.agents/context/architecture.md`, `.agents/context/handoff.md`, `ROADMAD.md`, the new skill and the pointers in the other skills, the showroom Get Started page.
- **Out of scope:** no new Tile or Event (so no Rule 8 sync of catalogs or parity matrix), no version bump (stays 2.0.1), no Kover (that is `kover-coverage`), no real device or emulator driving, no iOS or Wasm test runtime (the framework is JVM only), no change to the wire format, no change to production client behavior.
