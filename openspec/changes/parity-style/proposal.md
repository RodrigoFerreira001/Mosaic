# Proposal

## Why

`StyleSchema` is the `Modifier` of every tile, and it carries only layout and decoration: window insets, margin, size, position in the parent, clip, background, border and padding. A Compose developer also reaches for `Modifier.alpha`, `rotate`, `scale`, `offset`, `shadow`, `aspectRatio` and `zIndex` all the time, and none of them can be expressed, so a backend cannot fade a tile, tilt a badge, lift a card with a shadow, keep an image square or put one tile over another. A second gap sits in the same function: `Modifier.handPointer()` exists in `HandPointer.kt` but only `SearchBar` uses it, so every other clickable tile shows the arrow cursor on desktop and web.

## What Changes

- **`StyleSchema`** gains seven optional fields: `alpha`, `rotate`, `scale`, `translate`, `shadow`, `aspectRatio` and `zIndex`, each mirroring the Compose modifier of the same name. A style that omits them renders as before.
- **New schemas** in `mosaic-core` `tile/style`: `ScaleSchema` (`x`, `y`), `TranslateSchema` (`x`, `y` in dp), `ShadowSchema` (`elevation`, `shape`, `clip`, `ambientColor`, `spotColor`) and `AspectRatioSchema` (`ratio`, `matchHeightConstraintsFirst`).
- **`styledWith`** applies them in a fixed place of its chain (see `design.md`): `aspectRatio` after `size`, `zIndex` after the position, the four transforms in a single `graphicsLayer` before `clip`, and the shadow before the clip so the background and the content stay inside it.
- **Hand pointer**: `styledWith` adds `Modifier.handPointer()` whenever it installs the click, so every tile with an `onClick` or long-click event shows the hand cursor on platforms that have a pointer.
- **DSL**: `alpha(...)`, `rotate(...)`, `scale(...)`, `translate(...)`, `shadow(...)`, `aspectRatio(...)` and `zIndex(...)` in the `style` block.
- The `StyleSchema` KDoc, the catalog and skill entries that describe the style, the showroom style page and the matrix note are updated, with a demo per field. Every new field is optional, so a payload that omits them renders as before.

## Capabilities

### New Capabilities

- `style-visual-effects`: `alpha`, `rotate`, `scale`, `translate` and `shadow` of a tile, and the schemas they use.
- `style-layout-modifiers`: `aspectRatio` and `zIndex` of a tile.
- `clickable-hand-pointer`: the hand cursor on every tile that handles a click.

### Modified Capabilities

None.

## Impact

- **Modules**: `mosaic-core` (`StyleSchema` and four new style schemas), `mosaic-server` (`StyleSchemaBuilderScope` and tests), `mosaic-client` (`StyledWith.kt`, a new shadow and graphics-layer helper and tests), `sample-server` (the style showroom page).
- **Rule 8/10 sync targets**: the `StyleSchema` KDoc, `tiles-catalog.md` and the skills where the style is described, `architecture.md` for the order `styledWith` applies, the showroom style page and the matrix note on `modifier`. No tile or event changes, so there is no per-tile catalog entry.
- **Compatibility**: additive. A client older than this change ignores the new fields (`ignoreUnknownKeys`) and renders the tile without the effect.
- **Dependencies**: none added.

## Out of Scope

- `Modifier.graphicsLayer` as a whole (blur, render effect, camera distance, `transformOrigin`, 3D rotation): `rotate` and `scale` use the center of the tile, like `Modifier.rotate` and `Modifier.scale`.
- Animating any of the new fields; a change arrives through `UpdateTiles` as before.
- `blur` of the background, already noted as not implemented.
- Per-tile parameters; no tile schema changes.
