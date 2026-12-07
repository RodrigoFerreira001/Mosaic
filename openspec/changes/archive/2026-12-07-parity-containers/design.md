# Design

## Context

See `proposal.md` for motivation and scope, and the archived `parity-foundations`, `parity-buttons`, `parity-chips`, `parity-inputs` and `parity-media-text` changes for the schemas, resolvers and conventions this one reuses. Facts from the code:

- **Child scopes already exist as composition locals.** `ColumnTileRenderer`, `RowTileRenderer`, `FlowRowTileRenderer`, `LazyColumn/LazyRow`, `GridTileRenderer` and `FlexBoxTileRenderer` publish the Compose scope their children sit in (`LocalColumnScope`, `LocalRowScope`, `LocalFlowRowScope`, `LocalLazyItemScope`, `LocalGridScope`, `LocalFlexBoxScope`), and `Modifier.size(SizeSchema)` reads them to resolve `Weight`, `Span`, `Flex` and `FillRow`; a behavior whose scope is absent is silently ignored. `Card` publishes `LocalColumnScope` too, because its content is a `ColumnScope`. There is no `LocalBoxScope`, and `Column`/`Row` do not reset each other's scope.
- **`StyleSchema`** carries `size`, `margin`, `padding`, `background`, `border`, `clip` and `windowInsets`; `Modifier.styledWith(style, onClick, onLongClick)` builds the modifier and wires the two gestures.
- **Boxes under the hood.** `Box`, `PullToRefresh` (its `PullToRefreshBox` content is a `BoxScope`), `Shimmer`, `AdaptiveVisibility` and `Popup` compose their children in a `Box { }`; none publishes a scope.
- **Triggers.** `Box`, `Column`, `Row` and `Grid` declare `OnClick` and `OnLongPress`; `FlowRow`, `FlexBox`, `LazyColumn` and `LazyRow` declare `OnClick` only; `Card` declares `OnClick`; `Carousel`, `Pager` and `PullToRefresh` declare none of the two. The renderers that handle a gesture use `styledWith(style, onClick = onClick(events), onLongClick = onLongPress(events))`.
- **`Card`.** The renderer always passes `onClick = { triggerEvent(onClick()) }`, so every card is the clickable Compose card. `CardColorsSchema`, `CardElevationSchema` and their resolvers exist from `parity-foundations`.
- **Carousel and Pager.** `Carousel.type` (`MultiBrowse(preferredItemWidth, minSmallItemWidth, maxSmallItemWidth)`, `Uncontained(itemWidth)`) already carries the four width parameters the matrix lists as `missing`. Both tiles take `contentPadding: Int`, a horizontal padding only.
- **Lazy lists, FlowRow, Pager, PullToRefresh.** The renderers pass none of `contentPadding`, `reverseLayout`, `userScrollEnabled`, `itemVerticalAlignment`, `maxLines`, `overflow`, `verticalAlignment`, `enabled`, `threshold`, `contentAlignment` or `indicator`.
- **Slot pattern.** A tile slot is a nullable child schema with a holder that keeps its `TileHolder` (`NavigationRail.header`, `InputChip.avatar`).

## Goals / Non-Goals

**Goals:**
- Every serializable parameter of the Compose composables behind the thirteen tiles is reachable, with the Compose default when absent.
- A child can align itself in a `Box`, `Column` or `Row` and fill a `Box`.
- The remaining containers fire a long press.

**Non-Goals:**
- Anything in the proposal's out-of-scope list.

## Decisions

### D1. `StyleSchema.align` and `StyleSchema.matchParentSize`
`StyleSchema` gains `align: AlignmentSchema? = null` and `matchParentSize: Boolean? = null`, both after `windowInsets`. `align` reuses the existing sealed `AlignmentSchema`, whose three variants already name what each parent takes (`Horizontal` for a column, `Vertical` for a row, `TwoDimensional` for a box).

**The wire names change (breaking, decided by the developer).** The root `AlignmentSchema` was never used as a field type, and it cannot be: a sealed serializer flattens its nested sealed interfaces into one list of leaves and needs a unique serial name among them, and `Vertical.Center`, `Horizontal.Center` and `TwoDimensional.Center` were all `"center"` (every other leaf was already unique). Two leaves are renamed after their Compose names, `Vertical.Center` to `"center_vertically"` and `Horizontal.Center` to `"center_horizontally"`, and `TwoDimensional.Center` keeps `"center"`. The alternatives, a `ChildAlignmentSchema` that names the parent or three separate fields, kept the old wire but added a type or fields; the developer chose the rename, accepting that 2.0.0 reads only what a 2.0.0 server writes, as already decided for `Button.shape`. The affected fields are `Column.alignment`, `Row.alignment`, `LazyColumn.alignment` and `LazyRow.alignment` when they are centered; the client's Room cache of screens written before the change fails to decode and is refreshed.

`matchParentSize` is a flag and not a `SizeSchema` behavior. Compose's `BoxScope.matchParentSize()` sizes the child to the box on both axes at once and has no per-axis form, so a `MatchParent` behavior on one axis could not be honored alone; a flag mirrors the Compose modifier one to one. This departs from the roadmap's suggestion of `SizeSchema.Behavior.MatchParent` and is confirmed with the developer before it is coded (task 1.2).

### D2. Resolution against the direct parent
`Modifier.styledWith` adds, when the fields are set, a modifier resolved by the kind of the alignment:

| `align` variant | Scope read | Modifier |
|---|---|---|
| `TwoDimensional` | `LocalBoxScope` | `BoxScope.align(Alignment)` |
| `Horizontal` | `LocalColumnScope` | `ColumnScope.align(Alignment.Horizontal)` |
| `Vertical` | `LocalRowScope` | `RowScope.align(Alignment.Vertical)` |

`matchParentSize = true` reads `LocalBoxScope` and applies `BoxScope.matchParentSize()`. A missing scope gives a bare modifier, the existing rule for `Weight`. The alignment kind chooses the scope, so a stale scope of another kind is never consulted.

### D3. `LocalBoxScope` and the resets
A new `LocalBoxScope` (`compositionLocalOf<BoxScope?> { null }`) lives with the other locals. It is provided by `Box`, `PullToRefresh`, `Shimmer`, `AdaptiveVisibility` and `Popup`, the renderers that compose children directly in a `Box { }` (the exact list is confirmed while implementing: any other renderer found in that shape provides it too). `Column`, `Row`, `FlowRow`, `LazyColumn`, `LazyRow`, `Grid`, `FlexBox` and `Card` provide `LocalBoxScope provides null` next to their own scope, and `Box` resets `LocalColumnScope` and `LocalRowScope`, so a child resolves against its direct parent only.

### D4. Long press
`FlowRow`, `FlexBox`, `LazyColumn`, `LazyRow`, `Card`, `Carousel` and `Pager` add `OnLongPressEventTrigger` to `@Triggers` (KDoc updated) and the renderers add `onLongClick = onLongPress(events)` to `styledWith`; `Carousel` and `Pager` pass only the long press, since they do not fire `OnClick` and the roadmap does not ask for it.

### D5. Card
`CardTileSchema` gains `shape: ShapeSchema?`, `colors: CardColorsSchema?`, `elevation: CardElevationSchema?`, `border: BorderStrokeSchema?` and `enabled: Boolean?`. The renderer picks the composable by `kind` and by whether an event is declared:

| Events declared | Composable |
|---|---|
| none | non-clickable `Card` / `ElevatedCard` / `OutlinedCard`, `enabled` has no effect |
| `OnClick` only | clickable overload, `onClick = { triggerEvent(onClick()) }`, `enabled` forwarded |
| `OnLongPress` (with or without `OnClick`) | non-clickable overload with a `combinedClickable` on the modifier, clipped to the card's shape, `enabled` forwarded |

`colors` resolve over `CardDefaults.cardColors()`, `elevatedCardColors()` or `outlinedCardColors()` by kind, `elevation` over the matching defaults with the existing per-kind recipes, `shape` over `CardDefaults.shape` (`elevatedShape`, `outlinedShape`), and `border` over `CardDefaults.outlinedCardBorder(enabled)` for the outlined kind and `null` for the default kind; the elevated kind ignores it. The card keeps providing `LocalColumnScope` to its children.

### D6. Lazy lists, Pager, FlowRow, Box
Plain nullable fields with the Compose default when absent:

| Tile | New fields | Compose default |
|---|---|---|
| `LazyColumn`, `LazyRow` | `contentPadding: PaddingSchema?`, `reverseLayout: Boolean?`, `userScrollEnabled: Boolean?` | `PaddingValues(0.dp)`, `false`, `true` |
| `Pager` | `verticalAlignment: AlignmentSchema.Vertical?`, `userScrollEnabled`, `reverseLayout` | `Alignment.CenterVertically`, `true`, `false` |
| `FlowRow` | `itemVerticalAlignment: AlignmentSchema.Vertical?`, `maxLines: Int?`, `overflow: FlowOverflowSchema?` (`CLIP`, `VISIBLE`) | `Alignment.Top`, `Int.MAX_VALUE`, `FlowRowOverflow.Clip` |
| `Box` | none: `propagateMinConstraints` is not carried (see below) | |

`Box.propagateMinConstraints` is dropped: every tile applies `size` through `styledWith`, and `Wrap` becomes `wrapContentWidth()`/`wrapContentHeight()`, which reset the minimum constraints, while `Fixed`, `Fill` and `Weight` ignore them, so a Mosaic child can never observe the flag. Changing `Wrap` would alter the sizing of every tile, so the row stays `missing` with this reason (decided with the developer).

`FlowRowOverflow.expandIndicator` and `expandOrCollapseIndicator` stay `missing` in the matrix: they take lambdas that receive an item count only known at run time.

### D7. PullToRefresh
`PullToRefreshTileSchema` gains `enabled: Boolean?`, `threshold: Int?` (dp), `contentAlignment: AlignmentSchema.TwoDimensional?` and `indicator: TileSchema?`. Defaults: enabled, `PullToRefreshDefaults.PositionalThreshold`, `Alignment.TopStart`, the default indicator. An indicator tile is rendered as `indicator = { Box(Modifier.align(Alignment.TopCenter)) { RenderChild(it) } }`. It does not receive the pull progress, so it fits a static or self-animated tile; this is written in the KDoc. The holder keeps the indicator `TileHolder` as the other slots do, and `getTileSchema()` copies it back.

### D8. Matrix corrections
The four carousel width rows flip to `mapped` (carried by `type`), the lazy, pager, flow, card and pull-to-refresh rows flip to `mapped`, `FlowRowOverflow.expandIndicator` rows are added as `missing` with their reason, and the matrix gains rows for `Modifier.align` and `Modifier.matchParentSize` under a "Child modifiers" table.

### D9. Test strategy
Core: round trip of the new fields, untouched tiles encode none, older payloads decode, the trigger registry lists `OnLongPress` for the seven tiles. Server: builders and the style DSL. Client `jvmTest` with the existing harness: `align` in a `Box`, `Column` and `Row` by the position of the child (pixel sampling or the semantics bounds), a mismatched alignment ignored, `matchParentSize` leaving the box size unchanged, long press on each container, the card in each of its three composable shapes (clickable semantics, `enabled`), lazy `contentPadding`, `reverseLayout` and `userScrollEnabled` through semantics scroll actions, pager and flow-row parameters by layout, pull-to-refresh `enabled`, `threshold` and the indicator tile.

### D10. Version
No bump: the framework stays `2.0.0`.

## Risks / Trade-offs

- **[`Card` loses its ripple when nothing listens]** A visible change for a screen whose cards declared no event. → The KDoc and the catalog say so, and the screen comparison of the last task lists every difference.
- **[Long press and click on one card]** `Card(onClick)` cannot also take a long click, so a card with a long press uses the non-clickable composable with `combinedClickable`. → Tested for ripple-free correctness through semantics (click and long click actions) and checked visually in the showroom.
- **[The `align` kind picks the scope]** A wrong kind for the parent is silently ignored, which can hide a typo. → The same rule `Weight` already follows, documented in the KDoc, the catalog and the skill.
- **[Thirteen tiles in one change]** The largest change so far. → Seven groups, each with its tests and docs, so the change can stop between groups without a broken tile.
- **[`matchParentSize` departs from the roadmap's wording]** → Raised for the developer's approval before it is coded.

## Migration Plan

Additive except for the card clickability, ships as part of `2.0.0`. No migration.
