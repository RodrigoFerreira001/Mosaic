# Proposal

## Why

Every built-in tile and event documents the triggers it fires with `@Triggers`, but the annotation has SOURCE retention: it disappears before compilation, so nothing can read it, neither a backend that wants to validate a template nor a tool, and the same fact is copied by hand into other projects (MosaicStudio keeps it in 48 hand-written Definitions and needs it on the JVM server too). The fact about which list of a tile an item trigger reads (`OnMenuItemClick` reads `items`, `OnTabItemClick` reads `tabItems`) is not written anywhere in Mosaic. One generated, multiplatform registry makes Mosaic the single source of this metadata for every consumer, and a test makes the convention "every built-in declares its triggers" enforceable instead of a habit.

## What Changes

- **`@Triggers` becomes BINARY** and gains an optional `itemTriggers` parameter, a list of the new `@ItemTrigger(trigger, itemList)`: the trigger of the annotated tile that carries an item id and the serial name of the tile's list that holds the items. Five built-in tiles declare it: `Menu`, `NavigationBar`, `NavigationRail` (`items`), `Tabs` (`tabItems`), `DropdownList` (`options`).
- **The eleven built-in tiles whose KDoc says "Triggers dispatched: none"** (`Text`, `Popup`, `Tooltip`, `LinearProgressIndicator`, `CircularProgressIndicator`, `SelectionContainer`, `TopAppBar`, `BottomAppBar`, `Image`, `Icon`, `Badge`) get an explicit `@Triggers([])`, so a missing annotation always means a forgotten one.
- **`OnPermissionRationale` is registered** in `MosaicSerializer.defaultEventTriggerSerializers`: `RequestPermission` declares and fires it, but it was missing from the defaults, so JSON carrying it could not be decoded. The registry test found it.
- **New module `mosaic-ksp`** (JVM): a KSP processor that reads `@Triggers` and `@ItemTrigger` on the schemas of the module it runs on and generates a Kotlin object with a `TriggerRegistry`: node wire name (its `@SerialName`) to its kind and its fired triggers (the triggers' `@SerialName`s, in annotation order, each with its item list when it has one). It checks at build time that each annotated class is a tile or an event schema, has a `@SerialName`, that every trigger has one and that every item trigger is in the node's trigger list.
- **`mosaic-core`** applies the processor to `commonMain` and publishes the generated `BuiltInTriggerRegistry`, plus the small runtime model (`TriggerRegistry`, `NodeTriggers`, `FiredTrigger`, `NodeKind`) that every target shares. A host with its own schemas applies the same processor in its module and combines registries with `+`.
- **Tests in `mosaic-core`** that fail when the metadata drifts: every schema registered in the default serializers has a row and the reverse; every trigger named in a row is a registered trigger; every `itemList` is a real field of that tile's serializer.
- **Docs:** `@Triggers` KDoc, `architecture.md`, the `mosaic-client` skill (custom tiles and events declare their triggers; how to apply the processor).
- **Version 1.8.0** in the version catalog and in the README examples (a new public annotation, a runtime model and a new module: a minor bump). The processor writes the registry with KotlinPoet.
- Not in this change: publishing the release (the developer does it), deriving MosaicStudio's Definitions from the registry (MosaicStudio's own change), parameter kinds of triggers (HTTP code, choices) in the registry, runtime use of the registry inside `mosaic-client`.

## Capabilities

### New Capabilities

- `trigger-registry`: the annotations, the processor, the generated registry and the tests that keep them true.

### Modified Capabilities

None.

## Impact

- **Modules:** `mosaic-core` (annotations, runtime model, generated registry, build file, tests, ten tile schemas and five item-trigger tiles), new `mosaic-ksp`, `settings.gradle.kts`, the version catalog (the KSP API artifact); no change to `mosaic-server`, `mosaic-client`, samples.
- **Rule 8 sync targets:** the `@Triggers` annotations of the fifteen tiles touched, `architecture.md`, `skill/mosaic-client`; the tile and event catalogs list "Triggers fired" already and do not change, because no fired trigger changes.
- **Compatibility:** `@Triggers([...])` call sites keep compiling (the new parameter has a default); the BINARY retention is additive.
