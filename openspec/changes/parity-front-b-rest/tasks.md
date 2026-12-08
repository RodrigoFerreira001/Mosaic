# Tasks

## 1. Checkpoint (Rule 6)

- [x] 1.1 Present to the developer the item schemas and the `items`-inside-the-tile choice for `ButtonGroup` and the two segmented rows, the overflow behavior of `ButtonGroup`, the three new triggers with their data, and the DSL helper names, and wait for approval before writing any code; record the approval in this file. Approved by the developer: items inside the tile, drawers as tiles, no Scaffold, unattended decisions logged in `decisions.md`.

## 2. Core

- [ ] 2.1 Add the supporting schemas (`IconToggleButtonColorsSchema`, `ToggleButtonColorsSchema`, `ToggleButtonShapesSchema`, `SegmentedButtonColorsSchema`, `ButtonGroupItemSchema`, `SegmentedButtonItemSchema`) and the three triggers with their factories and serializer entries; verify with core tests that each round-trips.
- [ ] 2.2 Add the nine tile schemas (`@Serializable`, `@SerialName`, `@Triggers` with item triggers, KDoc) and register them in `MosaicSerializer`; verify with core tests the round-trip with and without the optional fields, that untouched tiles encode none and `TriggerRegistryTest` passes.

## 3. Server DSL

- [ ] 3.1 Add the nine builders and DSL functions and the helpers for the new schemas with KDoc; verify with `mosaic-server` tests that each parameter reaches the schema and untouched tiles have no optional field.

## 3b. B.4 and B.5 core, server and client

- [ ] 3b.1 Add the schemas, triggers, builders, helpers, resolvers, Definitions, Renderers, Holders, tile events and registrations for the B.4 tiles of D6 (drawers and item, `SplitButton`, `VerticalPager`, the four lazy grids, the hero carousel, `TimeInput`, the two search bars); verify core, server and client compile and the new core and server tests pass.
- [ ] 3b.2 Do the same for the B.5 tiles (`ShortNavigationBar`, `WideNavigationRail`, `FlexibleBottomAppBar`, the two wavy indicators, `FloatingActionButtonMenu`); verify the same.
- [ ] 3b.3 Add `jvmTest` tests for the B.4 and B.5 tiles: bounds and pixels of the layouts, triggers and data, holder state and server updates; verify they pass.

## 4. Client

- [ ] 4.1 Add the resolvers for the new colors, shapes and elevation schemas and the buttons: `ExtendedFloatingActionButton`, `IconToggleButton` and `ToggleButton` (Definition, Renderer, Holder, HolderBuilder, tile events), register them in `MosaicModules`; verify the client compiles.
- [ ] 4.2 Add `ButtonGroup` and the two segmented rows with their holders, tile events, item triggers and the overflow menu; register them; verify the client compiles.
- [ ] 4.3 Add `DateRangePicker`, `LoadingIndicator` and `ContainedLoadingIndicator`; register them; verify the client compiles.

## 5. Tests

- [ ] 5.1 Add `jvmTest` tests for the FAB, the two toggle buttons and the loading indicators: sizes and variants by pixel and bounds, colors, checked flip with triggers and data, `enabled = false`, and holder state; verify they pass.
- [ ] 5.2 Add `jvmTest` tests for `ButtonGroup`, the segmented rows and `DateRangePicker`: segment shapes by position, single and multi selection with their triggers, the overflow menu when items do not fit, the date range data and the holders; verify they pass.

## 6. Documentation and showroom

- [ ] 6.1 Sync the docs for the nine tiles: KDoc, catalog entries, skill entries, matrix entries (with the experimental marks and the non-serializable parameters), and the nine showroom detail pages with their catalog cards and a demo per parameter; verify every field appears in each.

- [ ] 6.2 Sync the docs and showroom for the B.4 and B.5 tiles like 6.1: KDoc, catalog, skill entries, matrix entries (with `AlertDialog`, `ModalBottomSheet`, `BottomSheetScaffold` and `Scaffold` recorded as covered or not built), showroom pages and cards; verify every field appears in each.

## 7. Integration

- [ ] 7.1 Raise the tile count from `57` to `91` wherever it is stated, then grep the old number and verify none is left.
- [ ] 7.2 Run the full build in one limited JVM and release every process, then compare the screens served by the old and the new `sample-server`; verify only the tile catalog page and the nine new detail pages differ.
- [ ] 7.3 Confirm the Rule 8 and Rule 10 sync with a script, confirm `gradle/libs.versions.toml` still reads `2.0.0`, and update `ROADMAD.md`; verify the script reports no missing entry.
