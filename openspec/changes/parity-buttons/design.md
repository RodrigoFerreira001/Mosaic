# Design

## Context

See `proposal.md` for motivation and scope, and the archived `parity-foundations` change for the schemas and resolvers this one uses. Facts from the code and from the `material3-1.12.0-alpha03` sources that shape the approach:

- `ButtonTileSchema` has `text, icon, buttonType, shape, loading, enabled, iconPosition`; `IconButtonTileSchema` has `icon, buttonType, loading, enabled`; `FloatingActionButtonTileSchema` has `icon, size`. Only `Button` has a field named `shape`, an enum `SQUARE | ROUNDED` mapped to `MaterialTheme.shapes.medium` and `CircleShape`, with `ROUNDED` as the default.
- The Compose default shape of every button variant is `ButtonSmallTokens.ContainerShapeRound`, which is `CornerFull`, a fully rounded shape. A `Button` with no `shape` therefore already looks like `ROUNDED`.
- Each renderer picks a composable per variant with a `when` and passes only `modifier`, `onClick`, `enabled` and, for `Button`, `shape`. The parameters not passed take the composable's defaults, which differ per variant: `ButtonDefaults.buttonColors()` against `elevatedButtonColors()`, `TextButtonContentPadding` against `ContentPadding`, `elevation = null` for outlined and text buttons, and `outlinedButtonBorder(enabled)` for `OutlinedButton`.
- `IconButton` has two non-Expressive overloads; the one with `shape` places it after `interactionSource`. Only `OutlinedIconButton` takes `border`. The default shapes are `IconButtonDefaults.standardShape`, `filledShape` (also used by the tonal variant) and `outlinedShape`.
- The FAB composables take `containerColor` and `contentColor` directly. `contentColor` defaults to `contentColorFor(containerColor)`, so it depends on the container color. Default shapes are `FloatingActionButtonDefaults.smallShape`, `shape` (the medium FAB's default) and `largeShape`.
- Two different borders exist today. `style.border` (a `BorderSchema` with `color`, `thickness` and `radius?`) is applied by `styledWith` to the `modifier` the renderer hands to the button; the button gives that modifier to its `Surface`, whose own chain runs after it (shadow, the component `border`, the container color, `clip(shape)`). So `style.border` is drawn around the whole tile box with its own radius, and a pill button gets a rectangle unless a radius is set by hand, while `style.padding` shrinks the `Surface` itself. The component `border` is the `BorderStroke` parameter of the composable (a width and a color): the `Surface` draws it along the container's own shape, and `OutlinedButton` uses it for its default outline. `PaddingSchema` already converts to `PaddingValues` through `toPaddingValues()`.
- `TileRenderingScope` is a plain data class (`tileId`, `events`, `onEvent`), so a renderer can be rendered in a `runComposeUiTest` with a hand-built scope.
- `Tooltip` already exposes `shape: ShapeSchema?` as a nullable field, the precedent for the new shape fields.

## Goals / Non-Goals

**Goals:**
- Every parameter of the nine button composables that can cross the wire is reachable from the three tiles, with Compose's own defaults when absent.
- A button that sets none of the new fields looks exactly as it does today.
- Each renderer change is covered by a test that renders it.

**Non-Goals:**
- New tiles (toggle buttons, Extended FAB) and Expressive overloads; see the proposal.
- Changing how `buttonType`, `size`, `loading` or `iconPosition` pick or lay out the content.

## Decisions

### D1. Field names and types
All new fields are nullable with a `null` default, so with `explicitNulls = false` they are absent from the JSON until set.

| Tile | New fields |
|---|---|
| `Button` | `shape: ShapeSchema?` (replaces the enum), `colors: ButtonColorsSchema?`, `elevation: ButtonElevationSchema?`, `border: BorderStrokeSchema?`, `contentPadding: PaddingSchema?` |
| `IconButton` | `colors: IconButtonColorsSchema?`, `shape: ShapeSchema?`, `border: BorderStrokeSchema?` |
| `FloatingActionButton` | `shape: ShapeSchema?`, `containerColor: ColorSchema?`, `contentColor: ColorSchema?`, `elevation: FloatingActionButtonElevationSchema?` |

Names follow the Compose parameters. The one collision, `Button.shape`, was decided by the developer: the enum is removed and the name is reused for the shape schema, which makes the change breaking (D6). `border` and `contentPadding` do not collide with `StyleSchema.border` and `StyleSchema.padding`, but they overlap in spirit: the style fields apply to the tile's modifier around the whole button, while the new fields are the component's own parameters, drawn along its shape and inside its container. The KDoc of each says so.

### D2. A new `BorderStrokeSchema`, separate from `BorderSchema` (decided by the developer)
The component `border` parameter is a `BorderStroke`: a width and a color, with the shape taken from the component. It gets its own schema, `BorderStrokeSchema(color: ColorSchema, thickness: Int)` in `schemas/tile/style`, with no radius and no shape, and it is the one schema for every composable parameter typed `BorderStroke`, so the chips, cards and menus of later changes reuse it. `BorderSchema` stays as it is for `style.border`, where the shape of the border is a `radius` because the border is a modifier on the tile box and has no component to take a shape from. The two are different mechanisms, documented as such in the KDoc of both, and this replaces the earlier requirement that component borders reuse `BorderSchema`.

The schema converts to `BorderStroke(thickness.dp, color.toComposeColor())` through `BorderStrokeSchema.toBorderStroke()` in the client, with a negative thickness resolving as `0`. The server gets a `borderStroke(color, thickness)` helper. The alternatives considered were reusing `BorderSchema` and ignoring its `radius`, rejected for leaving a field that looks like it works and does nothing, and not exposing `border` at all, rejected because `style.border` cannot follow a cut or percent shape and cannot change the default outline of `OutlinedButton`.

### D3. Renderers pass the Compose default explicitly when a field is absent
Each variant branch resolves its own values, so the result for an absent field is, by construction, what Compose would use:

| Parameter | Resolution |
|---|---|
| `colors` | `schema.colors.resolve(<variant>Colors())`, with the base `buttonColors()`, `elevatedButtonColors()`, `filledTonalButtonColors()`, `outlinedButtonColors()` or `textButtonColors()`; for icon buttons `iconButtonColors()`, `filledIconButtonColors()`, `filledTonalIconButtonColors()` or `outlinedIconButtonColors()` |
| `elevation` | `schema.elevation?.resolveFilled()`, `resolveElevated()`, `resolveFilledTonal()` or, for outlined and text, `resolveFlat()`; absent means the Compose default (`buttonElevation()`, `elevatedButtonElevation()`, `filledTonalButtonElevation()`, and `null` for outlined and text) |
| `shape` | `shape?.toComposeShape()` or the variant default (`ButtonDefaults.shape`, `elevatedShape`, `filledTonalShape`, `outlinedShape`, `textShape`; `IconButtonDefaults.standardShape`, `filledShape`, `outlinedShape`; `FloatingActionButtonDefaults.smallShape`, `shape`, `largeShape`) |
| `border` | `border?.toBorderStroke()` (a `BorderStrokeSchema`), `null` for the variants whose Compose default is none, and `ButtonDefaults.outlinedButtonBorder(isEnabled)` or `IconButtonDefaults.outlinedIconButtonBorder(isEnabled)` for the outlined variants when absent |
| `contentPadding` | `contentPadding?.toPaddingValues()` or `ButtonDefaults.ContentPadding` (`TextButtonContentPadding` for the text variant) |
| FAB `containerColor` / `contentColor` | container: `containerColor?.toComposeColor() ?: FloatingActionButtonDefaults.containerColor`; content: `contentColor?.toComposeColor() ?: contentColorFor(container)` |

The icon button uses the overload with `shape`. For the outlined icon button the border is applied only when the variant is outlined; for the other three it is ignored, as the spec says.

### D4. Rendering test strategy
Resolver behavior is already covered by the `parity-foundations` tests. This change adds renderer tests in `mosaic-client/src/jvmTest` that build a `TileRenderingScope` by hand, render the tile with `runComposeUiTest`, and check the result: the container color and the corner shape by sampling pixels of `captureToImage()`, the border by sampling the edge, the content padding by comparing the node size with and without it, the click by recording the events passed to `onEvent`, and the loading and disabled states through the semantics tree. Elevation states are covered by the resolver tests; a renderer test only checks that a tile with an elevation schema renders. An old-payload test decodes JSON without the new fields and renders it.

### D5. `Button.shape` becomes a shape schema in the schema, builder and docs
`ButtonTileSchema.Shape` is deleted. In the builder the parameter becomes `shape: ShapeSchema? = null` and `squareButton()` and `roundedButton()` are deleted, so authors write `shape = themeShape(themeShapeMedium())` for the old square corners and omit `shape` for the old rounded ones (`circleShape()` is also valid). The other `Button` helpers (`filledButton()`, ...) stay.

### D6. Breaking release and version
Because `Button.shape` changes type on the wire, the release is `2.0.0` (`gradle/libs.versions.toml`). There is no read compatibility: a 2.0.0 client decodes only what a 2.0.0 server produces. The skill and the tile catalog carry a short migration note for `Button.shape`. Screens in `sample-server` that use `squareButton()` or `roundedButton()` are migrated in this change.

## Risks / Trade-offs

- **[Clients and servers must move together]** An old client fails on a new Button and a new client fails on an old Button. → Accepted by the developer; the migration note and the version number make it explicit.
- **[Pixel-sampling tests depend on rendering details]** → Sample well inside the container and at the exact corner pixel, and compare against a button rendered with the default, instead of absolute colors where the theme is involved.
- **[Border drawn along a shape the component clips differently]** A button with a cut shape and a border relies on Compose drawing the stroke along that shape. → The test renders it and checks the corner pixel.
- **[Compose default drift]** Defaults are taken from `ButtonDefaults` and its siblings at run time, not copied, except the elevation recipes already guarded by `ElevationSchemaResolversTest`.

## Migration Plan

Ship as `2.0.0`. For a backend: replace `squareButton()` with `themeShape(themeShapeMedium())`, drop `roundedButton()`, and update the server and the clients in the same release. Rollback is reverting the release.
