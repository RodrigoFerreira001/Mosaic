# Design

## Context

See `proposal.md` for motivation and scope, and the archived `parity-foundations` and `parity-buttons` changes for the schemas, resolvers and conventions this one reuses. Facts from the code and from the `material3-1.12.0-alpha03` sources:

- The four schemas have `text`, `enabled`, icons (`leadingIcon` and `trailingIcon`, or a single `icon` for the suggestion chip), `selected` for filter and input, and `variant` (`DEFAULT | ELEVATED`) for assist, filter and suggestion. None has a field named `shape`, `colors`, `elevation`, `border`, `horizontalArrangement`, `contentPadding` or `avatar`, so no name collides.
- Each renderer passes the composable only the label, the icons, `enabled`, `selected` and `modifier`. The parameters not passed take the composable defaults, which differ per chip and variant:

  | Chip | `shape` | `colors` | `elevation` | `border` | `contentPadding` |
  |---|---|---|---|---|---|
  | `AssistChip` | `AssistChipDefaults.shape` | `assistChipColors()` | `assistChipElevation()` | `assistChipBorder(enabled)` | `AssistChipDefaults.ContentPadding` |
  | `ElevatedAssistChip` | `AssistChipDefaults.shape` | `elevatedAssistChipColors()` | `elevatedAssistChipElevation()` | `null` | `AssistChipDefaults.ContentPadding` |
  | `SuggestionChip` | `SuggestionChipDefaults.shape` | `suggestionChipColors()` | `suggestionChipElevation()` | `suggestionChipBorder(enabled)` | `SuggestionChipDefaults.ContentPadding` |
  | `ElevatedSuggestionChip` | `SuggestionChipDefaults.shape` | `elevatedSuggestionChipColors()` | `elevatedSuggestionChipElevation()` | `null` | `SuggestionChipDefaults.ContentPadding` |
  | `FilterChip` | `FilterChipDefaults.shape` | `filterChipColors()` | `filterChipElevation()` | `filterChipBorder(enabled, selected)` | `FilterChipDefaults.ContentPadding` |
  | `ElevatedFilterChip` | `FilterChipDefaults.shape` | `elevatedFilterChipColors()` | `elevatedFilterChipElevation()` | `null` | `FilterChipDefaults.ContentPadding` |
  | `InputChip` | `InputChipDefaults.shape` | `inputChipColors()` | `inputChipElevation()` | `inputChipBorder(enabled, selected)` | `InputChipDefaults.contentPadding(avatar != null, leadingIcon != null, trailingIcon != null)` |

  Every chip also defaults `horizontalArrangement` to `<Kind>ChipDefaults.horizontalArrangement()`.
- Each chip composable has an overload taking a `ChipBorder?`, marked `@Deprecated` ("Maintained for binary compatibility"), and Expressive overloads taking `ChipShapes`. The canonical overload takes `border: BorderStroke?`, `horizontalArrangement` and `contentPadding`.
- `ArrangementSchema.Horizontal` already exists and converts through `toArrangement()` (used by `Row`, `LazyRow` and `FlowRow`). `PaddingSchema` converts through `toPaddingValues()`. The resolvers for `ChipColorsSchema`, `FilterChipColorsSchema`, `InputChipColorsSchema`, `ChipElevationSchema` and `SelectableChipElevationSchema`, and `BorderStrokeSchema.toBorderStroke()`, exist from the previous changes.
- `NavigationRail.header` is the existing single optional child-tile slot: the schema has `header: TileSchema? = null`, the DSL takes `header: (TileSchemaBuilderScope.() -> Unit)?` and builds the first tile, the holder keeps a `TileHolder<*>?` and also lists it in `tiles` so the tile can be found and updated by id, `getTileSchema()` copies it back through `.get()`, the holder builder calls `buildTileHolder(it)`, and the renderer calls `RenderChild`. `InputChipTileHolder` today keeps `tile`, `events` and a null `tiles`, and `getTileSchema()` copies only the events.
- `NavigationRailTileHolderBuilder` builds its `footer` from `header` (`footer = header?.let { buildTileHolder(it) }`). That is an existing bug in another tile, left alone here and reported; this change copies the pattern, not the bug.

## Goals / Non-Goals

**Goals:**
- Every parameter of the seven chip composables that can cross the wire is reachable from the four tiles, with the Compose default when absent.
- A chip that sets none of the new fields looks and behaves exactly as today.
- The avatar is a real tile: it can carry events and style and can be updated by id.

**Non-Goals:**
- Expressive overloads, the deprecated `ChipBorder` overloads and a filter chip selected-check icon.
- New triggers; the chips keep firing what they fire.

## Decisions

### D1. Field names and types
All new fields are nullable with a `null` default, so with `explicitNulls = false` they are absent from the JSON until set. Names follow the Compose parameters.

| Tile | New fields |
|---|---|
| `AssistChip`, `SuggestionChip` | `shape: ShapeSchema?`, `colors: ChipColorsSchema?`, `elevation: ChipElevationSchema?`, `border: BorderStrokeSchema?`, `horizontalArrangement: ArrangementSchema.Horizontal?`, `contentPadding: PaddingSchema?` |
| `FilterChip` | the same, with `colors: FilterChipColorsSchema?` and `elevation: SelectableChipElevationSchema?` |
| `InputChip` | the same, with `colors: InputChipColorsSchema?` and `elevation: SelectableChipElevationSchema?`, plus `avatar: TileSchema?` |

Fields that overlap in spirit with `style` (`border`, `contentPadding`) mean the chip's own parameters, drawn along its shape and inside its container; the KDoc of each says it is not `style.border` or `style.padding`, as in the Button.

### D2. Renderers pass the Compose default explicitly when a field is absent
Each variant branch resolves its own values, so an absent field gives, by construction, what Compose would use:

| Parameter | Resolution |
|---|---|
| `shape` | `shape?.toComposeShape() ?: <Kind>ChipDefaults.shape` |
| `colors` | `colors.resolve(<variant>Colors())`, with the base from the table above |
| `elevation` | `elevation?.resolveAssist()` (and `resolveElevatedAssist()`, `resolveSuggestion()`, `resolveElevatedSuggestion()`, `resolveFilter()`, `resolveElevatedFilter()`, `resolveInput()`) `?: <variant>Elevation()` |
| `border` | `border?.toBorderStroke() ?:` the default of the table (`<kind>Border(enabled[, selected])`, or `null` for the elevated variants) |
| `horizontalArrangement` | `horizontalArrangement?.toArrangement() ?: <Kind>ChipDefaults.horizontalArrangement()` |
| `contentPadding` | `contentPadding?.toPaddingValues() ?:` the default of the table; for the input chip `InputChipDefaults.contentPadding(avatar != null, leadingIcon != null, trailingIcon != null)` |

The canonical `BorderStroke` overload is used, never the deprecated `ChipBorder` one.

### D3. The input chip avatar is a child tile (decided by the developer)
`InputChipTileSchema.avatar: TileSchema? = null`, mirroring `NavigationRail.header`:
- **Schema and KDoc**: the avatar replaces the leading icon area at the start of the chip; when both an avatar and a leading icon are set the chip passes both, as the Compose composable does.
- **DSL**: `avatar: (TileSchemaBuilderScope.() -> Unit)? = null`, building the first tile of the block.
- **Holder**: `InputChipTileHolder` takes `avatar: TileHolder<*>?`, lists it in `tiles` (so `UpdateTiles` and the other tile editors find it by id), and `getTileSchema()` copies `avatar = avatar?.get()` next to the events.
- **Holder builder**: `avatar = avatar?.let { buildTileHolder(it) }`.
- **Renderer**: `avatar = avatar?.let { { RenderChild(it) } }`.
Because this is a stateful holder gaining a child, it follows the non-obvious-scenario rule and the developer approved it before this design. The alternatives were an `IconSchema`, which does not cover a photo, and leaving the avatar out.

### D4. Rendering and holder test strategy
Resolver behavior is already covered. This change adds renderer tests in `mosaic-client/src/jvmTest` using the existing harness (`renderTile`, pixel sampling): the container color per variant, an unset color keeping the variant default, the selected container color, the filter chip single icon color, the shape at the corner pixel, the border (custom, default outline, none on elevated), the content padding changing the node size, the arrangement changing the gap between the icon and the label, the tap firing the triggers, and, for the input chip, the avatar being drawn and the padding default changing with it. A holder test builds the input chip holder and reads the schema back with the avatar, and checks the avatar is found by id.

### D5. Additive release
No field changes meaning and no type changes, so the version goes to `2.1.0` (`gradle/libs.versions.toml`).

## Risks / Trade-offs

- **[Pixel-sampling tests depend on rendering details]** → Sample well inside the container and at the corner pixel, and compare with a chip rendered with the default. The `parity-buttons` tests showed that a color equal to the harness background gives vacuous assertions, so tests use colors that differ from white.
- **[Avatar adds holder state]** → The holder mirrors an existing, working pattern; a test reads the schema back and finds the avatar by id.
- **[Defaults that depend on other parameters]** (`filterChipBorder(enabled, selected)`, the input chip padding) → The renderer computes them from the same values the tile passes to Compose, so they stay in step.
- **[The existing `NavigationRail` footer bug]** → Not touched here; reported so it is fixed with that tile.

## Migration Plan

Additive, ships as `2.1.0`. No migration. Rollback is reverting the release; servers that do not use the new fields are unaffected either way.
