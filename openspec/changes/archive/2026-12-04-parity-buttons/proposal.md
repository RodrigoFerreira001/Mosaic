# Proposal

## Why

`Button`, `IconButton` and `FloatingActionButton` render Material 3 composables but pass them only `modifier`, `onClick`, `enabled` and, for `Button`, a two-value shape. The parity matrix (`.claude/context/parity-matrix.md`) lists their colors, elevation, border, content padding and shape as `missing`, so a backend cannot restyle a button the way a Compose developer does. The schemas that carry these values already exist (`parity-foundations`); this change wires them into the three tiles and finishes the first family of the parity roadmap.

## What Changes

- **New `BorderStrokeSchema(color, thickness)`**, the schema for every Compose parameter typed `BorderStroke` (`Button.border`, `OutlinedIconButton.border` here, and the chips, cards and menus in later changes). It mirrors `BorderStroke`, which has a width and a color and takes its shape from the component, so it has no radius. It is distinct from `BorderSchema`, which `style.border` uses and which carries its own `radius`.
- **`Button`** (all five variants): add `colors` (`ButtonColorsSchema`), `elevation` (`ButtonElevationSchema`), `border` (`BorderStrokeSchema`) and `contentPadding` (`PaddingSchema`). Each is optional; an absent value keeps the Compose default of the selected variant.
- **`IconButton`** (all four variants): add `colors` (`IconButtonColorsSchema`) and `shape` (`ShapeSchema`), plus `border` (`BorderStrokeSchema`), which only the outlined variant takes in Compose.
- **`FloatingActionButton`** (all three sizes): add `shape` (`ShapeSchema`), `containerColor` and `contentColor` (`ColorSchema`, passed directly because Compose has no colors type for it) and `elevation` (`FloatingActionButtonElevationSchema`).
- **BREAKING** — `ButtonTileSchema.shape` changes from the enum `SQUARE | ROUNDED` to `ShapeSchema?`, so the Button takes every shape a Compose developer can (cut corners, percent corners, theme tokens, custom radii). The enum `ButtonTileSchema.Shape` and the DSL helpers `squareButton()` and `roundedButton()` are removed. An absent shape resolves to the Compose default of the variant (`ButtonDefaults.shape`, fully rounded), which is how a button without `shape` looked before. `shape = squareButton()` becomes `shape = themeShape(themeShapeMedium())`, and `shape = roundedButton()` is simply omitted.
- **BREAKING** — the framework version goes to `2.0.0`. A 2.0.0 client decodes only what a 2.0.0 server produces: there is no read compatibility with the old `"shape":"ROUNDED"` form, so servers and clients move together.
- Showroom pages, tile catalog, skills and the parity matrix are updated for the three tiles, and each new parameter gets a demo variation.

## Capabilities

### New Capabilities

- `button-tiles`: what the `Button`, `IconButton` and `FloatingActionButton` tiles accept to customize colors, elevation, border, content padding and shape, how absent values resolve to the Compose defaults of each variant, and which parameters apply to which variant.

### Modified Capabilities

- `component-appearance-schemas`: the requirement that component borders reuse the existing border schema, with no parallel type, is replaced: a component border is a `BorderStrokeSchema` (a stroke with a color and a thickness, whose shape is the component's), while padding keeps reusing the existing padding schema.

`shape-schema` and `color-schema` already describe the types these tiles now accept; this change only wires them in.

## Impact

- **Modules**: `mosaic-core` (the new `BorderStrokeSchema`, three tile schemas and their KDoc), `mosaic-server` (builders and DSL functions of the three tiles, a `borderStroke(...)` helper, removal of `squareButton()`/`roundedButton()`), `mosaic-client` (the three renderers and the `BorderStrokeSchema` conversion), `sample-server` (the three tile detail pages and any other screen that uses `squareButton()`/`roundedButton()`), `sample-client` (unchanged).
- **Rule 8 sync targets** (KDoc, `tiles-catalog.md`, `skill/mosaic-server`, showroom, and the parity matrix rows): all three tiles are impacted.
- **Compatibility**: breaking, by the developer's decision, only for `Button.shape` and the version number. Every other new field is nullable and omitted from the JSON until set.
- **Dependencies**: none added.

## Out of Scope

- `IconToggleButton` and the other toggle button variants, and `ExtendedFloatingActionButton`: both are components without a tile today (they take state or a different content model) and belong to front B of the roadmap.
- Material 3 Expressive overloads (`ButtonShapes` press-morphing shapes, `IconButtonShapes`, button sizes, `ButtonGroup`, `SplitButton`) and the `FloatingActionButtonMenu`.
- `interactionSource`, which is a runtime object and stays not serializable.
- Changing the `buttonType`, `size`, `loading`, `enabled` or `iconPosition` behavior, and the FAB `size` enum naming.
- Read compatibility for the pre-2.0.0 `Button.shape` JSON.
