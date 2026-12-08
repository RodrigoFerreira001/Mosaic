# Design

## Context

See `proposal.md` for motivation and scope, and the archived `parity-foundations` through `parity-style` changes for the schemas, resolvers and conventions this change reuses.

- **Material 3 APIs read from the `1.12.0-alpha03` sources.** `HorizontalDivider(modifier, thickness = DividerDefaults.Thickness, color = DividerDefaults.color)` and `VerticalDivider` draw a `Canvas` line (`modifier.fillMaxWidth().height(thickness)`). `Surface` has four overloads (plain, `onClick`, `selected` + `onClick`, `checked` + `onCheckedChange`) sharing `shape = RectangleShape`, `color = surface`, `contentColor = contentColorFor(color)`, `tonalElevation = 0`, `shadowElevation = 0`, `border = null`. `ListItem` has the stable overload (`headlineContent`, `overlineContent`, `supportingContent`, `leadingContent`, `trailingContent`, `colors`, `tonalElevation`, `shadowElevation`) and three `@ExperimentalMaterial3ExpressiveApi` overloads (clickable, `selected`, `checked`) that add `enabled`, `verticalAlignment`, `onLongClick`, `onLongClickLabel`, `shapes`, `elevation: ListItemElevation`, `contentPadding`, `interactionSource`. `SegmentedListItem` has the same three interactive shapes, a required `shapes` and `ListItemDefaults.segmentedColors()` as the default.
- **Supporting types.** `ListItemColors` has 24 colors (container, content, leading, trailing, overline, supporting, each normal, disabled, selected and dragged), `ListItemShapes` six shapes (`shape`, `selectedShape`, `pressedShape`, `focusedShape`, `hoveredShape`, `draggedShape`) and `ListItemElevation` two amounts (`elevation`, `draggedElevation`); the defaults come from `ListItemDefaults.colors(...)`, `segmentedColors(...)`, `shapes(...)` and `elevation(...)`, whose parameters left `Unspecified` or `null` keep the default.
- **Existing patterns.** Slot tiles are kept as `TileHolder`s with `getTileSchema()` copying them back and `getTileHolder` searching them (`TopAppBar`, `Icon` badge); toggle state is kept by the holder through a tile event (`CheckboxTileEvents.OnCheckChanged`) and the triggers are `OnCheck`, `OnUncheck` and `OnCheckChanged`; a tile is made clickable only when it declares the event, through `onClick(events)` and `onLongPress(events)`; `Card` is the Box-like container with `kind`, colors, elevation and border.
- **Spacer.** An empty `Box` with `size(...)` or a weight is already a spacer, so no tile is added (decided with the user).

## Goals / Non-Goals

**Goals**
- Five new tiles with the full Compose API of the stable and interactive forms, each with its documentation and showroom page.
- Reuse the existing slot, toggle-state and click conventions, so nothing in the mechanisms changes.

**Non-Goals**
- A `Spacer` tile, drag state handling, `interactionSource`, and the value controls, buttons, pickers and indicators of the other front-B groups.

## Decisions

### D1. Tiles and fields (all new optional fields `= null`)
| Tile | Fields |
|---|---|
| `HorizontalDivider`, `VerticalDivider` | `thickness: Int?` (dp), `color: ColorSchema?` |
| `Surface` | `tiles`, `shape: ShapeSchema?`, `color`, `contentColor: ColorSchema?`, `tonalElevation`, `shadowElevation: ElevationSchema?`, `border: BorderStrokeSchema?`, `enabled: Boolean?`, `selected: Boolean?`, `checked: Boolean?` |
| `ListItem` | `headline: TileSchema`, `overline`, `supporting`, `leading`, `trailing: TileSchema?`, `colors: ListItemColorsSchema?`, `tonalElevation`, `shadowElevation: ElevationSchema?`, `elevation: ListItemElevationSchema?`, `shapes: ListItemShapesSchema?`, `enabled`, `selected`, `checked: Boolean?`, `verticalAlignment: AlignmentSchema.Vertical?`, `contentPadding: PaddingSchema?`, `onLongClickLabel: String?` |
| `SegmentedListItem` | as `ListItem` without `tonalElevation` and `shadowElevation`, and `shapes: ListItemShapesSchema` required |
| `ListItemColorsSchema` | the 24 colors, each `ColorSchema?` |
| `ListItemShapesSchema` | six `ShapeSchema?` |
| `ListItemElevationSchema` | `elevation`, `draggedElevation: ElevationSchema?` |

Names mirror Compose (`color`, not `containerColor`, on `Surface`; `headline`, `overline`, `supporting`, `leading` and `trailing` for the `*Content` slots). `thickness` is dp as an `Int`, like every other dp field; `0` draws no line.

### D2. Form selection
The form is derived from the tile, not from a `kind` field, so a payload cannot name a form that contradicts its events:

| Declares | `Surface` | `ListItem` | `SegmentedListItem` |
|---|---|---|---|
| `checked` | toggleable | toggleable | toggleable |
| `selected` (and no `checked`) | selectable | selectable | selectable |
| `OnClick` or `OnLongPress` event | clickable | clickable | clickable |
| none | plain | stable | clickable with an empty click (the overloads need a click) |

`checked` wins over `selected`. The stable `ListItem` has no `enabled`, `shapes`, `verticalAlignment`, `contentPadding` or `onLongClickLabel`, and the interactive forms have `elevation` instead of `tonalElevation` and `shadowElevation`; each tile's KDoc says which fields the chosen form ignores.

### D3. State and triggers
- Clickable and selectable forms fire `OnClick` (and `OnLongPress` for the list items) through the same helpers as other tiles; the selection itself is server-driven, set with `UpdateTiles`.
- A toggleable form keeps `checked` in its holder with a tile event, like `Checkbox`, and fires `OnCheck`, `OnUncheck` and `OnCheckChanged` (the new state as data). All five tiles list their triggers in `@Triggers`, so `TriggerRegistryTest` covers them; the dividers list none.
- `enabled = false` stops the interactive forms from reacting, so no trigger fires.

### D4. Holders and slots
`ListItem` and `SegmentedListItem` keep their five slot tiles as `TileHolder`s, return them from `getTileSchema()`, search them in `getTileHolder`, and do not list them in `tiles`, exactly as `TopAppBar` does. `Surface` is a container with a normal `tiles` list and publishes `LocalBoxScope` to its children like `Box` and `Card`, so `align` and `matchParentSize` work inside it.

### D5. Rendering
- Dividers call `HorizontalDivider(modifier, thickness, color)` and `VerticalDivider`, resolving `thickness` with `dp` and `color` over `DividerDefaults.color`.
- `Surface` picks the overload from D2, passes `shape`, `color`, `contentColor` (left to `contentColorFor(color)` when absent), elevations and border, and renders its children inside the content lambda.
- The list items resolve `colors` over `ListItemDefaults.colors(...)` (or `segmentedColors(...)`), `shapes` over `ListItemDefaults.shapes(...)` and `elevation` over `ListItemDefaults.elevation(...)`, fill the slots by rendering the slot tile, and opt in to the expressive API at the call site.

### D6. Packages and registration
Each tile is registered in `MosaicSerializer`, `MosaicModules` and the `@Triggers` list, has its catalog entry, a skill entry, a matrix entry and a showroom detail page with its card, and the tile count is raised from `49` to `54` wherever it is stated. The packages for the new tiles do not exist yet; the proposal for them is part of the checkpoint below.

### D7. Rule 6 checkpoint
`ListItem` and `SegmentedListItem` have a builder with five tile slots, a mode derived from the declared events and state, and three new schemas, which is a non-obvious scenario for Rule 6. Before writing their code, the apply workflow presents the builder shape (a block per slot like `TopAppBar`'s, the parameter order, the DSL helpers for the three schemas) and the package names for all five tiles, and waits for approval.

## Risks / Trade-offs

- **Experimental API.** The interactive list items are expressive and may change in a later Material 3 release; their KDoc marks them experimental and the code is isolated to the two renderers.
- **Mode from events.** A list item that declares no event renders as the stable form, so adding a click event later changes its form (a few paddings and the shapes); this follows Compose, where the form is the overload, and is documented.
- **`SegmentedListItem` with no event.** The overloads need a click, so it renders as an interactive row that does nothing; documented, and a `Column` with the segmented gap does the grouping.
- **Drag state.** Colors, elevation and shape for the dragged state are carried but nothing drags a row in Mosaic.
- **Old clients.** They cannot decode the new tile types, so a screen using them needs a client updated to this release.
