# Proposal

## Why

Front B of the roadmap adds the Material 3 components that have no tile. The structural ones come first because they carry no value state and a small API, so they validate the front-B flow (schema, builder, client, registration, catalog, skill, showroom page, matrix) before the controls with state. Today a backend that wants a divider line has to draw a thin `Box` with a background; a panel that sets the color of its content, or lifts with a tonal overlay, has no way to say so, because `Box` plus `style` cannot express `contentColor` or `tonalElevation`; and a list row (overline, headline, supporting text, leading and trailing parts) has to be assembled by hand from rows and columns, losing the Material 3 sizing, colors, states and shapes.

## What Changes

- **`HorizontalDivider` and `VerticalDivider`** tiles with `thickness` and `color`.
- **`Surface`** tile with `shape`, `color`, `contentColor`, `tonalElevation`, `shadowElevation`, `border`, `enabled` and its four modes: plain, clickable (an `OnClick` event), selectable (`selected`) and toggleable (`checked`). Its children are stacked like a `Box`'s.
- **`ListItem`** tile with the five slots as tiles (`headline`, `overline`, `supporting`, `leading`, `trailing`), `colors`, `tonalElevation` and `shadowElevation` for the stable form, and for the interactive forms `enabled`, `selected`, `checked`, `shapes`, `elevation`, `verticalAlignment`, `contentPadding` and `onLongClickLabel`. The form follows what the tile declares: no event and no state is the stable `ListItem`; a click or long-press event, `selected` or `checked` is the matching interactive overload.
- **`SegmentedListItem`** tile with the same slots and interactive parameters, a required `shapes`, and the segmented default colors.
- **New schemas**: `ListItemColorsSchema`, `ListItemShapesSchema` and `ListItemElevationSchema`.
- **New tiles registered** in `MosaicSerializer`, `MosaicModules` and `@Triggers`, each with a Definition, Renderer, Holder and HolderBuilder, a catalog entry, a skill entry, a parity matrix entry and a showroom detail page with a card in the tile catalog.
- **`Spacer` is not built**: an empty `Box` with `size(...)` or a weight already is a spacer in Mosaic, so the matrix and the catalog record that, with no duplicate tile (decided with the user).
- The tile count (`49` to `54`) is updated in `AGENTS.md`, the catalogs and the skills.

## Capabilities

### New Capabilities

- `divider-tiles`: the horizontal and vertical divider tiles.
- `surface-tile`: the `Surface` tile and its four modes.
- `list-item-tiles`: the `ListItem` and `SegmentedListItem` tiles, their slots, modes and the three supporting schemas.

### Modified Capabilities

None.

## Impact

- **Modules**: `mosaic-core` (five tile schemas, three supporting schemas, `MosaicSerializer`), `mosaic-server` (five builders and DSL functions, helpers), `mosaic-client` (five Definition, Renderer, Holder and HolderBuilder sets, `MosaicModules`), `sample-server` (five detail pages and five catalog cards).
- **Rule 8/10 sync targets**: KDoc, `tiles-catalog.md`, `skill/mosaic-server`, `skill/mosaic` and `skill/mosaic-client` where they list tiles, the showroom, `parity-matrix.md` (five new entries and the Spacer note), the tile counts in `AGENTS.md`, `README.md` if it lists tiles, and `ROADMAD.md`.
- **Compatibility**: additive. A client older than this change cannot decode a screen that uses the new tiles.
- **Dependencies**: none added. `ListItem` interactive forms and `SegmentedListItem` are `ExperimentalMaterial3ExpressiveApi` in Material 3 `1.12.0-alpha03` and are marked experimental in their KDoc.

## Out of Scope

- `Spacer`, covered by an empty `Box`.
- The deprecated `Divider` and the Compose `Dp.Hairline` special case beyond what `thickness` expresses.
- `interactionSource`, `Modifier` and other non-serializable parameters, already catalogued.
- Drag state (`draggedColor`, `draggedElevation`, `draggedShape`) is carried in the schemas but nothing in Mosaic drags a list item, so it only changes the look if a custom client sets the state.
- Value controls, buttons, pickers and indicators of the other front-B groups.
