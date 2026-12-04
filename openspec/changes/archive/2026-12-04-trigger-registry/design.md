# Design

## Context

`@Triggers([...])` is on 106 schema files with `AnnotationRetention.SOURCE`; ten tiles whose KDoc says "Triggers dispatched: none" carry no annotation. `MosaicSerializer.defaultTileSerializers` and `defaultEventSerializers` are public maps from `KClass` to serializer (since 1.7.0), so the set of registered schemas is observable in a test. KSP is already in the build for Room (`mosaic-client`, version 2.3.12 with Kotlin 2.4.21); `mosaic-core` is a Kotlin Multiplatform library (Android multiplatform library plugin, iOS, JVM, wasmJs) that publishes to Maven Central. The consumer that motivates this is MosaicStudio (a JVM server that must know the fired triggers and a wasm editor that already declares them by hand); the registry has to be readable on every target.

## Goals / Non-Goals

**Goals:** one generated source of the fired triggers and the item lists, in `commonMain`; build-time and test-time checks so the metadata cannot drift; a processor a host can apply to its own schemas.

**Non-Goals:** a release; trigger parameter kinds; runtime use inside `mosaic-client`; MosaicStudio's side.

## Decisions

### D1. One annotation, one nested annotation
`@Triggers(triggers = [...], itemTriggers = [ItemTrigger(...)])` with `itemTriggers` defaulting to empty, so the 106 call sites compile unchanged. `ItemTrigger(trigger: KClass<out EventTrigger>, itemList: String)` has no target of its own and is used only inside `@Triggers`. Both are `AnnotationRetention.BINARY`: KSP reads sources in the module it runs on, and BINARY lets a processor run in a module that depends on a library whose schemas are already compiled. The item fact sits on the same class declaration as the trigger list, which is where it is read and where it changes.

### D2. Runtime model in `mosaic-core`, package `dev.catbit.mosaic.core.triggers`
`FiredTrigger(trigger: String, itemList: String? = null)`; `NodeKind { TILE, EVENT }`; `NodeTriggers(kind: NodeKind, fired: List<FiredTrigger>)`; `TriggerRegistry(nodes: Map<String, NodeTriggers>)` with `operator fun get(wireName)`, `operator fun plus`, `known` (every trigger name of every node, once each, in first-seen order). The names are wire names (`@SerialName`), the same strings as the JSON `type`, so a consumer needs no Kotlin classes to use it, which is what the MosaicStudio server and wasm editor have in common.

### D3. The processor (module `mosaic-ksp`)
It depends only on the KSP API, so it refers to the annotations and to the base schema types by qualified name and cannot depend on `mosaic-core`. For each class with `@Triggers` it takes the wire name from `@SerialName`, the kind from the supertypes (`...schemas.tile.TileSchema` or `...schemas.event.EventSchema`), the trigger names from the `@SerialName` of each declared trigger class and the item lists from `@ItemTrigger`; it fails the build, naming the class, for a missing `@SerialName`, an unknown kind, a trigger without `@SerialName`, an item trigger that is not in the trigger list, and a duplicated wire name. It writes one file with KotlinPoet (`kotlinpoet` and `kotlinpoet-ksp`, 2.4.0): an `object` that extends `TriggerRegistry` with a `mapOf` of the nodes, sorted by wire name so the output is stable, written with `FileSpec.writeTo(codeGenerator, ...)` so the originating files are tracked for incremental builds. Options `mosaic.triggers.package` and `mosaic.triggers.name` name the generated object (`BuiltInTriggerRegistry` in `dev.catbit.mosaic.core.triggers` for `mosaic-core`; a host chooses its own).

### D4. Build wiring
`mosaic-core` applies the KSP plugin and adds the processor to `kspCommonMainMetadata`, which makes KSP run once over `commonMain` and put the generated file in `build/generated/ksp/metadata/commonMain/kotlin`; that directory is added to the `commonMain` source set and every Kotlin compile task depends on the KSP task, so each target compiles the same generated source. `mosaic-ksp` is a plain Kotlin JVM module with the same publishing block as the other libraries; its dependencies are the KSP API and KotlinPoet, and its publication is the developer's. This is the one non-obvious part (KSP in a multiplatform module that uses the Android multiplatform library plugin); if the common-metadata route does not work with that plugin, the fallback is the per-target KSP configurations the project already uses for Room, one generated file per target.

### D5. Tests keep the convention true
`TriggerRegistryTest` in `mosaic-core` `commonTest` compares the registry with the serializers: the set of serial names of the default tile and event serializers equals the registry's rows by kind; every trigger name in a row is the serial name of a default trigger serializer; every `itemList` is an element name of the tile's serializer descriptor. A few explicit rows (`Button`, `Menu`, `Tabs`, `Badge`, an event with `OnNetworkResponse`) guard the order and the item lists. Because the schemas without `@Triggers` are the ten listed, the test is red until they declare `@Triggers([])`, which is the point.

### D6. Documentation
The `@Triggers` KDoc stops saying nothing reads it and documents `itemTriggers`; `architecture.md` gets a short section on the registry; the `mosaic-client` skill says that a custom tile or event declares `@Triggers` and how a host module applies the processor.

## Risks / Trade-offs

- A new published module (`mosaic-ksp`) and a new KSP use in the core build: the cost of one source of truth. The build-time checks and the registry test replace a convention that was already broken for ten tiles.
- KSP and Kotlin versions must stay aligned (2.3.12 with 2.4.21 today); a Kotlin bump now bumps the processor too.
- A host that does not apply the processor to its extension schemas simply has no rows for them; consumers treat an unknown node as "not checked".
