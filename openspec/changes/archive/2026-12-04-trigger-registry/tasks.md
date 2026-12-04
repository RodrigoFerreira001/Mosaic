# Tasks

## 1. Annotations and the schemas that declare them
- [x] 1.1 `@Triggers` gets BINARY retention, the `itemTriggers` parameter and updated KDoc; new `@ItemTrigger(trigger, itemList)` in `dev.catbit.mosaic.core.annotations`.
- [x] 1.2 `Menu`, `NavigationBar`, `NavigationRail` (`items`), `Tabs` (`tabItems`) and `DropdownList` (`options`) declare their item trigger.
- [x] 1.3 `Text`, `Popup`, `Tooltip`, `LinearProgressIndicator`, `CircularProgressIndicator`, `SelectionContainer`, `TopAppBar`, `BottomAppBar`, `Image`, `Icon` and `Badge` declare `@Triggers([])`, matching their "Triggers dispatched: none" KDoc.

- [x] 1.4 `OnPermissionRationaleEventTrigger` is registered in `defaultEventTriggerSerializers` (found by the registry test: `RequestPermission` fires it).

## 2. Registry model and processor
- [x] 2.1 `FiredTrigger`, `NodeKind`, `NodeTriggers` and `TriggerRegistry` in `dev.catbit.mosaic.core.triggers`, with KDoc.
- [x] 2.2 New module `mosaic-ksp` (included in `settings.gradle.kts`, KSP API and KotlinPoet in the version catalog, publishing block like the other libraries): the processor of design D3 (code written with KotlinPoet), its provider and service registration.
- [x] 2.3 `mosaic-core` applies the processor to `commonMain` (design D4) and generates `BuiltInTriggerRegistry`.

## 3. Tests
- [x] 3.1 `TriggerRegistryTest` in `mosaic-core` `commonTest` (design D5): rows against the default serializers, triggers against the default trigger serializers, item lists against the tile serializers, and the explicit rows.
- [x] 3.2 Processor checks: show the build failing for an item trigger outside the trigger list and for a missing `@SerialName` (done by provoking each error in `MenuTileSchema` and restoring it; a processor unit test needs a compile-testing dependency and is left out).

## 4. Documentation (Rule 8 sync targets)
- [x] 4.1 `.claude/context/architecture.md` section on the registry; `skill/mosaic-client` (custom tiles and events declare `@Triggers`, applying the processor in a host module); confirm the tile and event catalogs need no change (no fired trigger changes).

## Apply log
- The processor works through `kspCommonMainMetadata` with the Android multiplatform library plugin; the fallback of design D4 was not needed. Gradle needs every task that reads the generated directory (the per-target `ksp*` tasks, the Kotlin compile tasks, the sources jars) to depend on `kspCommonMainKotlinMetadata`, which `mosaic-core/build.gradle.kts` declares.
- Generated `BuiltInTriggerRegistry`: 117 nodes (48 tiles and 69 events). `TriggerRegistryTest` (8 tests) passes on the JVM and on wasm; iOS (arm64 and simulator) and Android compile; `mosaic-server` and `mosaic-client` compile; `mosaic-ksp` builds.
- The registry test found two things the convention had hidden: the simple `Text` tile had no `@Triggers` (its KDoc says it fires nothing) and the `OnPermissionRationale` trigger was not registered for decoding.
- Build-time checks verified by provoking them: an `@ItemTrigger` outside the trigger list and a missing `@SerialName` fail KSP with the file, the line and the class. The other two checks (not a tile or event; a trigger without `@SerialName`) are the same code path and were not provoked separately.
- The processor writes the registry with KotlinPoet 2.4.0 (`FileSpec` and `kotlinpoet-ksp`); the generated registry is the same 117 nodes. The version is 1.8.0 (`gradle/libs.versions.toml` and the README examples).
- Not done, by design: no publication of `mosaic-core`, `mosaic-ksp` or any other artifact, and no commit; those are the developer's.
- Documentation sweep (AGENTS.md Rule 10, added here): the version 1.8.0 is in `gradle/libs.versions.toml`, the six dependency examples of `README.md` and the two "Adding Mosaic to your project" snippets of the showroom page (`GetStartedScreenBuilder.kt`); `mosaic-ksp` is in the `Makefile` `publish-local` target, in `.github/workflows/publish.yml`, in the module table of `AGENTS.md`, in the README (a "Trigger registry" section), in `skill/mosaic` and `skill/mosaic-client`, in `architecture.md` and in a README of its own. `sample-core` applies the processor (`SampleTriggerRegistry`, with `AdaptiveNavigation` declaring `@ItemTrigger(..., "entries")` and `CodeViewer` declaring `@Triggers([])`) and `GET /triggers` on `sample-server` serves `BuiltInTriggerRegistry + SampleTriggerRegistry` (119 nodes, checked by running the server). No `1.7.0` is left outside the archive.
