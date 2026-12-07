# Proposal

## Why

The container tiles (`Box`, `Column`, `Row`, `FlowRow`, `LazyColumn`, `LazyRow`, `Grid`, `FlexBox`, `Card`, `Carousel`, `Pager`, `PullToRefresh`, `SelectionContainer`) expose the composables they wrap only partially. The parity matrix (`.claude/context/parity-matrix.md`) lists the missing scroll, padding and overflow parameters, a `Card` that cannot be styled (no shape, colors, elevation or border) and is always clickable, and no way for a child to align itself inside a `Box`, `Column` or `Row`. Seven containers react to a tap but not to a long press. This change closes those gaps.

## What Changes

- **Per-child alignment and `matchParentSize`**: `StyleSchema` gains `align: AlignmentSchema?`, which needs the wire names of `AlignmentSchema` to be unique (see Breaking), resolved against the child's direct parent (a `Box` takes a two-dimensional alignment, a `Column` a horizontal one, a `Row` a vertical one; a variant that does not fit the parent is ignored, as `Weight` is outside a `Row`/`Column`), and `matchParentSize: Boolean?`, which fills the `Box` the child is in without growing it. A `LocalBoxScope` is published by every renderer whose children sit directly in a `Box`, and the other containers reset it.
- **Long press** (`OnLongPress`) on `FlowRow`, `FlexBox`, `LazyColumn`, `LazyRow`, `Card`, `Carousel` and `Pager`, fired only when an event is declared for it.
- **`Card`**: `shape`, `colors` (`CardColorsSchema`), `elevation` (`CardElevationSchema`), `border` (`BorderStrokeSchema`, not on the elevated kind) and `enabled`. A card is clickable only when it declares `OnClick` or `OnLongPress`; without either it is the non-clickable Compose card, so it no longer shows a ripple and a button role that did nothing.
- **`LazyColumn` and `LazyRow`**: `contentPadding` (`PaddingSchema`), `reverseLayout`, `userScrollEnabled`.
- **`Pager`**: `verticalAlignment`, `userScrollEnabled`, `reverseLayout`.
- **`FlowRow`**: `itemVerticalAlignment`, `maxLines`, `overflow` (`CLIP`, `VISIBLE`).
- **`Box`**: `propagateMinConstraints` is not added: every tile's `size` resets minimum constraints (`Wrap` is `wrapContent`), so no tile could observe it. The matrix row stays `missing` with that reason.
- **`PullToRefresh`**: `enabled`, `threshold`, `contentAlignment` and an `indicator` child tile.
- **Matrix correction**: the four width parameters of the carousels (`preferredItemWidth`, `minSmallItemWidth`, `maxSmallItemWidth`, `itemWidth`) are already carried by `Carousel.type`; the matrix lists them as `missing` and is corrected.
- **Breaking: two wire names change.** `AlignmentSchema.Vertical.Center` and `AlignmentSchema.Horizontal.Center` were both `"center"`, the same as `TwoDimensional.Center`, so the root `AlignmentSchema` could not be serialized and `StyleSchema.align` could not use it. They become `"center_vertically"` and `"center_horizontally"`; `"center"` stays the box center. A `Row`, `Column`, `LazyRow` or `LazyColumn` that centers its cross axis, written by an older server, no longer decodes in a 2.0.0 client, and a client's cached screens written before it must be refreshed. Accepted for 2.0.0, which reads only what a 2.0.0 server writes.
- The tile catalog, skills, showroom pages and parity matrix are updated for the thirteen tiles and for the style fields, with a demo per new parameter. Every new field is optional, so a payload that omits them renders as before, except for the `Card` clickability above and the alignment wire names. The framework version stays `2.0.0`.

## Capabilities

### New Capabilities

- `child-alignment`: `align` and `matchParentSize` on a child, how they resolve against the parent, and the scope each container publishes.
- `container-interaction`: which containers fire `OnLongPress`, and when a `Card` is clickable.
- `container-tiles`: the new parameters of `Box`, `LazyColumn`, `LazyRow`, `FlowRow`, `Pager`, `Card` and `PullToRefresh`, and their defaults.

### Modified Capabilities

None.

## Impact

- **Modules**: `mosaic-core` (`StyleSchema`, eight container schemas), `mosaic-server` (style DSL, eight builders), `mosaic-client` (the style modifiers, a new composition local, thirteen renderers, one holder), `sample-server` (the container detail pages).
- **Rule 8 sync targets**: the thirteen tiles, `StyleSchema`, in KDoc, `tiles-catalog.md`, `skill/mosaic-server`, `skill/mosaic` and `architecture.md` for the scope mechanism, the showroom and the parity matrix.
- **Compatibility**: additive except for two changes: the wire names of the two centered alignments (breaking, see What Changes) and a `Card` with no click or long press event, which stops being clickable. A client older than this change cannot decode a screen that uses the new fields.
- **Dependencies**: none added.

## Out of Scope

- `OnClick` on `Carousel`, `Pager`, `PullToRefresh` and `SelectionContainer`, and any trigger these tiles do not fire today other than the `OnLongPress` listed above.
- Per-child alignment in `FlowRow`, `LazyColumn`, `LazyRow`, `Grid` and `FlexBox`, and the `FlowRow` expand indicators (`expandIndicator`, `expandOrCollapseIndicator`), which need an item count only known at run time.
- Hoisted state, fling behaviors, overscroll effects and the `key` and `contentType` lambdas, which are not serializable (the matrix already says so).
- Changing `Carousel.contentPadding` and `Pager.contentPadding`, which carry a horizontal padding only; the new lazy `contentPadding` carries all four sides.
