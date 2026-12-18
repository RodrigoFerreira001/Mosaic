# Tasks

## 1. Plugin and baseline

- [ ] 1.1 Read the Kover documentation for the current version and Kotlin Multiplatform support, add the plugin to the catalog and to the five measured modules with the root aggregate, and verify `./gradlew koverHtmlReport` produces a report for each
- [ ] 1.2 Record the baseline (line and branch per module, and the ten largest uncovered packages) in `.agents/context/handoff.md` and verify the numbers match the generated reports
- [ ] 1.3 Add the shared exclusion filters (platform source sets, generated code, previews) with a reason for each, and verify the report no longer lists excluded code and still lists every common-code class

## 2. Burn-down by module

- [ ] 2.1 Bring `mosaic-core` to 100% (schemas, serialization, extensions) with behavior-asserting tests, and verify `:mosaic-core:koverVerify` passes
- [ ] 2.2 Bring `mosaic-server` to 100% (builders, DSL helpers) and verify `:mosaic-server:koverVerify` passes
- [ ] 2.3 Add processor tests for `mosaic-ksp` through fixture compilation and bring it to 100%, verifying `:mosaic-ksp:koverVerify` passes
- [ ] 2.4 Bring `mosaic-client` data, navigation, holders and foundation code to 100% and verify the module's report for those packages shows no uncovered line
- [ ] 2.5 Bring the tile renderers to 100% with the shared render helper, one category of the showroom hub at a time, and verify each category's classes are fully covered before starting the next
- [ ] 2.6 Bring the event runners to 100% with the real event manager and `mosaic-server-test` flows, one category at a time, and verify each category is fully covered
- [ ] 2.7 Bring `mosaic-server-test` to 100% and verify `:mosaic-server-test:koverVerify` passes

## 3. Gate and automation

- [ ] 3.1 Set the 100% line rule in each module and the aggregate, and verify `./gradlew koverVerify` passes and fails when a covered line is temporarily removed from a test
- [ ] 3.2 Add the pull request workflow and the `make coverage` target, and verify the workflow file validates and the target prints the report locations
- [ ] 3.3 Document the commands, the exclusion list and the rule that new code arrives covered in `README.md`, `AGENTS.md`, the `mosaic-server-test` skill, `.agents/context/handoff.md` and `ROADMAD.md`, and verify with a `grep` that no document still describes coverage as pending

## 4. Integration checks

- [ ] 4.1 Run the full test and coverage verification module by module with a time limit, list every defect found while writing tests with its failing test and report it to the maintainer, and stop only the processes this task started

## Workflow follow-up

- Archive the change only when the maintainer asks.
