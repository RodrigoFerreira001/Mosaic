# Proposal

## Why

Mosaic tiles map onto Material 3 composables, but only partially: the `Button` renderer passes `modifier`, `onClick`, `enabled`, `shape` and `content`, while `Button` in `material3-1.12.0-alpha03` also takes `colors`, `elevation`, `border`, `contentPadding` and an `shapes` overload. No tile exposes any of these, so a backend author cannot reach what a Compose developer reaches. Before touching 48 tiles one by one, the shared building blocks they all need (appearance types, shapes, theme color tokens) and a single source of truth for what is and is not mapped must exist, otherwise each family change would reinvent them inconsistently.

## What Changes

- Add a **parity matrix** (`parity-matrix.md` in this change) with one row per tile: the composable(s) its renderer calls, every parameter of those composables read from the `material3-1.12.0-alpha03` sources, a status (`mapped`, `missing`, `not-serializable`) and the schema field that carries it. It drives every later `parity-*` change.
- Add a **catalog of non-serializable parameters** (`interactionSource`, lambdas, `Modifier`, `Painter`, custom `FlingBehavior`, hoisted state) with the Mosaic-side substitute for each, or an explicit "not mapped" decision.
- Add **shared appearance schemas** in `mosaic-core`, mirroring where Compose itself shares a type: `ButtonColors` is one type for `Button`, `ElevatedButton`, `FilledTonalButton`, `OutlinedButton` and `TextButton`; `IconButtonColors`, chip colors, text field colors, card colors and the rest are their own types. Every color field is a `ColorSchema`. Elevation types follow the same rule. `BorderSchema` and `PaddingSchema` are reused, not duplicated.
- Extend `ShapeSchema` **additively** with cut-corner shapes, percent-sized corners (rounded and cut) and Material 3 shape tokens (`extraSmall` ... `extraExtraLarge`). Per-corner dp radii already exist through `RadiusSchema` and stay as they are.
- Extend `ColorSchema.Theme.Color` with the missing Material 3 roles (`*_FIXED`, `*_FIXED_DIM`, `ON_*_FIXED`, `ON_*_FIXED_VARIANT`, `SURFACE_TINT`) and let a theme color carry an alpha.
- Add the matching `mosaic-server` DSL helpers for every new schema value, and the client resolvers that turn the new schemas into Compose values.
- No tile is changed in this change; tiles adopt the new types in the `parity-*` family changes.

All changes are additive: new fields are optional, existing JSON still deserializes, and every default reproduces today's rendering.

## Capabilities

### New Capabilities

- `compose-parity-matrix`: the maintained mapping of every tile to its Compose/Material 3 composables and parameters, including the catalog of parameters that cannot be serialized.
- `component-appearance-schemas`: shared, serializable appearance types (colors and elevation per Compose type family) that tile schemas reference, with Compose defaults when a value is absent.
- `shape-schema`: the set of shapes a schema can express and how each resolves to a Compose `Shape`.
- `color-schema`: the set of color values a schema can express, including Material 3 theme roles and theme roles with alpha, and how each resolves to a Compose `Color`.

### Modified Capabilities

None. The only existing spec, `trigger-registry`, is untouched.

## Impact

- **Modules**: `mosaic-core` (new schemas, `ShapeSchema` and `ColorSchema` extensions, `MosaicSerializer` registration), `mosaic-server` (DSL helpers), `mosaic-client` (resolvers in `ColorSchemaExtensions.kt`, `ShapeSchemaExtensions.kt` and new ones for colors/elevation). `sample-server` gets showroom coverage of the new shapes and colors in the Style pages; `sample-client` is untouched.
- **Rule 8 sync targets** (KDoc, `.claude/context` catalogs, `skill/mosaic*`, showroom): impacted for `ShapeSchema`, `ColorSchema` and each new appearance schema. Tile catalogs are not impacted because no tile changes here.
- **Compatibility**: no breaking changes. The existing `ButtonTileSchema.shape` enum and every other tile field keep their names and meaning. New fields that would collide with an existing name get a distinct name, decided in `design.md`.
- **Dependencies**: none added.

## Out of Scope

- Changing any tile schema, builder, renderer or showroom page; that is the `parity-buttons`, `parity-chips`, `parity-inputs`, `parity-media-text`, `parity-containers`, `parity-navigation-bars`, `parity-feedback` and `parity-style` changes.
- New tiles (Slider, SegmentedButton, ListItem, ...); that is front B of the roadmap.
- Material 3 Expressive types such as `ButtonShapes` morphing, button sizes and `MaterialShapes` polygons beyond the tokens listed above; they are listed in the matrix as `missing` and scheduled with their tiles.
- Logger and test work.
- `StyleSchema` additions (`alpha`, `rotate`, `shadow`, ...), covered by `parity-style`.
