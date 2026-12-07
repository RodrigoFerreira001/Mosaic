# Proposal

## Why

`Icon`, `Image`, `AsyncImage` and `Badge` render no interaction: they never read the `OnClick` and `OnLongPress` events a screen declares on them, so a tappable label or avatar needs a wrapping container. `Icon` has no accessibility description, `Image` and `AsyncImage` cannot tint, filter or recolor what they draw, and `AsyncImage` has no placeholder, error or fallback image. There is also no way to write text with mixed styling, inline icons or links: `SimpleText` styles its whole string one way. The parity matrix (`.claude/context/parity-matrix.md`) lists the missing image parameters; this change closes them and adds the rich text tile.

## What Changes

- **Leaf tiles become interactive** (`Icon`, `Image`, `AsyncImage`, `Badge`, and the new `RichText`): each declares `OnClick` and `OnLongPress` in `@Triggers` and its renderer wires them through `styledWith`, using the same rule as every other tile, a tile is only made interactive when an event for the trigger is declared. A leaf with no such event renders exactly as before.
- **`Icon`**: `contentDescription` on the tile, the parameter `Icon` of Material 3 has.
- **`Image`**: `colorFilter` (`ColorFilterSchema`).
- **`AsyncImage`**: `colorFilter`, `filterQuality` (`FilterQualitySchema`) and the Coil `placeholder`, `error` and `fallback` painters (`PainterSchema`: a drawable resource or a solid color).
- **New shared schemas** in `mosaic-core` (package `tile.style`): `ColorFilterSchema` (`Tint`, `ColorMatrix`, `Lighting`), `BlendModeSchema` (every Compose `BlendMode`), `FilterQualitySchema` and `PainterSchema` (`Resource`, `Color`).
- **New tile `RichText`** (`RichTextTileSchema`): a string plus a list of `TextSpan`, folded by the client into a Compose `AnnotatedString`. It takes the same whole-text fields as `SimpleText` and the spans cover: style spans (typography token, color, background, font size, weight, style and family, letter spacing, underline and strikethrough, superscript, subscript), paragraph spans (alignment, line height, indent), links (URL, and clickable with a tag), and inline icons. Full parameter set, DSL (`RichText(...)` and a builder that computes the span ranges), definition, renderer, holder, holder builder and registration.
- **New trigger `OnTextLinkClick(tag)`**, fired by a clickable link of `RichText`, carrying the link's tag so events can be wired per link.
- **Docs and parity matrix**: tile catalog, skills, showroom pages (a new `RichText` detail page and catalog card, and a variation per new parameter on the others), and the matrix (the image rows flip to `mapped`, `RichText` gets an entry, the tile count goes from 48 to 49).
- Every new field is optional: an absent value keeps today's behavior. The framework version stays `2.0.0`, the version the whole parity roadmap ships as.

## Capabilities

### New Capabilities

- `leaf-tile-interaction`: which leaf tiles react to `OnClick` and `OnLongPress`, when a leaf becomes interactive, and the `Icon` accessibility description.
- `image-tiles`: the color filter, filter quality and painters of `Image` and `AsyncImage`, and the schemas that carry them.
- `rich-text-tile`: the `RichText` tile, its spans, links, inline icons and its trigger.

### Modified Capabilities

None.

## Impact

- **Modules**: `mosaic-core` (schemas, one tile, one trigger, `MosaicSerializer`), `mosaic-server` (DSL, helpers, builders), `mosaic-client` (renderers, new tile files, `MosaicModules`), `sample-server` (showroom pages, catalog card).
- **Rule 8 sync targets**: `Icon`, `Image`, `AsyncImage`, `Badge` and the new `RichText`, in KDoc, `tiles-catalog.md`, `skill/mosaic-server`, `skill/mosaic` and `skill/mosaic-client` where the tile count or mechanisms are cited, showroom, and the parity matrix.
- **Compatibility**: additive. A payload written before this change decodes and renders as before. Clients older than the roadmap's 2.0.0 cannot decode a screen that uses the new tile or fields.
- **Dependencies**: none added. The Coil `AsyncImage` overload with `placeholder`, `error` and `fallback` is part of the Coil already in use.

## Out of Scope

- `AsyncImage` `imageLoader` and `transform` (a platform object and a function, not serializable), and `onTextLayout` and `onState` payloads.
- SpanStyle and ParagraphStyle properties that need a model of their own and have no ask yet: `brush`, `shadow`, `fontFeatureSettings`, `fontSynthesis`, `textGeometricTransform`, `localeList`, `drawStyle`, `textDirection`, `lineBreak` and `hyphens`. They stay `missing` in the matrix.
- Badge colors (`parity-feedback`), the `Text` overload of `SimpleText` with `AnnotatedString` (replaced by the `RichText` tile) and selection (`SelectionContainer`, `parity-containers`).
- `SimpleText`: it stays as it is, with no new field, no new trigger and no change to its renderer. It is only the model of the whole-text fields of `RichText`.
