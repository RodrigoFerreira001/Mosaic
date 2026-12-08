# Tasks

## 1. Checkpoint (Rule 6)

- [x] 1.1 Present to the developer the packages for the five tiles (none exists yet for dividers, `Surface` and the list items) and the builder shape of `ListItem` and `SegmentedListItem` (a tile block per slot, the parameter order, the DSL helpers of `ListItemColorsSchema`, `ListItemShapesSchema` and `ListItemElevationSchema`), and wait for approval before writing any of their code; verify the approval is recorded in this file. Approved: `Surface` in the existing `grouping` package, the two dividers in a new `divider` package and the two list items in a new `list` package, in `mosaic-core`, `mosaic-server` and `mosaic-client`; slot blocks with `headline` as the trailing lambda and `shapes` required before the slots on `SegmentedListItem`; builder helper functions `listItemColors(...)`, `listItemShapes(...)` and `listItemElevation(...)`, like the existing `topAppBarColors(...)` and the other 22 colors, shapes and elevation helpers, so the DSL stays complete.

## 2. Dividers

- [x] 2.1 In `mosaic-core` add `HorizontalDividerTileSchema` and `VerticalDividerTileSchema` (`@Serializable`, `@SerialName`, `@Triggers([])`, KDoc) with `thickness` and `color`, register both in `MosaicSerializer`; verify with core tests that each round-trips with and without the fields, an untouched tile encodes none and `TriggerRegistryTest` passes.
- [x] 2.2 Add the two builders and DSL functions in `mosaic-server` with KDoc; verify with `mosaic-server` tests that each parameter reaches the schema and an untouched divider has none.
- [x] 2.3 In `mosaic-client` add the Definition, Renderer, Holder and HolderBuilder of each divider and register them in `MosaicModules`; verify the client compiles and the existing client tests pass.
- [x] 2.4 Add `jvmTest` tests: a default divider by pixel and bounds (1dp, the divider color, the parent's width or height), a custom thickness and color, a margin from the style, and a vertical divider in a row of fixed height; verify they pass.
- [x] 2.5 Sync the docs: catalog entries, skill entries, matrix entries (`HorizontalDivider`, `VerticalDivider`) and the `Spacer` note, and the two showroom detail pages with their catalog cards, each with a demo per parameter; verify every field appears in each.

## 3. Surface

- [x] 3.1 In `mosaic-core` add `SurfaceTileSchema` with the fields of D1 and `@Triggers` for `OnClick`, `OnCheck`, `OnUncheck` and `OnCheckChanged`, register it in `MosaicSerializer`; verify with core tests the round-trip with and without the fields, that an untouched tile encodes none and `TriggerRegistryTest` passes.
- [x] 3.2 Add the builder and DSL function with a tile block for the children, KDoc that explains when to use `Box`, `Card` or `Surface`, and the four modes; verify with `mosaic-server` tests that each parameter reaches the schema and an untouched surface has none.
- [x] 3.3 In `mosaic-client` add the Definition, Renderer, Holder (with the toggle state tile event) and HolderBuilder, publish `LocalBoxScope` to the children, choose the overload from D2 and register it in `MosaicModules`; verify the client compiles and the existing client tests pass.
- [x] 3.4 Add `jvmTest` tests: shape, color and border by pixel, the content color reaching a child text, the tonal overlay changing the color, the shadow outside the edge, the four modes (an `OnClick`, the selected look, a toggle firing `OnCheck`, `OnUncheck` and `OnCheckChanged`, `checked` winning over `selected`), `enabled = false` firing nothing, `align` inside the surface and a plain surface firing nothing; verify they pass.
- [x] 3.5 Sync the docs: catalog entry, skill entry, matrix entry, and the showroom detail page with its catalog card and a demo per parameter and mode; verify every field appears in each.

## 4. ListItem and SegmentedListItem

- [x] 4.1 In `mosaic-core` add `ListItemColorsSchema`, `ListItemShapesSchema`, `ListItemElevationSchema`, `ListItemTileSchema` and `SegmentedListItemTileSchema` with the fields of D1 and the triggers of D3, register the two tiles in `MosaicSerializer`; verify with core tests the round-trip with and without the fields, that untouched tiles encode none, an empty `colors`, `shapes` or `elevation` round-trips and `TriggerRegistryTest` passes.
- [x] 4.2 Add the two builders and DSL functions with a tile block per slot, the helpers for the three schemas and KDoc that says which fields each form ignores; verify with `mosaic-server` tests that each parameter and slot reaches the schema and an untouched item has none.
- [x] 4.3 In `mosaic-client` add the Definition, Renderer, Holder (five slot holders and the toggle state tile event) and HolderBuilder of each tile, choose the overload from D2, resolve the three schemas over the `ListItemDefaults` factories, and register both in `MosaicModules`; verify the client compiles and the existing client tests pass.
- [x] 4.4 Add `jvmTest` tests: each slot placed (overline above headline above supporting, leading at the start, trailing at the end), a slot left out taking no space, colors by pixel (container, and a disabled and a selected color), shapes by pixel, the stable form not reacting to taps, the clickable form firing `OnClick` and `OnLongPress`, the selectable and toggleable forms (including `OnCheck`, `OnUncheck`, `OnCheckChanged` and `checked` winning), `enabled = false`, the holder keeping the slots and finding them by id and an update of a slot tile, and the `SegmentedListItem` shapes, default colors and no-event row; verify they pass.
- [x] 4.5 Sync the docs: catalog entries, skill entries, matrix entries (with the experimental marks) and the two showroom detail pages with their catalog cards and a demo per parameter, slot and mode; verify every field appears in each.

## 5. Integration

- [ ] 5.1 Raise the tile count from `49` to `54` in `AGENTS.md`, `tiles-catalog.md`, `parity-matrix.md`, `README.md`, the skills and `architecture.md`, then grep the old count and verify no stale number is left.
- [ ] 5.2 Run the full build in one limited JVM and release every process started, then compare the screens served by the old and the new `sample-server` for every screen and detail page; verify only the tile catalog page and the five new detail pages differ.
- [ ] 5.3 Confirm the Rule 8 and Rule 10 sync for the five tiles with a script (KDoc, catalog, skill, showroom, matrix, `MosaicSerializer`, `MosaicModules`), confirm `gradle/libs.versions.toml` still reads `2.0.0`, and update `ROADMAD.md` (mark the structural items of front B done and note `Spacer` as covered by `Box`); verify the script reports no missing entry.
