# Proposal

## Why

The framework has 166 test files, but nothing measures what they cover, and nothing runs them on a pull request: the only workflows deploy, publish and build docs, and `mosaic-ksp` has no tests at all. A regression in an event runner, a serializer registration or a renderer is found by a person, late. The goal set for the project is 100% of the common logic and of the Composables, with every exclusion justified in one place, enforced by the build.

## What Changes

- Add the Kotlin Kover plugin to `mosaic-core`, `mosaic-server`, `mosaic-ksp`, `mosaic-client` and `mosaic-server-test`, and aggregate the reports at the root.
- Produce a **baseline** report per module first, before any new test, to size the work and fix the order.
- Close the gap module by module (core, server, ksp, client logic, client renderers and event runners) with tests, using `mosaic-server-test` and the shared harness for the client side.
- Define the exclusion list in a single reviewed place: platform `expect/actual` code that the JVM run cannot reach (`iosMain`, `wasmJsMain`, `androidMain`, the file handler actuals, the Room constructor), generated code (serializers, KSP output, Room), `@Preview` functions. Each exclusion carries a reason.
- Enforce with `koverVerify` at 100% line coverage for the measured code, report branch coverage, and fail the build below the threshold.
- Add a pull request workflow that runs the module tests and `koverVerify`, and a `make coverage` target that builds the HTML and XML reports.
- Document how to run and read coverage in `README.md` and `AGENTS.md`, and add a rule so new code arrives covered.
- Report, never hide, anything found while writing tests that looks like a framework bug.

## Capabilities

### New Capabilities
- `coverage-gate`: how coverage is measured, which code is excluded and why, the threshold that fails the build, and where it runs.

### Modified Capabilities
<!-- None: no product behavior changes. -->

## Impact

- **Affected modules:** `mosaic-core`, `mosaic-server`, `mosaic-ksp`, `mosaic-client`, `mosaic-server-test` (build files and tests), root `build.gradle.kts` and `gradle/libs.versions.toml`, `Makefile`, `.github/workflows/`. Production code changes only where a test exposes a defect, and each is reported to the maintainer first.
- **Depends on:** `mosaic-server-test` being implemented, so tests are not written twice.
- **Docs (Rule 10):** `README.md`, `AGENTS.md`, `.agents/context/handoff.md`, `ROADMAD.md` (items D), the `mosaic-server-test` skill.
- **Out of scope:** no new Tile or Event (no Rule 8 sync), no version bump, no coverage of `sample-*` apps, no iOS, Android or Wasm test runtimes, no mutation testing, no change to publishing.
