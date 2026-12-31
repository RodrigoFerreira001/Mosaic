# Tasks

## 1. Setup and baselines

- [x] 1.1 Install the iOS simulator runtime with `xcodebuild -downloadPlatform iOS` and verify `xcrun simctl list runtimes` lists it
- [x] 1.2 Enable `withHostTest` with Robolectric, `iosTest` and `wasmJsTest` on `mosaic-core` and `mosaic-client`, add `kotlin.test`, `kotlinx-coroutines-test` and Compose `ui-test` to `commonTest`, add the Robolectric base class and re-enable `checkComposeUiTestConfigurationForWasmJs`; verify one common UI test passes on `jvmTest`, `testAndroidHostTest`, `iosSimulatorArm64Test` and `wasmJsTest`
- [x] 1.3 Add Kover to the six modules with the root aggregate and the exclusion list, record the line and branch baseline per module in the handoff, and set the minimums to it
- [x] 1.4 Bring the branch-gate question to the maintainer with the baseline numbers
- [x] 1.5 Add the completeness check in report-only mode and the quality rule to `AGENTS.md`

## 2. Small modules

- [x] 2.1 `mosaic-core`: schemas, serialization round trips, extensions and the four `actual`s, on the four platforms; coverage gate met
- [x] 2.2 `mosaic-ksp`: the processor tested through compiled fixtures (library chosen from its documentation for the KSP version in use); coverage gate met
- [x] 2.3 `mosaic-server`: every builder and DSL helper, asserting the built schema; coverage gate met
- [x] 2.4 `mosaic-server-test` and the Gradle plugin (TestKit); coverage gate met

## 3. mosaic-client

- [x] 3.1 Move the JVM-free tests from `jvmTest` to `commonTest` and verify them on the four platforms
- [x] 3.2 Engine: holders, managers, event pipeline, overlays, broadcast, navigation, application lifecycle; coverage gate met for those packages
- [x] 3.3 Data layer: repository, cache, Room, file storage, network, headers, transfers, DI; coverage gate met
- [x] 3.4 Event runners, one catalog category per commit, with the component checklist
- [x] 3.5 Tile renderers, one catalog category per commit, with the component checklist, in common UI tests

## 3B. Test rules and review (added 2026-12-31 at the maintainer's request)

- [x] 3B.1 Write the test rules in `docs/testing.md` from the maintainer's guide and the primary sources, and check the mechanical ones with `scripts/check_tests.py`
- [ ] 3B.2 Review every existing test against the rules, module by module, and rewrite those that break them, each seen failing
- [ ] 3B.3 Write every test in the `given`, `whenever` and `then` of the new `test-support` module, remove the unused imports, and make both a rule that `scripts/check_tests.py` checks; every platform passes and a sample is seen failing

## 4. Platform code

- [ ] 4.1 Android `actual`s in `androidHostTest`
- [ ] 4.2 iOS `actual`s in `iosTest`
- [ ] 4.3 WasmJs `actual`s in `wasmJsTest`
- [ ] 4.4 JVM `actual`s in `jvmTest`; the completeness check reports nothing missing

## 5. Gates, automation and docs

- [ ] 5.1 Set the line minimums to 100 and the branch minimums as decided in 1.4 (100 for server, server-test and the Gradle plugin; the reached value for core, client and ksp), make the completeness check fail, and verify each gate fails when a test is removed
- [ ] 5.2 Add `.github/workflows/tests.yml` (Linux and macOS jobs) and the `make` targets; verify a run on a branch passes
- [ ] 5.3 Update `README.md`, `AGENTS.md`, `architecture.md`, the skills and `ROADMAP.md`; verify with `grep` that nothing still calls coverage pending
- [ ] 5.4 Run everything once more, one module at a time, and list for the maintainer every defect found with its failing test

## Workflow follow-up

- Commit each step and archive the change only when the maintainer asks.
