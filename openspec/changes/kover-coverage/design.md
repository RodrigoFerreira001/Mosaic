# Design

## Context

See proposal.md for the motivation. Observed state: `mosaic-core` (46 test files), `mosaic-server` (42) and `mosaic-client` (78, in `jvmTest` and `commonTest`) have tests; `mosaic-ksp` has none; `mosaic-gradle-plugin` is an included build with its own tests. No coverage plugin exists in `gradle/libs.versions.toml`, and `.github/workflows/` holds only deploy, publish and docs workflows. `mosaic-core` and `mosaic-client` are Kotlin Multiplatform; the tests that run are JVM (`jvmTest`, compose ui-test on Desktop). `mosaic-server` is a JVM module that runs its tests on JDK 21 because `mosaic-core` publishes a Java 21 target. `@Preview` functions live in `commonMain` (for example in `MosaicApplication.kt`).

## Goals / Non-Goals

**Goals:**
- A measurable, enforced 100% over the code the JVM test run can reach, with the unreachable remainder listed and justified.
- One baseline first, so effort and order come from data.

**Non-Goals:**
- Running Android, iOS or Wasm tests to measure platform actuals.
- Covering `sample-server`, `sample-client`, `sample-core` or the Gradle plugin build.
- Tests that assert nothing to raise a number: each test asserts a behavior from the specs.

## Decisions

### 1. Kover, one plugin, aggregated at the root

`org.jetbrains.kotlinx.kover` is applied per measured module and the root aggregates with its `dependencies { kover(project(...)) }` form. The version and the exact multiplatform behavior (which targets are measured) are read from the official documentation at the first task, not from memory. If Kover cannot measure a KMP module's JVM target as needed, the task stops and reports before choosing another tool.

### 2. Baseline before any new test

The first task only measures and writes the per-module numbers and the largest uncovered packages into the handoff file. The order of the burn-down follows risk and cost: `mosaic-core`, `mosaic-server`, `mosaic-ksp`, `mosaic-client` logic (data, navigation, holders), then renderers and event runners.

### 3. Exclusions as filters in one convention

The filters live in one shared build convention (the root build or `buildSrc`) so each module inherits the same list: package filters for platform source sets, class filters for generated names (`$serializer`, `*_Impl`, KSP output), and an annotation filter for `@Preview`. Each filter has a one-line reason next to it, which is the only comment allowed in these files because the reason is not deducible (project rule on comments). A new filter needs the maintainer's review.

### 4. `mosaic-ksp` is tested through its output

The processor is verified by compiling small fixture sources and asserting on the generated `TriggerRegistry`, using the compile-testing facility available for KSP (read from the official documentation at implementation time). The existing `TriggerRegistryTest` in `mosaic-core` stays as the end-to-end check.

### 5. Client renderers and runners use the shared harness

Tile renderers are covered with the render helper from the extracted harness, event runners with the real `EventManager` assembled the way `AnimationEventRunnersTest` does, and flows with `mosaic-server-test`. Time-dependent behavior uses the virtual clock, never `sleep`.

### 6. Gate is line 100%, branch is reported

Line coverage has a hard 100% minimum through `koverVerify`; branch coverage is reported per module and a branch that cannot be reached is listed with its reason. Making branch a hard gate is revisited with the baseline numbers, not decided now.

### 7. CI runs on pull requests

A new workflow runs on `pull_request` for the measured modules, with a time limit, caches Gradle, runs the tests and `koverVerify`, and uploads the HTML report as an artifact. It does not publish or deploy. A `make coverage` target runs the same tasks locally.

## Risks / Trade-offs

- [100% of Composables is large: the client has 89 tiles and 74 events] → the baseline sizes it, and the burn-down is split into separately archivable lots by area so progress is visible.
- [Kover on KMP may not count Desktop-run common code the way expected] → verified in the first task before any other work.
- [Tests written only to touch lines] → every test asserts a behavior, reviewed against the module's specs.
- [Defects found by new tests] → reported to the maintainer with the failing test, never fixed silently or skipped.
- [CI time] → per-module jobs in parallel, Gradle cache, a time limit.

## Migration Plan

Add the plugin and reports with the threshold set to the baseline so the build stays green, then raise the threshold lot by lot until it reaches 100%, then add the pull request workflow. Rollback is removing the plugin and the workflow.

## Open Questions

- Whether branch coverage becomes a hard gate: decided after the baseline.
