# Design

## Context

See `proposal.md` for motivation and scope. Facts from the code and from `material3-1.12.0-alpha03-sources.jar` (the only dependency file read) that shape the approach:

- `MosaicSerializer`'s `Json` uses `encodeDefaults = true`, `explicitNulls = false` and `ignoreUnknownKeys = true`. A field with a non-null default is written to the wire for every tile, a nullable field set to `null` is omitted. There is no `coerceInputValues`.
- `ColorSchema.toComposeColor()` is `@Composable` and resolves `Theme` with an exhaustive `when` over the enum, so every new theme role forces a branch. Invalid hex resolves to `Color.Unspecified`.
- `ShapeSchema.toShape()` resolves through an exhaustive `when`; `RadiusSchema` is four `Int` dp values and cannot carry percentages without changing its type.
- Compose shares types as follows: `ButtonColors` and `ButtonElevation` serve all five button composables; `IconButtonColors` and `IconToggleButtonColors` are separate; `ChipColors` serves assist and suggestion chips, `SelectableChipColors` serves filter and input chips, with `ChipElevation` and `SelectableChipElevation`; `CardColors` and `CardElevation` serve `Card`, `ElevatedCard` and `OutlinedCard`.
- `ButtonColors` has a public `copy`, and every `*ButtonColors(...)` factory takes `Color.Unspecified` per field to mean "keep the variant default". `ButtonElevation` has no public `copy` or accessors; its factory parameters default to `internal` token constants.
- In Compose, `elevation = null` means "no shadow", which differs from "use the default"; `border = null` means no border for most variants, while `OutlinedButton` defaults to `outlinedButtonBorder()`.
- Existing tile fields can collide with the Compose parameter name (`ButtonTileSchema.shape` is an enum `SQUARE | ROUNDED`).

## Goals / Non-Goals

**Goals:**
- One reusable pattern that every `parity-*` change follows, so 40+ tiles do not each invent colors, elevation or shape handling.
- Keep every existing payload byte-for-byte valid and visually identical.
- Make the parity matrix generated from real signatures, not memory.

**Non-Goals:**
- Making old clients understand new variants (see Risks).
- Touching any tile.
- Adding a generic "any parameter" escape hatch.

## Decisions

### D1. Optional means nullable, never a non-null default
Every field added by this and later parity changes is `T? = null`. With `explicitNulls = false` the field is absent from JSON until a server sets it, so tiles that do not use it serialize exactly as before. A non-null default (such as `alpha: Float = 1f`) would be written for every tile because of `encodeDefaults = true`.
*Alternative:* non-null defaults mirroring Compose; rejected because it changes the wire form of every existing payload.

### D2. Absent resolves through Compose, never through copied constants
- **Colors:** an absent `ColorSchema?` becomes `Color.Unspecified` and is passed to the variant's own factory (`buttonColors`, `elevatedButtonColors`, `filledTonalButtonColors`, `outlinedButtonColors`, `textButtonColors`). The variant default therefore stays whatever Material says.
- **Content padding and border:** absent means the renderer does not pass the argument, so the variant default applies (`ContentPadding` vs `TextButtonContentPadding`, `outlinedButtonBorder`).
- **Elevation:** see D3, the one place where this is not directly possible.

### D3. A shared `ElevationSchema` (decided by the developer)
Elevation gets its own schema, the way shapes and colors already have `ShapeSchema` and `ColorSchema`, instead of loose dp numbers per tile. `ElevationSchema` is a sealed interface in `schemas/tile/style`, with `Dp(value)` for an explicit dp amount and `Level(level)` for a Material 3 elevation level (`LEVEL_0` to `LEVEL_5`, the spec values 0, 1, 3, 6, 8 and 12 dp). Per-component elevation types (`ButtonElevationSchema`, `CardElevationSchema`, ...) hold one nullable `ElevationSchema?` per state (default, pressed, focused, hovered, disabled where the component has them).

Compose cannot read back the per-variant defaults (`ButtonElevation` has no `copy` or accessors; its factory defaults are `internal` token constants), so changing one state while keeping the others at their defaults needs the defaults to be known. The working assumption, to be confirmed with the developer before task 4.2 starts, is a client-side table of the Material default per variant read from the tokens sources (`FilledButtonTokens`, `ElevatedButtonTokens`, ...), with the Material 3 version recorded in the matrix and the table re-verified on a version bump. The alternative is all-or-nothing per component.

"No shadow" (Compose `null`) is an elevation of `Dp(0)`, since an absent value already means "the default".

### D4. Appearance types: one per Compose type, named `<ComposeType>Schema`
Fixed from the parity matrix (each Compose type used by one or more tiles, shared exactly as Compose shares it):

| Schema | Compose type | Tiles |
|---|---|---|
| `ElevationSchema` (D3) | elevation levels and dp | every elevation below, plus `tonalElevation` and `shadowElevation` parameters |
| `ButtonColorsSchema` | `ButtonColors` | Button (all five variants) |
| `IconButtonColorsSchema` | `IconButtonColors` | IconButton |
| `ChipColorsSchema` | `ChipColors` | AssistChip, SuggestionChip |
| `FilterChipColorsSchema` | `SelectableChipColors` through `filterChipColors` | FilterChip |
| `InputChipColorsSchema` | `SelectableChipColors` through `inputChipColors` | InputChip |
| `CardColorsSchema` | `CardColors` | Card |
| `CheckboxColorsSchema` | `CheckboxColors` | Checkbox |
| `SwitchColorsSchema` | `SwitchColors` | Switch |
| `RadioButtonColorsSchema` | `RadioButtonColors` | RadioButton |
| `TextFieldColorsSchema` | `TextFieldColors` | TextField, and the anchor field of DropdownList, DatePicker, TimePicker |
| `TextSelectionColorsSchema` | `TextSelectionColors` | `TextFieldColorsSchema.selectionColors` |
| `DatePickerColorsSchema` | `DatePickerColors` | DatePicker |
| `TimePickerColorsSchema` | `TimePickerColors` | TimePicker |
| `MenuItemColorsSchema` | `MenuItemColors` | Menu, DropdownList |
| `NavigationBarItemColorsSchema` | `NavigationBarItemColors` | NavigationBar |
| `NavigationRailItemColorsSchema` | `NavigationRailItemColors` | NavigationRail |
| `WideNavigationRailColorsSchema` | `WideNavigationRailColors` | NavigationRail (modal wide rail) |
| `TopAppBarColorsSchema` | `TopAppBarColors` | TopAppBar |
| `ButtonElevationSchema` | `ButtonElevation` | Button |
| `ChipElevationSchema` | `ChipElevation` | AssistChip, SuggestionChip |
| `SelectableChipElevationSchema` | `SelectableChipElevation` | FilterChip, InputChip |
| `CardElevationSchema` | `CardElevation` | Card |
| `FloatingActionButtonElevationSchema` | `FloatingActionButtonElevation` | FloatingActionButton |

Field names mirror the parameters of the public factories (`ButtonDefaults.buttonColors`, `TextFieldDefaults.colors`, ...), because that is what a Compose developer writes. Two decisions follow from that, both made by the developer: `SelectableChipColors` is one Compose type but `filterChipColors` takes a single `iconColor` while `inputChipColors` takes `leadingIconColor` and `trailingIconColor`, so the two chips get one schema each; and `TextFieldColors` is built by `TextFieldDefaults.colors` (`*IndicatorColor`) and `OutlinedTextFieldDefaults.colors` (`*BorderColor`) for the same four states, so a single schema uses the type's `*IndicatorColor` names and they paint the border for the outlined kind. Two parameters that are not a plain `Color` get nested schemas: `selectionColors` (`TextSelectionColorsSchema`) and `DatePickerColorsSchema.dateTextFieldColors` (`TextFieldColorsSchema`).

Parameters that Compose takes as plain values (`containerColor`, `contentColor`, `color`, `trackColor`, `tonalElevation`, `shadowElevation`, `shape`) use `ColorSchema`, `ElevationSchema` and `ShapeSchema` directly on the tile, with no wrapper type; this covers FloatingActionButton, Badge, BottomAppBar, NavigationBar, the progress indicators, Menu and Tooltip. `IconToggleButtonColors` is not created because no tile uses toggle buttons yet. Types are not created for composables that are not tiles (overlays); they are decided when `parity-feedback` reaches them.

They are plain `@Serializable @Immutable` data classes, not polymorphic, so they need no `MosaicSerializer` registration (Rule 7 applies to `TileSchema` and `EventSchema` subclasses). They live in the existing `schemas/tile/style` package because Rule 3 forbids new sub-packages.
*Alternative:* create each type in its own family change. It avoids types with no consumer for a while, but spreads the convention across eight changes and makes the "shared where Compose shares" rule harder to check; the approved plan put them in the foundations change, so this design keeps that.

### D5. Name collisions are never resolved by convention (decided by the developer)
There is no naming rule for collisions. When a Compose parameter name is already used by a schema field of an incompatible type, or an existing field with a different name serves the same purpose (for example the `ButtonTileSchema.shape` enum against Compose's `shape: Shape`), implementation stops, explains what the two fields are, and asks the developer how to proceed with suggestions. Fields without a conflict keep the Compose name (`colors`, `elevation`, `border`, `contentPadding`). Foundations touches no tile, so the first such stop is expected in the `parity-buttons` change.

### D6. `ShapeSchema` additions (approved by the developer)
The developer also opened the door to bringing over other `MaterialTheme` concepts Mosaic lacks; the matrix lists those gaps (shape tokens, elevation levels, motion scheme, Expressive typography) as candidates and only the shape tokens and `ElevationSchema` are built here.

All new subtypes, so existing ones are untouched:
- `CutCornerRectangle(radius: RadiusSchema)` → `CutCornerShape` with the four dp sizes.
- `RoundedCornerPercentRectangle(percent: CornerPercentSchema)` and `CutCornerPercentRectangle(percent: CornerPercentSchema)`; `CornerPercentSchema` has `topStart`, `topEnd`, `bottomStart`, `bottomEnd` as `Int` percent. Compose's `RoundedCornerShape(percent)` takes percent of the shorter side.
- `Theme(value: Theme.Shape)` → reads `MaterialTheme.shapes` at render time, mirroring `ColorSchema.Theme(value: Theme.Color)`. `Theme.Shape` is `EXTRA_SMALL`, `SMALL`, `MEDIUM`, `LARGE`, `LARGE_INCREASED`, `EXTRA_LARGE`, `EXTRA_LARGE_INCREASED` and `EXTRA_EXTRA_LARGE`; the three increased and extra-extra tokens exist in `Shapes` in this version, are public without an opt-in, and are marked experimental in KDoc.
- Out-of-range values are clamped on resolve (negative dp to 0, percent to `0..100`) so a bad value from a backend cannot crash rendering; Compose itself throws on a negative corner size. `ShapeSchema.toShape()` stays a public non-composable function so external custom renderers keep compiling; for `Theme` it returns the Material 3 defaults (`ShapeDefaults`). The new `@Composable toComposeShape()` reads `MaterialTheme.shapes`, and `styledWith` and the Tooltip renderer use it, so theme tokens follow a customized host theme.
*Alternative:* change `RadiusSchema` to carry percentages; rejected as a breaking wire change.

### D7. `ColorSchema` additions
- Append to `Theme.Color`: `PRIMARY_FIXED`, `PRIMARY_FIXED_DIM`, `ON_PRIMARY_FIXED`, `ON_PRIMARY_FIXED_VARIANT`, the same four for `SECONDARY` and `TERTIARY`, and `SURFACE_TINT` (all present in `ColorScheme` in this version). Enum values serialize by name, so order is irrelevant.
- `Theme` gains `alpha: Float? = null`. Resolve is `role.copy(alpha = alpha.coerceIn(0f, 1f))` when present.
- `toComposeColor()` gets the new branches. The server `ColorHelper.kt` gets one `themeColor…()` helper per new role and a way to pass the alpha, following the existing helpers. The KDoc helper list is updated.

### D8. Server DSL and client resolvers mirror existing files
Server: shape helpers extend `ShapeHelper.kt`; appearance schemas get top-level helper functions next to it (`buttonColors(...)`, `buttonElevation(...)`), taking `ColorSchema?` so `color(themeColorPrimary())` composes. Client: resolvers are extension functions in the flat `extensions` package, one file per schema, mirroring `ColorSchemaExtensions.kt` and `RadiusSchemaExtensions.kt`. No holder or definition changes, because no tile changes.

### D9. The parity matrix is a file in the change, then in the repository
Written from the sources jar signatures and kept at `.claude/context/parity-matrix.md` next to the catalogs so later changes and AGENTS.md can reference it. Each `parity-*` change flips its rows from `missing` to `mapped`.

### D10. Process for this initiative
This change follows the developer's decisions of 2026-12-04: builds and tests may be run and reported, and the `TODO()` placeholder rules for renderers and runners do not apply. The matching rules were removed from `openspec/config.yaml` (the "no build commands" task rule, the `TODO()` placeholder rule and the "do not run gradlew" apply guidance), so OpenSpec no longer contradicts the tasks.

## Risks / Trade-offs

- **[Old client, new server]** A client built before this change fails to decode a screen that uses a new theme role or a new shape subtype, because enum values and polymorphic subtypes are strict and there is no `coerceInputValues`. → Document in the skill and KDoc that new variants require a minimum client version, and keep using the existing version endpoint to gate them; do not change deserialization globally in this change.
- **[Token table drift]** (D3 option 1) → Matrix records the Material 3 version; a version bump must re-verify the table in the same change.
- **[Alpha Material 3]** Expressive shape tokens and `ButtonShapes` can change between alphas. → Marked experimental; `ButtonShapes` (press-morphing) is left `missing` in the matrix.
- **[Types without a consumer until the family changes land]** Several appearance schemas exist before any tile uses them. → They are small data classes with resolvers, covered by the showroom Style pages and exercised by the first `parity-*` change that uses each.
- **[Clamping hides bad data]** Out-of-range values are silently clamped. → Acceptable now; the logger work (front C) decides whether clamps are reported.

## Migration Plan

Purely additive: ship in a minor release (`1.9.0`). No data migration. Rollback is reverting the release; servers that have not used the new variants are unaffected by either direction.
