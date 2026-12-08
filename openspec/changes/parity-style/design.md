# Design

## Context

See `proposal.md` for motivation and scope, and the archived `parity-foundations` through `parity-feedback` changes for the conventions this change reuses.

- **`styledWith` is the one chain.** `mosaic-client/.../ui/modifiers/StyledWith.kt` applies, in order: window insets, margin, `size` (skipped for `matchParentSize` in a `Box`), `position` (`align`), clip, background (with its own `alpha`), the single `combinedClickable` when the tile passes `onClick` or `onLongClick`, border and padding. Every tile renderer calls it, so a field handled there reaches all 49 tiles.
- **`Modifier.handPointer()`** is `pointerHoverIcon(PointerIcon.Hand)` in `HandPointer.kt`; only `SearchBarTileRenderer` calls it.
- **`StyleSchema`** has nine fields, all but `size` optional, and a companion `default()`. The builder is `StyleSchemaBuilderScope`, one function per field. `OffsetSchema` (x/y in dp, `null` meaning the far edge) already exists but belongs to gradient positions. `BackgroundSchema.alpha` fades only the fill.
- **Elevation values** are `ElevationSchema` (dp or level) and colors are `ColorSchema`, resolved by the existing client extensions.

## Goals / Non-Goals

**Goals**
- Seven optional style fields that mirror the Compose modifiers, with the current look when absent.
- The hand cursor on every tile that owns a click.

**Non-Goals**
- A general `graphicsLayer`, animation of the fields, per-tile parameters, `blur`.

## Decisions

### D1. Fields and types
| Field | Type | Compose |
|---|---|---|
| `alpha` | `Float?` | `Modifier.alpha(alpha)`, limited to `0..1` |
| `rotate` | `Float?` (degrees, clockwise) | `Modifier.rotate(degrees)` |
| `scale` | `ScaleSchema?` (`x: Float`, `y: Float? = null`, `null` meaning `x`) | `Modifier.scale(scaleX, scaleY)` |
| `translate` | `TranslateSchema?` (`x: Int = 0`, `y: Int = 0`, dp) | `graphicsLayer.translationX/Y` |
| `shadow` | `ShadowSchema?` (`elevation: ElevationSchema`, `shape: ShapeSchema?`, `clip: Boolean?`, `ambientColor: ColorSchema?`, `spotColor: ColorSchema?`) | `Modifier.shadow(elevation, shape, clip, ambientColor, spotColor)` |
| `aspectRatio` | `AspectRatioSchema?` (`ratio: Float`, `matchHeightConstraintsFirst: Boolean? = null`) | `Modifier.aspectRatio(ratio, matchHeightConstraintsFirst)` |
| `zIndex` | `Float?` | `Modifier.zIndex(zIndex)` |

All fields sit at the end of the constructor with `= null`, so positional callers and old payloads keep working, and with `explicitNulls = false` an untouched style encodes none of them.

### D2. Names and collisions (decided with the user)
- `alpha` keeps the Compose name. `BackgroundSchema.alpha` fades only the fill and `Image`/`AsyncImage` have their own: the KDoc of each states the difference, and when both the style and the background set it the effects multiply.
- The displacement is `translate`, not `offset`, with a new `TranslateSchema`: the existing `OffsetSchema` is a gradient position where `null` means infinity, which is wrong here. `translate` follows `graphicsLayer.translationX/Y`, which moves what is drawn and not the layout; `Modifier.offset` (which moves the layout box) is not carried.
- `shadow` is a schema that mirrors `Modifier.shadow` in full, not a bare elevation.

### D3. Order of application in `styledWith`
```
windowInsets → margin → size → aspectRatio → position → zIndex
  → graphicsLayer(alpha, rotate, scale, translate) → shadow → clip → background → click(+ hand pointer) → border → padding
```
- `aspectRatio` follows `size` so a tile that fills the width and wraps the height gets its height from the ratio; it is skipped when `matchParentSize` applies and when `ratio <= 0` (Compose throws on a non-positive ratio). When `size` fixes both dimensions (`Fixed` width and `Fixed` height) the modifier is skipped on purpose: Compose's `aspectRatio` would otherwise draw a child larger than its tight slot, so `size` decides.
- `zIndex` follows `position` because both read the parent scope; it is a placement modifier and does not touch layout.
- One `graphicsLayer` carries the four transforms, so a tile that sets several makes one layer, around the center. It comes after margin and size so the pivot is the tile's own box and the margin never moves; it comes before shadow, clip, background and click so everything the tile draws and its hit area transform together. With `alpha < 1` the layer composites the content as a group, like `Modifier.alpha`.
- `shadow` comes before `clip` and `background` so the clip cuts the content inside the shadow's shape. Its `shape` defaults to the style's clip shape, otherwise a rectangle; its `clip` left out follows Compose (`elevation > 0`).

### D4. Hand pointer
`styledWith` appends `Modifier.handPointer()` in the same `thenIf` that installs `combinedClickable`, so the condition is the one that already decides if a tile is clickable. `pointerHoverIcon` does nothing where there is no pointer, so Android and iOS are unaffected. `SearchBarTileRenderer` keeps its own call, which also covers its text field.

### D5. Where the code lives
A new `extensions`/modifier helper in `mosaic-client` resolves the schemas (`ShadowSchema` to `Modifier.shadow`, the transforms to `graphicsLayer`), next to `Position.kt`; `StyledWith.kt` only calls it. `StyleSchemaBuilderScope` gets one function per field, with KDoc, and `ShadowSchema` reuses the existing `elevation(...)`, shape and color helpers.

## Risks / Trade-offs

- **Hit testing on transformed tiles.** A rotated or scaled tile is hit where it is drawn, which `graphicsLayer` already does; a test covers a translated click.
- **`shadow.clip` default.** Following Compose means a shadow clips the content to the shape by default; the KDoc and the demo say so and show `clip = false`.
- **Offscreen layers.** `alpha < 1` or a big transform on a long list can cost a layer per tile; this is Compose's own cost for the same modifiers and is noted in the KDoc.
- **Old clients.** They ignore the fields and draw the tile plain, so a backend that depends on the effects needs a client updated to this release.
- **`aspectRatio` with unbounded constraints.** Inside a scrolling parent with no bounded dimension Compose cannot resolve the ratio and the tile keeps its own size; documented in the KDoc, as Compose does.
