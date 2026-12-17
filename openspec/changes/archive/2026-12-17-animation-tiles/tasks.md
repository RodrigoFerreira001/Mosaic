# Tasks

## 1. Confirm the Compose API and the plan
- [x] 1.1 Confirm from the official documentation, for the Compose version in `gradle/libs.versions.toml`, the signatures and semantics of `Animatable` (`animateTo`, `snapTo`, `stop`), `AnimatedVisibility`, `AnimatedContent`, `Modifier.graphicsLayer` and the enter/exit transition builders needed for `scaleIn`, `expandIn`, `scaleOut` and `shrinkOut`; record the findings in `design.md`
- [x] 1.2 Get the developer's approval of the schema shape in design decision 4 and of the open items listed under Risks, and update the specs if anything changes

## 2. mosaic-core schemas
- [x] 2.1 Add `AnimationDirection`, `AnimationIterations`, `AnimatedValuesSchema` and `AnimationKeyframeSchema` in `schemas/animation/`, with KDoc
- [x] 2.2 Add `ScaleIn`, `ExpandIn` to `EnterTransitionSchema` and `ScaleOut`, `ShrinkOut` to `ExitTransitionSchema`, additive and with KDoc; keep existing variants and defaults untouched
- [x] 2.3 Add `AnimatedVisibilityTileSchema`, `AnimatedTransformTileSchema` and `AnimatedContentTileSchema` (with `AnimatedContentEntry`) in `schemas/tile/tiles/animation/`, with `@Serializable`, `@SerialName`, `@Triggers` and full KDoc
- [x] 2.4 Add the five control event schemas in `schemas/event/events/animation/`, each with `@Triggers([OnSuccessEventTrigger::class])` and full KDoc
- [x] 2.5 Add the four trigger schemas, their factories in `EventTriggers.kt` and their entries in `defaultEventTriggerSerializers`, and list them in the `@Triggers` of the tiles that fire them
- [x] 2.6 Register the three tiles and five events in `MosaicSerializer`, then extend `TriggerRegistryTest` expectations, the serialization tests and `OlderClientCompatibilityTest` (old JSON still reads, an unknown new type fails in the way the test documents)

## 3. mosaic-server DSL
- [x] 3.1 Add the three tile builders and DSL functions (`AnimatedVisibility`, `AnimatedTransform`, `AnimatedContent`) following `ColumnTileSchemaBuilder`, with the container `tiles` lambda last
- [x] 3.2 Add the five event builders and DSL functions (`PlayAnimation`, `PauseAnimation`, `ResumeAnimation`, `StopAnimation`, `SeekAnimation`) following the scroll event builder
- [x] 3.3 Add the helpers `pulse()`, `spin()`, `shake()` and `fadeThrough()` and the helper functions for iterations and direction values, next to `TransitionHelper`
- [x] 3.4 Add builder tests for every new tile, event and helper, including defaults and the `speed`, `fromStart`, `reset` and `fraction` parameters

## 4. mosaic-client controller and conversions
- [x] 4.1 Add `AnimationController` in `foundation/animation/` over `Animatable<Float>` with the state machine of design decision 2 and the trigger callbacks
- [x] 4.2 Add controller unit tests with a controlled clock: play, pause and resume continue from the same progress, stop with and without reset, seek clamp, speed on tween and spring, alternate and reverse, finite and infinite iterations, repeat count, cancel on disposal
- [x] 4.3 Add the conversions for the new transition variants and for `AnimatedValuesSchema` and keyframe interpolation in `AnimationSchemaExtensions.kt`, with tests

## 5. mosaic-client tiles
- [x] 5.1 Add `AnimatedTransformTileDefinition`, `Renderer`, `Holder` and `HolderBuilder` in `implementations/tile/tiles/animation/animated_transform/`, rendering through `graphicsLayer`, listening to the broadcast, firing the four triggers and honoring `autoPlay`
- [x] 5.2 Add the same four files for `AnimatedVisibility`, with the local `visible` state seeded from the schema, reacting to `PlayAnimation` and firing start, end and cancel around transitions
- [x] 5.3 Add the same four files for `AnimatedContent`, with the key lookup, the unknown and duplicate key rules and the content transition
- [x] 5.4 Register the three definitions in `baseTilesDefinitions` in `MosaicModules.kt`
- [x] 5.5 Add renderer tests with `TileRendererTestHarness` for each tile and each scenario of the `animation-tiles` spec (alpha, rotation, scale and translation at defined instants, no recomposition of children, removal while running)

## 6. mosaic-client events
- [x] 6.1 Add the animation broadcast data type and the Definition, Runner, Holder and HolderBuilder of the five events in `implementations/event/events/animation/`, each runner publishing the command and firing `onSuccess`
- [x] 6.2 Register the five definitions in `baseEventsDefinitions` in `MosaicModules.kt`
- [x] 6.3 Add runner tests for the scenarios of the `animation-control-events` spec, including unknown id, tile of another type, play while running, pause when idle and the double-stop case

## 7. Documentation sync (Rules 8 and 10)
- [x] 7.1 Re-read every new schema, builder and renderer and bring the schema KDoc and `@Triggers` into agreement with the real behavior
- [x] 7.2 Add the three tile entries to `.claude/context/tiles-catalog.md` and the five event entries to `.claude/context/events-catalog.md`, with parameter tables, DSL snippets, triggers and behavior notes
- [x] 7.3 Add the three tile entries to `.claude/context/parity-matrix.md` with the Compose composables they call and the status of each parameter, verified against the Compose version in use
- [x] 7.4 Update the skills `skill/mosaic-server/` (tiles and events references), `skill/mosaic-client/` and `skill/mosaic/` for the new tiles, events, triggers and the controller
- [x] 7.5 Change 86 to 89 tiles and 69 to 74 events in `AGENTS.md`, `README.md`, `architecture.md`, the catalog headers, the skills and the showroom, and confirm with a `grep` that no old count remains

## 8. Showroom (Rule 11)
- [x] 8.1 Add the detail pages for `AnimatedVisibility`, `AnimatedTransform` and `AnimatedContent` with a property guide per parameter, subtype and variant, internal-type cards (values, keyframe, direction, iterations, the new transition variants), three composed use cases, concepts, use and avoid with reasons, registered in the tile detail manager and with catalog cards
- [x] 8.2 Add the detail pages for the five events with demos of play, pause, resume, stop, seek, speed, loop, reverse, unknown id and repeat, registered in the event detail manager and with catalog cards
- [x] 8.3 Test every demo in the Wasm client with Playwright at 1440x900 and 390x844: happy path, empty or blank values, repetition and reset; fix any text the observation contradicts and report any framework bug found

## 9. Verification
- [x] 9.1 Run the tests of `mosaic-core`, `mosaic-server`, `mosaic-client` and `sample-server` and fix any failure
- [x] 9.2 Compile the Android, iOS framework and Wasm targets of `mosaic-client`
- [x] 9.3 Stop the dev servers and free the Gradle, Java and browser processes started during verification
