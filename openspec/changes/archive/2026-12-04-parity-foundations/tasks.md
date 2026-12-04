# Tasks

## 1. Decisions and the parity matrix

- [x] 1.1 Record the developer's answers on design decisions D3 (elevation approach), D5 (name collisions) and D6 (`ShapeSchema` additions) in `design.md`; verify `design.md` states the chosen option for each and tasks 3 and 4 match it. Do not start groups 3 or 4 before this.
- [x] 1.2 Extract the public signatures of every composable called by the renderers under `mosaic-client/.../implementations/tile/tiles/**` from `material3-1.12.0-alpha03-sources.jar` (read only that jar, into the scratchpad, never into the repository); verify the extracted list names a composable for each of the tiles registered in `MosaicSerializer.defaultTileSerializers`, or marks the tile as Mosaic-only.
- [x] 1.3 Write `openspec/changes/parity-foundations/parity-matrix.md` with one entry per tile, every parameter of every listed composable and overload carrying one status (`mapped`, `missing`, `not-serializable`), the schema field for `mapped`, the planned `parity-*` change for `missing`, and the Material 3 version; verify the entry count equals the tile serializer count and no parameter row is without a status.
- [x] 1.4 Add the non-serializable catalog to the matrix (interaction source, lambdas and slots, `Modifier`, `Painter`, custom `FlingBehavior`, hoisted state, each with its decision); verify every `not-serializable` row in the matrix points at a catalog category.
- [x] 1.5 Derive the final list of appearance schemas from the matrix (one per Compose type shared by tiles, as in the `component-appearance-schemas` spec) and update D4 in `design.md`; verify each listed schema cites the Compose type and the tiles that will use it.

## 2. Theme color roles and alpha

- [x] 2.1 In `ColorSchema` add the `Theme.Color` values `PRIMARY_FIXED`, `PRIMARY_FIXED_DIM`, `ON_PRIMARY_FIXED`, `ON_PRIMARY_FIXED_VARIANT`, the same four for `SECONDARY` and `TERTIARY`, and `SURFACE_TINT`, and add `alpha: Float? = null` to `Theme`; update the schema KDoc (variants, helper list, alpha behavior); verify with a `mosaic-core` common test that a `Theme` without alpha encodes with no `alpha` key and that a payload from before this change still decodes.
- [x] 2.2 Extend `ColorSchema.toComposeColor()` in `mosaic-client/.../extensions/ColorSchemaExtensions.kt` with the new roles and the alpha (clamped to `0..1`); verify the file has no non-exhaustive `when` and that the showroom page from 2.4 renders each new role and alpha value.
- [x] 2.3 Add a `themeColor…()` helper per new role and an alpha option to `mosaic-server/.../builder/color/ColorHelper.kt`; verify with a `mosaic-server` test that each helper builds the matching `ColorSchema.Theme`, with and without alpha.
- [x] 2.4 Sync for colors: update the catalog and skill text that describe `ColorSchema` (`.claude/context`, `skill/mosaic-server/SKILL.md` and its references, `skill/mosaic/` if it lists color roles) and add the new roles and alpha swatches to the style page `sample-server/.../screens/style/StyleScreenBuilder.kt`; verify with `grep` that no document still lists the old 35 roles as complete, and that the style page serializes.

## 3. Shapes

- [x] 3.1 In `ShapeSchema` add `CutCornerRectangle`, `RoundedCornerPercentRectangle`, `CutCornerPercentRectangle` (with a `CornerPercentSchema`) and `Theme` (with `Theme.Shape`) as chosen in D6, each with `@SerialName`, and update the KDoc; verify with a `mosaic-core` common test that every variant round-trips through `MosaicSerializer` and that the three existing variants still decode from their earlier JSON.
- [x] 3.2 Extend `ShapeSchema.toShape()` in `mosaic-client/.../extensions/ShapeSchemaExtensions.kt` and make `toShape()` composable for `Theme` against `MaterialTheme.shapes`, clamping negative dp to 0 and percent to `0..100`; verify the existing call sites in `styledWith` compile unchanged and that the showroom page from 3.4 shows each variant.
- [x] 3.3 Add the matching helpers to `mosaic-server/.../builder/style/ShapeHelper.kt` and to the `StyleSchemaBuilderScope` shape helpers (`cutCornerShape`, percent variants, `themeShape(token)`); verify with a `mosaic-server` test that each helper builds the expected `ShapeSchema` and that `clip(...)` accepts every variant.
- [x] 3.4 Sync for shapes: update the docs and skills that describe shapes, and add every new variant to `StyleScreenBuilder.kt` (clip and border examples, a token that follows a theme change); verify `grep` finds no doc listing only three shapes and the page serializes.

## 4. Appearance schemas

- [x] 4.1 Create the colors schemas listed in D4 (`ButtonColorsSchema`, `IconButtonColorsSchema`, `ChipColorsSchema`, `FilterChipColorsSchema`, `InputChipColorsSchema`, `CardColorsSchema`, `CheckboxColorsSchema`, `SwitchColorsSchema`, `RadioButtonColorsSchema`, `TextFieldColorsSchema`, `TextSelectionColorsSchema`, `DatePickerColorsSchema`, `TimePickerColorsSchema`, `MenuItemColorsSchema`, `NavigationBarItemColorsSchema`, `NavigationRailItemColorsSchema`, `WideNavigationRailColorsSchema`, `TopAppBarColorsSchema`) in `schemas/tile/style`, each field `ColorSchema?` named after the parameters of the Compose type read from the sources, with KDoc naming the Compose type and the tiles that will use it; verify with a `mosaic-core` common test that an empty value and a partial value round-trip and that an empty value encodes with no fields.
- [x] 4.2 First confirm with the developer how absent per-state elevations resolve (default table versus all-or-nothing, see D3). Then create `ElevationSchema` (sealed: `Dp`, `Level`) and the elevation schemas built on it (`ButtonElevationSchema`, `ChipElevationSchema`, `SelectableChipElevationSchema`, `CardElevationSchema`, `FloatingActionButtonElevationSchema`), nullable fields; verify with the same style of round-trip test; the clamp of a negative dp value is verified with the resolvers in task 4.3.
- [x] 4.3 Add client resolvers, one file per schema in `mosaic-client/.../extensions`, mapping an absent color to `Color.Unspecified` for the variant's own `*Colors` factory (D2) and, for elevation, applying the option chosen in D3; if option 1, add the per-variant token table read from the tokens sources and cite the Material 3 version; verify with desktop compose ui-tests that a partially overridden colors value changes only the specified colors, that an absent one renders as before, that every elevation recipe equals the Compose default (a drift guard that fails on a mismatch) and that out-of-range values are clamped.
- [x] 4.4 Add server DSL helpers for each schema next to `ShapeHelper.kt`, taking `ColorSchema?` and `Int?` dp; verify with a `mosaic-server` test that building each schema from the DSL yields the expected value and that JSON from an untouched tile is unchanged.
- [x] 4.5 Sync for appearance schemas: document each schema and the "shared where Compose shares" rule in the skill (`skill/mosaic-server`), add the rule to `architecture.md`, and add an appearance section to `StyleScreenBuilder.kt` explaining that tiles adopt these in the `parity-*` changes; verify the skill lists every schema created in 4.1 and 4.2.

## 5. Matrix hand-off and release

- [x] 5.1 Move the finished matrix to `.claude/context/parity-matrix.md`, link it from `AGENTS.md` (Extended Reference table and Rule 8) and from `skill/mosaic/SKILL.md`, and require a matrix update for any tile added or removed; verify the links resolve and `AGENTS.md` states the matrix rule.
- [x] 5.2 Rewrite `ROADMAD.md` so its parity items point to the `parity-*` changes and mark which matrix rows each will flip; verify every item that overlaps the matrix (progress colors, long press, `LocalBoxScope`, `Badge` slot, `TopAppBar` scroll, `SearchBar`, rich text) appears under exactly one change.
- [x] 5.3 Bump `mosaic` in `gradle/libs.versions.toml` to `1.9.0`; verify the version appears once and the publishing modules read it from the catalog.

## 6. Integration checks

- [x] 6.1 Build and test: run the `mosaic-core`, `mosaic-server` and `mosaic-client` builds and the `mosaic-core` and `mosaic-server` tests, and the sample server and desktop client builds; verify all pass and report any failure with its output (the iOS simulator test tasks cannot run on a machine without a simulator SDK and are reported as such).
- [x] 6.2 Compatibility check: load a screen JSON captured from the current showroom (before this change) into the new client and compare it with the same screen on the old build; verify the serialized JSON of the old screen has no new keys and is identical once random ids are normalized; the on-screen render is confirmed by the developer in the sample client.
- [x] 6.3 Old client check: serve a screen that uses a new theme role to a client built before this change and record the failure mode; verify the skill documents it and the version-gating advice.
- [x] 6.4 Confirm the Rule 8 sync for every changed schema (KDoc, catalog or skill text, showroom) before archiving; verify with a final `grep` for each new schema and variant name in `skill/`, `.claude/context/` and `sample-server`.

## Workflow follow-up

- Archive the change after the developer approves the matrix and the Rule 6 decisions.
- The `parity-buttons` change is the first consumer of these types and should be proposed next.
