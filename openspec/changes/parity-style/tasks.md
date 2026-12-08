# Tasks

## 1. Schemas

- [x] 1.1 In `mosaic-core` add `ScaleSchema`, `TranslateSchema`, `ShadowSchema` and `AspectRatioSchema` in `tile/style` and the fields `alpha`, `rotate`, `scale`, `translate`, `shadow`, `aspectRatio` and `zIndex`, all `= null` at the end of `StyleSchema`, with KDoc (the order of application, the difference between `alpha` here and in a background, `translate` against layout, the `shadow.clip` default, the ignored non-positive ratio); verify with core tests that a style round-trips with and without the fields, an untouched style encodes none and an older payload decodes.

## 2. Server DSL

- [x] 2.1 Add `alpha`, `rotate`, `scale`, `translate`, `shadow`, `aspectRatio` and `zIndex` to `StyleSchemaBuilderScope`, with KDoc, reusing the `elevation`, shape and color helpers; verify with `mosaic-server` tests that each reaches the schema, a style that sets none has none, and the rest of the style is untouched.

## 3. Client

- [x] 3.1 In `mosaic-client` add the modifier helper that resolves `ShadowSchema` and the four transforms into one `graphicsLayer`, and call it from `styledWith` in the order of D3 (aspect ratio after size and skipped for a match-parent-size tile or a ratio of zero or less, z-index after the position, the layer, the shadow before the clip); verify the client compiles and the existing client tests pass.
- [x] 3.2 Add the hand pointer to the click branch of `styledWith`; verify the client compiles and the existing client tests pass.
- [x] 3.3 Add `jvmTest` tests: alpha by pixel (a half-faded solid tile, the child faded with it, the product with a background alpha), rotation and scale by bounds and pixels with the neighbors not moving, translation moving the drawn tile and a tap landing where it is drawn, a shadow drawing outside the tile edge and respecting `shape` and `clip = false`, an aspect ratio giving a square and a two-to-one tile and being ignored for zero, `size` winning when both dimensions are fixed, `matchParentSize` ignoring it, a z-index drawing a first child over a second, the hand cursor on a tile with a click event and none on a tile without, and an untouched style rendering as before; verify they pass.

## 4. Documentation and showroom

- [ ] 4.1 Sync the docs: `StyleSchema` KDoc (the numbered order of application), the style sections of `tiles-catalog.md` and the skill references, the `styledWith` order in `architecture.md` and `skill/mosaic`, and the `modifier` note of `parity-matrix.md`; verify with a script that each of the seven fields and the hand cursor appear in every place that describes the style.
- [ ] 4.2 Add to the showroom style page (`StyleScreenBuilder.kt`) a demo per field, including a shadow with `clip = false`, a transform on a clickable tile, overlapping children ordered by z-index and a clickable tile for the hand cursor, each with a short note when its behavior is not obvious; verify `sample-server` compiles.

## 5. Integration

- [ ] 5.1 Run the full build in one limited JVM and release every process started, then compare the screens served by the old and the new `sample-server` for every screen and detail page; verify only the style page and any page with clickable tiles differ in ways the change explains.
- [ ] 5.2 Confirm the Rule 8 and Rule 10 sync with a script (KDoc, catalog, skills, showroom, matrix note), confirm `gradle/libs.versions.toml` still reads `2.0.0`, and update `ROADMAD.md` (mark `parity-style` done); verify the script reports no missing entry.
