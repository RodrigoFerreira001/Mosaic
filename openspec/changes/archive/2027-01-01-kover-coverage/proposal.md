# Proposal

## Why

Mosaic has to do exactly what its schemas, KDoc, catalogs and specs say on the four platforms it ships to: Android, iOS, Desktop (JVM) and Web (WasmJs). Today nothing proves that:
- **JVM only:** the framework has about 170 test files and they all run on the JVM, so common code is never exercised on Android, iOS or Wasm.
- **Platform code untested:** the ~3,200 lines of platform code have no tests, and neither does `mosaic-ksp`.
- **No measurement:** nothing measures what the tests reach, and nothing checks that a test would fail if the code were wrong.
- **No checks on pull requests:** the only workflows deploy, publish and build docs.

## What Changes

- **Common code tested on the four platforms.** `commonTest` runs on the JVM, on Android through Robolectric host tests, on the iOS simulator (`iosSimulatorArm64Test`) and in a headless browser for WasmJs. It uses `kotlin.test`, `kotlinx-coroutines-test` and Compose `runComposeUiTest`.
- **Platform code tested on its platform.** Every `actual` has a test in `jvmTest`, `androidHostTest`, `iosTest` or `wasmJsTest`. The suites run Android on Robolectric and iOS on the simulator, which is fast and works in CI. The Android emulator is used on top of them: to settle any difference between platforms, and to check what depends on the real system (camera, permissions, pickers, downloads).
- **Coverage gate with Kover** at 100% line and branch on what Kover can measure, which is JVM and Android host tests (its README: JS and native are not supported). Exclusions are kept in one list, each with a reason.
- **Completeness check:** a test fails when a registered tile, event or trigger, or a platform `actual`, has no test of its own.
- **Test-quality rule** in `AGENTS.md`.
- **CI on pull requests:** a Linux job for JVM, Android host, Wasm and coverage, and a macOS job for iOS.
- **`make` targets** for the same checks locally.
- **Baselines first,** then the burn-down by module and category.

## Capabilities

### New Capabilities
- `coverage-gate`: what coverage is measured, what is excluded and why, the thresholds that fail the build.
- `platform-test-matrix`: which suites run on which platform and where they run.
- `test-completeness`: the check that every component and every platform implementation has its own test, and the rules a test must meet.

### Modified Capabilities
<!-- None: no product behavior changes. -->

## Impact

- **Affected modules:**
  - `mosaic-core`, `mosaic-client`: test source sets on every target, build files, tests.
  - `mosaic-server`, `mosaic-ksp`, `mosaic-server-test`, `mosaic-gradle-plugin`: tests and build files.
  - Root build, `gradle/libs.versions.toml`, `Makefile`, `.github/workflows/`.
- **Production code** changes only where a test exposes a defect. Each case is reported to the maintainer first. No tile, event or trigger is created, changed or removed, so the Rule 8 sync targets are not impacted unless a reported defect is fixed by decision.
- **Local setup:** the iOS simulator runtime is downloaded with Xcode (`xcodebuild -downloadPlatform iOS`).
- **Docs (Rule 10):** `README.md`, `AGENTS.md`, `.agents/context/architecture.md`, `.agents/context/handoff.md`, `ROADMAD.md` (item D), `skill/mosaic/`, `skill/mosaic-client/`, `skill/mosaic-server-test/`.

## Out of scope

- Physical devices.
- Coverage numbers for iOS and WasmJs: no supported tool measures them. Those targets are held to the common suite running there and to a test per `actual`.
- `sample-server`, `sample-client` and `sample-core` beyond keeping their suites green.
- Rewriting existing tests that already meet the quality rule.
- Mutation testing: left out for now by the maintainer's decision (2026-12-21). The PIT Gradle plugin needs Java source sets, which the multiplatform modules do not have.
- Fixing defects the new tests find: each is reported with its failing test and decided separately.
