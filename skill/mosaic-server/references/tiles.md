# Mosaic — Tile Catalog

Complete, field-by-field reference for every `TileSchema` shipped in `mosaic-core`. Every entry below was written directly from that schema's KDoc (the primary source of truth) and cross-checked against its `mosaic-server` DSL builder — not paraphrased from any other document. If the framework's actual behavior ever needs re-verifying, re-read the schema in `mosaic-core/.../data/schemas/tile/tiles/` and the matching builder in `mosaic-server/.../builder/tile/builders/`.

Every tile shares 5 base fields, always available and not repeated per entry below:

| Field | Type | Default | What it's for |
|---|---|---|---|
| `id` | `String` | random id | Unique identifier — how events, updates and lookups address this tile. |
| `events` | `List<EventSchema>?` | `null` | The events this tile can fire, each declaring which `EventTrigger` runs it. See "Event Chaining" below for how trigger matching works. |
| `style` | `StyleSchema` | varies per tile | Size, margin, padding, background, border, clip, window insets, and the position in the parent: `align` (an alignment of the kind the direct parent takes: `alignToTopEnd()` in a `Box`, `alignHorizontallyToEnd()` in a `Column`, `alignVerticallyToBottom()` in a `Row`; a kind that does not fit the parent is ignored) and `matchParentSize` (inside a `Box` only, the tile takes the box's size without enlarging it and `size` is not applied); and the effects `alpha` (the whole tile, not to be confused with a background's `alpha`; the two multiply), `rotate` (degrees), `scale(x, y)` and `translate(x, y)` (dp; only what is drawn moves, a click lands where it is drawn), all around the tile's center and none changing the space it takes; `shadow(elevation, shape, clip, ambientColor, spotColor)` (`clip` follows Compose and cuts to the shape when the elevation is above zero, `shape` follows the style's `clip`); `blur(radius, edgeTreatment)` or `blur(8)` (the Compose `Modifier.blur`: a surface blur of the tile's own content, never of what is behind it; `radius` is `uniformBlur(radius, radiusY)` or a progressive `verticalBlurGradient`/`horizontalBlurGradient`/`linearBlurGradient`/`radialBlurGradient` of 2 to 16 `blurStop`s, and `edgeTreatment` is `rectangleBlurEdge()`, `unboundedBlurEdge()` or `shapeBlurEdge(shape)`; it sits after the graphics layer, so the shadow, clip, background, border and children are blurred, and its opacity is the style's `alpha`; a uniform blur needs Android 12 and a gradient Android 13, and below that the tile is drawn sharp; a gradient with fewer than 2 or more than 16 stops, or a radius of 0 or less, draws no blur); `aspectRatio(ratio, matchHeightConstraintsFirst)` (resolved after `size`, ignored for a ratio of zero or less, with `matchParentSize` or when both dimensions are `Fixed`) and `zIndex` (drawing order among siblings). A tile with a click event shows the hand cursor on platforms with a pointer — the fixed application order is windowInsets → margin → size → align/matchParentSize → clip → background → onClick → border → padding (see §11 Style Utilities). |
| `visibility` | `TileSchema.Visibility` | `visible()` | `visible()` shows the tile; `invisible()` hides it but keeps its layout space; `gone()` removes it from layout entirely. |
| `searchableTerms` | `List<String>?` | `null` | Terms an ancestor container's `filterChildrenByTerm` matches against (case-insensitive substring) to decide whether this tile survives a filter. |

For the underlying mechanics of trigger matching, `TileGroupEvent`, how stateful tiles combine a local `TileEvent` with a remote `EventTrigger` on the same interaction, and `Modifier.size()`/`LocalXScope` availability, see §6 "Event Chaining" in the main `SKILL.md` — this reference documents *what* each tile does and *what its triggers are*, not how the dispatch machinery works.

---

## Text

### `SimpleText`

Renders plain text. `typography` provides the base text style (falls back to the ambient default when `null`); every other styling field overrides one property on top of that base and is ignored when `null`. Not clickable and dispatches no triggers — `events` declared on it are never fired. Renders plain text only, no inline annotations/links/markdown; wrap in a `SelectionContainer` to make it selectable.

**Parameters** (beyond the 5 base fields):

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `text` | `String` | required | Text content displayed. |
| `color` | `ColorSchema?` | `null` | Text color override. |
| `typography` | `TypographySchema?` | `null` | Base text style (size/weight/line-height as a set). Falls back to the ambient default. |
| `autoSize` | `AutoSizeSchema?` | `null` | Automatic font-size scaling to fit the available space. |
| `fontSize` | `Float?` | `null` | Font size override, in sp. |
| `fontStyle` | `FontStyleSchema?` | `null` | Font style override (e.g. italic). |
| `fontWeight` | `FontWeightSchema?` | `null` | Font weight override. |
| `fontFamily` | `FontFamilySchema?` | `null` | Font family override. |
| `letterSpacing` | `Float?` | `null` | Letter spacing override, in sp. |
| `textDecoration` | `TextDecorationSchema?` | `null` | Text decoration override (e.g. underline). |
| `textAlign` | `TextAlignSchema?` | `null` | Text alignment override. |
| `lineHeight` | `Float?` | `null` | Line height override, in sp. |
| `overflow` | `TextOverflowSchema?` | `null` (clip) | How overflowing text is handled. |
| `softWrap` | `Boolean?` | `null` (true) | Whether the text wraps at soft line breaks. |
| `maxLines` | `Int?` | `null` (unbounded) | Maximum number of lines shown. |
| `minLines` | `Int?` | `null` (1) | Minimum number of lines reserved. |

**DSL example:**
```kotlin
SimpleText(
    text = "Welcome back",
    typography = headlineSmallTypography(),
    color = color(ColorSchema.Theme.Color.ON_SURFACE)
)
```

**Triggers fired:** none.

**Notes:** `style` defaults to wrap-content on both axes (not the framework-wide fill/wrap default) so a bare `SimpleText("Hello")` doesn't stretch to its parent's width. `text` is the DSL function's first parameter (ahead of `id`/`events`/`style`), so the minimal call is just `SimpleText("Hello")`.

### `RichText`

Renders a Compose `Text` of an `AnnotatedString`: `text` plus a list of `spans`, each over a range of its characters (`start` inclusive, `end` exclusive, `0 <= start < end <= text.length`). With no spans it renders like a `SimpleText` with the same text and whole-text fields. Use it for a sentence with a bold word, an exponent, a link or an inline icon; `SimpleText` stays the tile for text with one style.

**Parameters** (beyond the 5 base fields):

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `text` | `String` | required | The characters the spans refer to. |
| `spans` | `List<TextSpan>?` | `null` | Style, paragraph, link and inline icon spans over `text`, in the order they are listed (an inner span listed after an outer one wins where they overlap). |
| `color`, `typography`, `autoSize`, `fontSize`, `fontStyle`, `fontWeight`, `fontFamily`, `letterSpacing`, `textDecoration`, `textAlign`, `lineHeight`, `overflow`, `softWrap`, `maxLines`, `minLines` | as on `SimpleText` | `null` | The whole-text fields, with the same names, types and meaning as on `SimpleText`. `typography` is the base style and each other field replaces one property of it; a span overrides them over its range. |

**`TextSpan` variants** (each has `start` and `end`):

| Variant | Extra fields | What it does |
|---|---|---|
| `Style` | `style: SpanStyleSchema` | `typography` (the base of the span), `color`, `background`, `fontSize` (sp), `fontStyle`, `fontWeight`, `fontFamily`, `letterSpacing` (sp), `textDecoration` and `baselineShift` (`superscriptBaselineShift()`, `subscriptBaselineShift()`, `customBaselineShift(multiplier)`) over the range. A property left `null` keeps the whole-text value. |
| `Paragraph` | `style: ParagraphStyleSchema` | `textAlign`, `lineHeight` (sp) and `textIndent(firstLine, restLine)` over the paragraphs the range touches. A paragraph span is a paragraph of its own: it starts on a new line and ends the line where its range ends, so it needs no line break after it. |
| `Url` | `url`, `styles: TextLinkStylesSchema?` | A link that opens `url` in the platform. |
| `Clickable` | `tag`, `styles: TextLinkStylesSchema?` | A link that fires `OnTextLinkClick` with `tag`. |
| `InlineIcon` | `icon`, `verticalAlign?`, `tag?` | An icon drawn inline in place of the characters of the range, which are its alternate text (the description a screen reader reads for the icon; Compose lays the icon out as one character and the client shifts the other spans accordingly, so the alternate text can be as long as you like). It is drawn whole, at the size of its own `IconSchema` (`size = 16`, `24`, `32`...; 24 when it has none), in a square slot of that size, so nothing is cut; there is no separate width or height. `verticalAlign` defaults to above the baseline (`aboveBaselineInlineIconAlign()` and the other `…InlineIconAlign()` helpers). Two icon spans must not overlap. With a `tag` the icon is tappable: a tap fires `OnTextLinkClick(tag)` and, on a platform with a pointer, the icon shows the hand cursor (in the builder, `icon(icon, alternateText, tag = "info")`). |

`textLinkStyles(style, focusedStyle, hoveredStyle, pressedStyle)` styles a link in each state; a state left `null` keeps the normal style.

**DSL example:**
```kotlin
// builder form: the ranges are computed
RichText(
    typography = typographyBodyLarge(),
    events = { /* wire OnTextLinkClick("terms") to what should happen */ }
) {
    append("Read the ")
    clickableLink("terms of use", tag = "terms")
    append(" and the ")
    urlLink("privacy policy", url = "https://example.com/privacy")
    append(". H")
    subscript("2")
    append("O and x")
    superscript("2")
    append(" ")
    icon(icon("star", size = 18), alternateText = "star")
    newLine()
    paragraph(paragraphStyle(textAlign = centerTextAlign())) { append("Centered line") }
}

// raw form
RichText(text = "Read the terms", spans = listOf(TextSpan.Clickable(start = 9, end = 14, tag = "terms")))
```

**Builder scope** (`RichTextBuilderScope`): `append`, `newLine`, `styled` (text or block, blocks nest), the shortcuts `bold`, `italic`, `underline`, `strikethrough`, `superscript`, `subscript`, `colored`, `highlighted`, `sized` and `typographic`, `paragraph` (text or block), `urlLink` and `clickableLink` (text or block), and `icon(icon, alternateText, tag, verticalAlign)`. Helpers: `spanStyle`, `paragraphStyle`, `textIndent`, `textLinkStyles`.

**Triggers fired:** `OnClick` (tapped) and `OnLongPress` (long pressed), each only when the tile declares an event for it, and `OnTextLinkClick(tag)` when a clickable link is activated or a tagged inline icon is tapped, so an event is wired to one tag; two links with one tag run the same events. A tile with neither `OnClick` nor `OnLongPress` has no click target of its own, but its links are always active.

**Test tags:** the tile carries its `id` as `testTag`; a link or a tagged icon is a range of the text, not a node, so it has no tag and a test reaches it through its text.

**Notes:** a span that breaks `0 <= start < end <= text.length`, or a second icon that overlaps an earlier one, fails when the server DSL builds the tile and is ignored by a client. The text of an inline icon span is kept in the string (the span replaces it visually), so every other index stays where the server put it. `SpanStyle` and `ParagraphStyle` properties not listed above (`brush`, `shadow`, `fontFeatureSettings`, `fontSynthesis`, `textGeometricTransform`, `localeList`, `drawStyle`, `textDirection`, `lineBreak`, `hyphens`) and `onTextLayout` are not carried. `style` defaults to wrap-content on both axes.

## Buttons

### `Button`

Renders a Material 3 button. The concrete composable is picked by `buttonType`: `FILLED` → `Button`, `ELEVATED` → `ElevatedButton`, `FILLED_TONAL` → `FilledTonalButton`, `OUTLINED` → `OutlinedButton`, `TEXT` → `TextButton`. `shape` is any `ShapeSchema` for the container; when `null` the variant keeps its default shape (fully rounded). `colors`, `elevation`, `border` and `contentPadding` override the matching Compose parameters; each one left out keeps the default of the selected variant.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `text` | `String` | required | Label displayed on the button. |
| `icon` | `IconSchema?` | `null` | Optional icon rendered alongside the text. |
| `buttonType` | `Type` (`FILLED`/`ELEVATED`/`FILLED_TONAL`/`OUTLINED`/`TEXT`) | `FILLED` | Visual variant — DSL helpers `filledButton()`, `elevatedButton()`, `filledTonalButton()`, `outlinedButton()`, `textButton()`. |
| `shape` | `ShapeSchema?` | `null` | Shape of the container — `circleShape()`, `roundedCornerShape(...)`, `cutCornerShape(...)`, `roundedCornerPercentShape(...)`, `themeShape(themeShapeMedium())`, .... `null` keeps the variant default (fully rounded). **Breaking in 2.0.0:** replaces the `SQUARE`/`ROUNDED` enum; `squareButton()` became `themeShape(themeShapeMedium())` and `roundedButton()` is omitting `shape`. |
| `loading` | `Boolean` | `false` | Shows a 24dp spinner instead of the content, and forces the button disabled for real (see Notes). |
| `enabled` | `Boolean` | `true` | Whether the button is interactive. Ignored (treated as disabled) while `loading` is `true`. |
| `iconPosition` | `IconPosition` (`START`/`END`) | `START` | Where the icon sits relative to the text — `iconAtStart()`/`iconAtEnd()`, separated by an 8dp spacer. |
| `colors` | `ButtonColorsSchema?` | `null` | Container, content, disabled container and disabled content colors — `buttonColors(...)`. Each color set replaces the matching color of the variant's own default colors; the rest keep it. |
| `elevation` | `ButtonElevationSchema?` | `null` | Default, pressed, focused, hovered and disabled elevations — `buttonElevation(...)`. A state left out keeps the variant default; outlined and text buttons have no elevation by default, so unset states are `0`. |
| `border` | `BorderStrokeSchema?` | `null` | The button's own border — `borderStroke(color, thickness)`, drawn along `shape`. Replaces the outlined variant's default outline. It is not `style { border(...) }`, which wraps the whole tile box and has its own radius. |
| `contentPadding` | `PaddingSchema?` | `null` | Space between the container edge and the content, replacing the variant's default (`paddingValues(...)` helper). It is not `style { padding(...) }`, which sits outside the container. |

**DSL example:**
```kotlin
Button(
    id = "submit",
    text = "Sign in",
    buttonType = filledButton(),
    shape = themeShape(themeShapeMedium()),
    colors = buttonColors(containerColor = color(themeColorTertiary())),
    border = borderStroke(color(themeColorOutline()), 2),
    events = {
        SendNetworkRequest(
            trigger = EventTriggers.onClick(),
            url = "/api/login",
            method = httpPost()
        )
    }
)
```

**Triggers fired:** `OnClick` — fired when tapped while interactive.

**Notes:** the button is interactive only when `enabled` is `true` **and** `loading` is `false` — the two combine into the single `enabled` the Material composable receives, so a loading button takes Material's real disabled colors and is reported as disabled to accessibility services, not just visually different. A slow action can't be submitted twice by mashing the button.

### `FloatingActionButton`

Renders a Material 3 floating action button. `size` picks both the composable and the icon's rendered size, using the Material 3 names: `SMALL` → `SmallFloatingActionButton` (40dp, icon 24dp); `STANDARD` → `FloatingActionButton` (56dp, icon 24dp); `EXPRESSIVE_MEDIUM` → `MediumFloatingActionButton` (80dp, icon 28dp, Material 3 Expressive, experimental); `LARGE` → `LargeFloatingActionButton` (96dp, icon 36dp). `DEFAULT` and `MEDIUM` are the original names, kept so existing JSON renders the same: `DEFAULT` is `SMALL`, and `MEDIUM` is `STANDARD` with the icon at 28dp (56dp, not the 80dp Material 3 medium). `shape`, `containerColor`, `contentColor` and `elevation` override the matching Compose parameters; each left out keeps the default of the selected size.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `icon` | `IconSchema` | required | Icon rendered inside the FAB; its `size` field is overridden based on `size` (24/24/28/36dp) regardless of what's passed in. |
| `size` | `Size` (`SMALL`/`STANDARD`/`EXPRESSIVE_MEDIUM`/`LARGE`, plus the original `DEFAULT`/`MEDIUM`) | `Size.DEFAULT` (small) | FAB size — DSL helpers `smallFloatingActionButton()`, `standardFloatingActionButton()`, `expressiveMediumFloatingActionButton()`, `largeFloatingActionButton()`. The misspelled `defaultFloatingActionButon()`, `standardFloatingActionButton()` and `largeFloatingActionButon()` still work but are deprecated. |
| `shape` | `ShapeSchema?` | `null` | Shape of the container, any shape schema. `null` keeps the default of the size (`smallShape`, `shape`, `mediumShape`, `largeShape`). |
| `containerColor` | `ColorSchema?` | `null` | Container color, any `color(...)`, passed straight to the composable (Compose has no colors type for the FAB). `null` keeps the FAB default. |
| `contentColor` | `ColorSchema?` | `null` | Content color. `null` is the color Compose picks to contrast with the container color in use, so setting only `containerColor` also changes the content color to stay readable. |
| `elevation` | `FloatingActionButtonElevationSchema?` | `null` | Default, pressed, focused and hovered elevations — `floatingActionButtonElevation(...)`. A state left out keeps the default (6dp, 8dp when hovered). |

**DSL example:**
```kotlin
FloatingActionButton(
    id = "add",
    icon = icon("add"),
    size = standardFloatingActionButton(),
    shape = cutCornerShape(all = 16),
    containerColor = color(themeColorTertiaryContainer()),
    elevation = floatingActionButtonElevation(hoveredElevation = elevation(10)),
    events = { AddTiles(trigger = EventTriggers.onClick(), groupingTileId = "list", tiles = { /* ... */ }) }
)
```

**Triggers fired:** `OnClick` — fired when tapped.

**Notes:** no `enabled`/`loading` — Material 3 FAB composables intentionally have no `enabled` parameter, since a disabled-but-visible FAB fights the emphasis it's meant to carry. Hide it via the inherited `visibility` field (`"GONE"`/`"VISIBLE"` via `UpdateTiles`) when its action isn't currently available, instead of trying to gray it out. `style` defaults to wrap-content on both axes.

### `IconButton`

Renders a Material 3 icon-only button. The concrete composable is picked by `buttonType`: `DEFAULT` → `IconButton`, `FILLED` → `FilledIconButton`, `FILLED_TONAL` → `FilledTonalIconButton`, `OUTLINED` → `OutlinedIconButton`. `colors` and `shape` apply to all four variants and `border` to the outlined one; each left out keeps the default of the selected variant.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `icon` | `IconSchema` | required | Icon rendered inside the button, with its color/size/style applied as-is. |
| `buttonType` | `Type` (`DEFAULT`/`FILLED`/`FILLED_TONAL`/`OUTLINED`) | `defaultIconButton()` | Visual variant — DSL helpers `defaultIconButton()`, `filledIconButton()`, `filledTonalIconButton()`, `outlinedIconButton()`. |
| `loading` | `Boolean` | `false` | Shows a 24dp spinner instead of the icon, and forces the button disabled for real. |
| `enabled` | `Boolean` | required (no default) | Whether the button is interactive. Ignored (treated as disabled) while `loading` is `true`. |
| `colors` | `IconButtonColorsSchema?` | `null` | Container, content, disabled container and disabled content colors — `iconButtonColors(...)`. Each color set replaces the matching color of the variant's own default colors; the rest keep it. |
| `shape` | `ShapeSchema?` | `null` | Shape of the container, any shape schema, for all four variants. `null` keeps the variant default (`standardShape`, `filledShape` or `outlinedShape`). |
| `badge` | tile block? | `null` | A tile (typically a `Badge`) drawn at the top end of the button's icon, overlapping it without enlarging the button; tapping the button still fires its events. Not drawn while `loading`. A child tile: findable by id and updatable with `UpdateTiles`. Only the last tile of the block is used. |
| `border` | `BorderStrokeSchema?` | `null` | The button's own border — `borderStroke(color, thickness)`, drawn along `shape`. Only the outlined variant takes one in Compose: it replaces that variant's default outline and has no effect on the other three. Not `style { border(...) }`, which wraps the whole tile box. |

**DSL example:**
```kotlin
IconButton(
    id = "favorite",
    icon = icon("favorite"),
    buttonType = filledTonalIconButton(),
    enabled = true,
    colors = iconButtonColors(contentColor = color(themeColorError())),
    shape = cutCornerShape(all = 8),
    events = { ToggleMenu(trigger = EventTriggers.onClick(), menuId = "options") }
)
```

**Triggers fired:** `OnClick` — fired when tapped while interactive.

**Notes:** unlike the FAB, `IconButton`'s underlying Material composables do accept `enabled` natively, so it's forwarded directly rather than simulated. `style` defaults to wrap-content on both axes. `enabled` has no default — must always be passed explicitly.

### `ExtendedFloatingActionButton`

Renders a Material 3 extended floating action button: a floating action button with a text label, sized by `size`:
`Size.DEFAULT` → `ExtendedFloatingActionButton`, `Size.SMALL` → `SmallExtendedFloatingActionButton`,
`Size.MEDIUM` → `MediumExtendedFloatingActionButton`, `Size.LARGE` → `LargeExtendedFloatingActionButton`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `text` | `String` | `required` | Label of the button. |
| `icon` | `IconSchema?` | `null` | Icon drawn before the label. Defaults to none. |
| `expanded` | `Boolean?` | `null` | `false` collapses the button to its icon (needs an `icon`). Defaults to `null`, which is `true`. |
| `size` | `Size` | `Size.DEFAULT` | Size of the button; use `defaultExtendedFloatingActionButton`, `smallExtendedFloatingActionButton`, `mediumExtendedFloatingActionButton` or `largeExtendedFloatingActionButton`. Defaults to the default size. |
| `shape` | `ShapeSchema?` | `null` | Shape of the container. Defaults to the shape of the chosen size. |
| `containerColor` | `ColorSchema?` | `null` | Container color. Defaults to the Compose default. |
| `contentColor` | `ColorSchema?` | `null` | Content color. Defaults to the color that contrasts with the container. |
| `elevation` | `FloatingActionButtonElevationSchema?` | `null` | Elevation per state; each state left out keeps its default. |

**DSL example:**
```kotlin
ExtendedFloatingActionButton(text = "Compose", icon = icon("edit"))
```

**Triggers fired:** `OnClickEventTrigger` — fired when the button is tapped.

**Notes:** `text` is the label and `icon`, when set, is drawn before it. When `expanded` is `false` the button collapses to the icon only; without an `icon` there is nothing to collapse to, so the label stays. `expanded` `null` keeps the Compose default (`true`). `shape`, `containerColor`, `contentColor` and `elevation` mean what they mean on `FloatingActionButton`: each left `null` keeps the Compose default of the chosen `size`, and when only `containerColor` is set the content color becomes the one that contrasts with it. like the other floating action buttons, the composable has no `enabled` parameter; use the inherited `visibility` to hide the button when its action is not available.

### `IconToggleButton`

Renders a Material 3 icon button that keeps an on/off state, in the variant picked by `buttonType`:
`Type.DEFAULT` → `IconToggleButton`, `Type.FILLED` → `FilledIconToggleButton`, `Type.FILLED_TONAL` →
`FilledTonalIconToggleButton`, `Type.OUTLINED` → `OutlinedIconToggleButton`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `icon` | `IconSchema` | `required` | Icon drawn unchecked, and checked too when `checkedIcon` is `null`. |
| `checked` | `Boolean` | `required` | Current state; a tap flips it in the client. Fires `onCheck`/`onUncheck` and `onCheckChanged`. |
| `checkedIcon` | `IconSchema?` | `null` | Icon drawn while checked. Defaults to `null`, which draws `icon`. |
| `enabled` | `Boolean?` | `null` | `false` makes the button ignore taps. Defaults to `null`, which is `true`. |
| `buttonType` | `Type` | `Type.DEFAULT` | Variant; use `defaultIconToggleButton`, `filledIconToggleButton`, `filledTonalIconToggleButton` or `outlinedIconToggleButton`. Defaults to the default one. |
| `colors` | `IconToggleButtonColorsSchema?` | `null` | Color overrides; see `iconToggleButtonColors`. Defaults to the colors of the variant. |
| `shape` | `ShapeSchema?` | `null` | Shape of the container. Defaults to the shape of the variant. |
| `border` | `BorderStrokeSchema?` | `null` | Outline of the outlined variant. Defaults to the outline Compose draws. |

**DSL example:**
```kotlin
IconToggleButton(icon = icon("bookmark_border"), checked = false, checkedIcon = icon("bookmark"))
```

**Triggers fired:** `OnCheckEventTrigger` — when the button becomes checked. `OnUncheckEventTrigger` — when the button becomes unchecked. `OnCheckChangedEventTrigger` — always, right after one of the two above.

**Notes:** `checked` is the current state. A tap flips it in the client without waiting for the server (a local `IconToggleButtonTileEvents.OnCheckChanged` updates the holder) and fires the triggers below; a server update replaces it. The tile exposes `checked` under the key a data read asks for. `icon` is drawn unchecked and `checkedIcon` while checked; when `checkedIcon` is `null` `icon` is drawn in both states. `enabled` `false` makes the button ignore taps and fire nothing; `null` keeps the Compose default (`true`). `colors` overrides any of the container, content, disabled and checked colors of the chosen variant; `shape` is any `ShapeSchema`, defaulting to the shape of the variant; `border` only applies to `Type.OUTLINED` and replaces the outline Compose draws. Every property left `null` keeps the Compose default.

### `ToggleButton`

Renders a Material 3 (expressive, experimental) toggle button with a label, in the variant picked by
`buttonType`: `Type.DEFAULT` → `ToggleButton`, `Type.ELEVATED` → `ElevatedToggleButton`, `Type.TONAL` →
`TonalToggleButton`, `Type.OUTLINED` → `OutlinedToggleButton`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `checked` | `Boolean` | `required` | Current state; a tap flips it in the client. Fires `onCheck`/`onUncheck` and `onCheckChanged`. |
| `text` | `String?` | `null` | Label. Defaults to none. |
| `icon` | `IconSchema?` | `null` | Icon drawn before the label. Defaults to none. |
| `enabled` | `Boolean?` | `null` | `false` makes the button ignore taps. Defaults to `null`, which is `true`. |
| `buttonType` | `Type` | `Type.DEFAULT` | Variant; use `defaultToggleButton`, `elevatedToggleButton`, `tonalToggleButton` or `outlinedToggleButton`. Defaults to the default one. |
| `shapes` | `ToggleButtonShapesSchema?` | `null` | Resting, pressed and checked shapes; see `toggleButtonShapes`. Defaults to the Compose shapes. |
| `colors` | `ToggleButtonColorsSchema?` | `null` | Color overrides; see `toggleButtonColors`. Defaults to the colors of the variant. |
| `elevation` | `ButtonElevationSchema?` | `null` | Elevation per state, as on `Button`. Defaults to the elevation of the variant. |
| `border` | `BorderStrokeSchema?` | `null` | Outline. Defaults to the outline of the variant. |
| `contentPadding` | `PaddingSchema?` | `null` | Inner padding. Defaults to the Compose padding. |

**DSL example:**
```kotlin
ToggleButton(checked = false, text = "Favorite", icon = icon("favorite"))
```

**Triggers fired:** `OnCheckEventTrigger` — when the button becomes checked. `OnUncheckEventTrigger` — when the button becomes unchecked. `OnCheckChangedEventTrigger` — always, right after one of the two above.

**Notes:** `text` is the label and `icon`, when set, is drawn before it; at least one of them should be set. `checked` is the current state. A tap flips it in the client without waiting for the server (a local `ToggleButtonTileEvents.OnCheckChanged` updates the holder) and fires the triggers below; a server update replaces it. The tile exposes `checked` under the key a data read asks for. `enabled` `false` makes the button ignore taps and fire nothing; `null` keeps the Compose default (`true`). `shapes` sets the resting, pressed and checked shapes, `colors` the container and content colors normal, disabled and checked, `elevation` the elevation per state (as on `Button`), `border` the outline and `contentPadding` the inner padding. Every property left `null` keeps the Compose default of the chosen variant.

### `ButtonGroup`

Renders a Material 3 (expressive, experimental) `ButtonGroup`: a row of `items` where the pressed item grows and
its neighbours shrink. Items that do not fit move into an overflow menu opened by a "more" icon button at the end
of the row.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `items` | `List<ButtonGroupItem>` | `required` | Declares the items with `clickableItem` and `toggleableItem`; the ones that do not fit go to the overflow menu. |
| `expandedRatio` | `Float?` | `null` | How much the pressed item grows; `0f` disables the animation. Defaults to `null`, the Compose default (`0.15f`). |
| `arrangement` | `ArrangementSchema.Horizontal?` | `null` | Horizontal placement of the items. Defaults to the Compose default. |
| `verticalAlignment` | `AlignmentSchema.Vertical?` | `null` | Vertical alignment of an item shorter than the others. Defaults to the Compose default (top). With a fixed or fill height every item is stretched to it, so it has no effect. |

**Item parameters** (declared inside `items`):

| Parameter | What it's for |
|---|---|
| `id` | Identifier carried by `onButtonGroupItemClick` when this item is tapped. |
| `label` | Text of the button. |
| `icon` | Icon drawn before the label. Defaults to none. |
| `weight` | Relative width of the item. Defaults to `null`, which sizes it by its content. |
| `enabled` | `false` turns the item off: it fires nothing. Defaults to `null`, which is `true`. |
| `checked` | Current state; a tap flips it. Fires `onCheck`/`onUncheck` and `onCheckChanged` with the id as data. |

**DSL example:**
```kotlin
ButtonGroup {
    clickableItem(id = "cut", label = "Cut")
    clickableItem(id = "copy", label = "Copy", icon = icon("content_copy"))
    clickableItem(id = "paste", label = "Paste")
}
```

**Triggers fired:** `OnButtonGroupItemClickEventTrigger` — when an item is tapped, carrying that item's `ButtonGroupItem.id`; a disabled item fires nothing. `OnCheckEventTrigger` and `OnUncheckEventTrigger` — when a toggleable item becomes checked or unchecked, carrying the item id as incoming data. `OnCheckChangedEventTrigger` — right after one of the two above, carrying the item id as incoming data.

**Test tags:** the tile carries its `id` as `testTag`; its items have no tag (Compose's `clickableItem`/`toggleableItem` take no `modifier`), so a test finds an item by its label.

**Notes:** each `ButtonGroupItem` is a button with a `ButtonGroupItem.label` and an optional icon. An item with `ButtonGroupItem.checked` `null` is clickable (`clickableItem`); one with a `ButtonGroupItem.checked` value is toggleable (`toggleableItem`) and keeps that state in the client, flipping on each tap without a server round trip. `expandedRatio` is how much the pressed item grows (the Compose default `0.15f` when `null`; `0f` disables the animation), `arrangement` places the items horizontally and `verticalAlignment` aligns vertically an item shorter than the others (the Compose defaults when `null`). With a fixed or fill height every item is stretched to it, so `verticalAlignment` has no effect.

### `SingleChoiceSegmentedButtonRow`

Renders a Material 3 `SingleChoiceSegmentedButtonRow`: its `items` as joined `SegmentedButton`s, spaced by `space`, each
with the shape of its position (rounded start, square middles, rounded end).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `items` | `List<SegmentedButtonItemSchema>` | `required` | Declares the segments with `item`; each gets the shape of its position. |
| `selectedItemId` | `String?` | `null` | Id of the selected segment. Defaults to none selected. |
| `space` | `Int?` | `null` | Overlap between neighbouring borders in dp. Defaults to `null`, the Compose default. |

**Item parameters** (declared inside `items`):

| Parameter | What it's for |
|---|---|
| `id` | Identifier matched against the row's selection and carried by `onSegmentedButtonItemClick` when tapped. |
| `label` | Text of the segment. Defaults to none. |
| `icon` | Icon drawn while the segment is not selected; a check mark replaces it when selected. Defaults to the check mark alone. Its `size` falls back to the M3 18dp when `null`; the `icon()` helper sets 24, so pass `size = null` for the spec size. |
| `enabled` | `false` turns the segment off: it fires nothing. Defaults to `null`, which is `true`. |
| `colors` | Color overrides; see `segmentedButtonColors`. Defaults to the Compose colors. |
| `border` | Outline. Defaults to the Compose border. |
| `contentPadding` | Inner padding. Defaults to the Compose padding. |

**DSL example:**
```kotlin
SingleChoiceSegmentedButtonRow(selectedItemId = "week") {
    item(id = "day", label = "Day")
    item(id = "week", label = "Week")
    item(id = "month", label = "Month")
}
```

**Triggers fired:** `OnSegmentedButtonItemClickEventTrigger` — when a segment is tapped, carrying that segment's id; a disabled segment fires nothing.

**Notes:** the item whose id is `selectedItemId` is drawn selected and a tap selects the tapped one, clearing the previous. The change is kept in the client without a server round trip; a server update replaces it. `space` is the overlap between neighbouring borders in dp, the Compose default (`SegmentedButtonDefaults.BorderWidth`) when `null`.

### `MultiChoiceSegmentedButtonRow`

Renders a Material 3 `MultiChoiceSegmentedButtonRow`: its `items` as joined `SegmentedButton`s, spaced by `space`, each
with the shape of its position (rounded start, square middles, rounded end).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `items` | `List<SegmentedButtonItemSchema>` | `required` | Declares the segments with `item`; each gets the shape of its position. |
| `checkedItemIds` | `List<String>?` | `null` | Ids of the checked segments. Defaults to none checked. |
| `space` | `Int?` | `null` | Overlap between neighbouring borders in dp. Defaults to `null`, the Compose default. |

**Item parameters** (declared inside `items`):

| Parameter | What it's for |
|---|---|
| `id` | Identifier matched against the row's selection and carried by `onSegmentedButtonItemClick` when tapped. |
| `label` | Text of the segment. Defaults to none. |
| `icon` | Icon drawn while the segment is not selected; a check mark replaces it when selected. Defaults to the check mark alone. Its `size` falls back to the M3 18dp when `null`; the `icon()` helper sets 24, so pass `size = null` for the spec size. |
| `enabled` | `false` turns the segment off: it fires nothing. Defaults to `null`, which is `true`. |
| `colors` | Color overrides; see `segmentedButtonColors`. Defaults to the Compose colors. |
| `border` | Outline. Defaults to the Compose border. |
| `contentPadding` | Inner padding. Defaults to the Compose padding. |

**DSL example:**
```kotlin
MultiChoiceSegmentedButtonRow(checkedItemIds = listOf("a", "c")) {
    item(id = "a", label = "Wi-Fi")
    item(id = "b", label = "Bluetooth")
    item(id = "c", label = "GPS")
}
```

**Triggers fired:** `OnSegmentedButtonItemClickEventTrigger` — when a segment is tapped, carrying that segment's id; a disabled segment fires nothing. `OnCheckEventTrigger` and `OnUncheckEventTrigger` — right after it, when the segment becomes checked or unchecked, carrying the segment id as incoming data. `OnCheckChangedEventTrigger` — right after one of the two above, carrying the segment id as incoming data.

**Notes:** every item whose id is in `checkedItemIds` is drawn checked and a tap flips the tapped one. The change is kept in the client without a server round trip; a server update replaces it. `space` is the overlap between neighbouring borders in dp, the Compose default (`SegmentedButtonDefaults.BorderWidth`) when `null`.

### `SplitButton`

Renders a Material 3 (expressive, experimental) split button: a leading button with the primary action and a
trailing button that opens a menu of related actions, joined by `SplitButtonLayout`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `text` | `String` | `required` | Label of the leading button. Fires `onClick` when tapped. |
| `items` | `List<SplitButtonItem>` | `required` | Declares the menu entries with `item`; a tap fires `onSplitButtonItemClick` with the id. |
| `icon` | `IconSchema?` | `null` | Icon drawn before the label; it takes the room of its own `size`. Without a `size` it gets the one of the button size (the `icon()` helper sets 24). Defaults to none. |
| `buttonType` | `Type` | `Type.FILLED` | Variant; use `filledSplitButton`, `tonalSplitButton`, `elevatedSplitButton` or `outlinedSplitButton`. Defaults to filled. |
| `size` | `Size` | `Size.SMALL` | Size; use `extraSmallSplitButton`, `smallSplitButton`, `mediumSplitButton`, `largeSplitButton` or `extraLargeSplitButton`. Defaults to small. |
| `enabled` | `Boolean?` | `null` | `false` disables both buttons. Defaults to `null`, which is `true`. |

**Item parameters** (declared inside `items`):

| Parameter | What it's for |
|---|---|
| `id` | Identifier carried by `onSplitButtonItemClick` when this entry is tapped. |
| `label` | Text of the entry. |
| `icon` | Icon drawn before the label. Defaults to none. |
| `enabled` | `false` turns the entry off: it fires nothing. Defaults to `null`, which is `true`. |

**DSL example:**
```kotlin
SplitButton(text = "Save") {
    item(id = "save_as", label = "Save as")
    item(id = "export", label = "Export", icon = icon("download"))
}
```

**Triggers fired:** `OnClickEventTrigger` — when the leading button is tapped. `OnSplitButtonItemClickEventTrigger` — when a menu item is tapped, carrying that item's `SplitButtonItem.id`; the menu closes. A disabled item fires nothing.

**Notes:** `text` is the label of the leading button and `icon`, when set, is drawn before it, taking the room of its own size, or of the size Compose defines for the button when it has none. The trailing button shows an arrow that flips while the menu is open; the menu lists `items`, each with a label and an optional icon. The menu state is kept in the client. `buttonType` picks the variant — `Type.FILLED` (the default), `Type.TONAL`, `Type.ELEVATED` or `Type.OUTLINED` — and `size` the height, shapes and padding set Compose defines for each size (`Size.SMALL` by default). `enabled` `false` disables both buttons (`true` when `null`).

### `FloatingActionButtonMenu`

Renders a Material 3 (expressive, experimental) `FloatingActionButtonMenu`: a `ToggleFloatingActionButton` that
opens a column of labeled action items.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `icon` | `IconSchema` | `required` | Icon of the toggle button while the menu is closed. Its `color` defaults to the Compose one; its `size` is ignored, because the button animates it. |
| `items` | `List<FabMenuItem>` | `required` | Declares the menu entries with `item`; a tap fires `onFabMenuItemClick` with the id. |
| `checkedIcon` | `IconSchema?` | `null` | Icon of the toggle button while open. Defaults to `null`, which is the `close` icon. Its `color` and `size` work as those of `icon`. |
| `expanded` | `Boolean?` | `null` | `true` opens the menu. A tap on the toggle changes it in the client. Defaults to `null`, which is closed. |
| `itemsAlignment` | `AlignmentSchema.Horizontal?` | `null` | Horizontal alignment of the items. Defaults to `null`, which is the end. |
| `buttonContainerColor` | `ColorSchema?` | `null` | Toggle button color while closed. Defaults to the Compose color. |
| `buttonCheckedContainerColor` | `ColorSchema?` | `null` | Toggle button color while open. Defaults to the Compose color. |
| `size` | `Size?` | `null` | Toggle button size; use `defaultFabMenuSize()`, `mediumFabMenuSize()` or `largeFabMenuSize()`. Defaults to the default size. |

**Item parameters** (declared inside `items`):

| Parameter | What it's for |
|---|---|
| `id` | Identifier carried by `onFabMenuItemClick` when tapped. |
| `label` | Text of the entry. |
| `icon` | Icon of the entry. |
| `containerColor` | Color of the entry. Defaults to the Compose color. |
| `contentColor` | Color of the entry content. Defaults to the color that contrasts with the container. |

**DSL example:**
```kotlin
FloatingActionButtonMenu(
    icon = icon("add"),
    checkedIcon = icon("close"),
    style = { size(width = fillHorizontally(), height = fixedVertically(280)) }
) {
    item(id = "photo", label = "Photo", icon = icon("photo_camera"))
    item(id = "video", label = "Video", icon = icon("videocam"))
    item(id = "file", label = "File", icon = icon("attach_file"))
}
```

**Triggers fired:** `OnCheckEventTrigger` — when the menu opens. `OnUncheckEventTrigger` — when the menu closes. `OnFabMenuItemClickEventTrigger` — when an item is tapped, carrying that item's `FabMenuItem.id`.

**Notes:** `expanded` `true` opens the menu (closed when `null`). A tap on the toggle button changes it in the client without a server round trip, and a server update of `expanded` replaces it. `icon` is the toggle button icon while closed and `checkedIcon` while open (the Compose `close` icon when `null`). The color of each defaults to the Compose one; their size is ignored, because the button animates it according to `size`. each `FabMenuItem` has a `FabMenuItem.label`, an `FabMenuItem.icon` and optional container and content colors; a tap closes the menu. `itemsAlignment` aligns the items horizontally (end when `null`) and `buttonContainerColor` and `buttonCheckedContainerColor` are the toggle button colors while closed and open (the Compose colors when `null`). `size` is the toggle button size, `Size.DEFAULT` when `null`.

## Chips

### `AssistChip`

Renders a Material 3 assist chip — suggests a single contextual action. `shape`, `colors`, `elevation`, `border`, `horizontalArrangement` and `contentPadding` override the matching Compose parameters; each left out keeps the default of the selected chip and variant. `variant` picks the composable: `DEFAULT` → `AssistChip` (outlined), `ELEVATED` → `ElevatedAssistChip`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `text` | `String` | required | Label displayed on the chip. |
| `leadingIcon` | `IconSchema?` | `null` | Optional icon before the text. |
| `trailingIcon` | `IconSchema?` | `null` | Optional icon after the text. |
| `enabled` | `Boolean` | required (no default) | Forwarded directly to the underlying Material composable. |
| `variant` | `Variant` (`DEFAULT`/`ELEVATED`) | `defaultAssistChip()` | Visual variant — `defaultAssistChip()`/`elevatedAssistChip()`. |
| `shape` | `ShapeSchema?` | `null` | Shape of the container, any shape schema. `null` keeps the default shape of the chip (`AssistChipDefaults.shape`). |
| `colors` | `ChipColorsSchema?` | `null` | Chip colors — `chipColors(...)`. Each color set replaces the matching color of the selected variant's default colors; the rest keep them. |
| `elevation` | `ChipElevationSchema?` | `null` | Elevation per state — `chipElevation(...)`. A state left out keeps the default of the selected variant. On the default variant the pressed, focused, hovered and disabled states follow the resting `elevation`. `draggedElevation` has no visible effect: nothing puts a chip in the dragged state. |
| `border` | `BorderStrokeSchema?` | `null` | The chip's own border — `borderStroke(color, thickness)`, drawn along `shape`. Absent: the default variant keeps its outline, the elevated one has none. Not `style { border(...) }`, which wraps the whole tile box. |
| `horizontalArrangement` | `ArrangementSchema.Horizontal?` | `null` | How the icons and the label are laid out (`arrangeHorizontallySpacedBy(...)` and the like). `null` keeps `AssistChipDefaults.horizontalArrangement()`. |
| `contentPadding` | `PaddingSchema?` | `null` | Space between the container edge and the content — `paddingValues(...)`. Absent: `AssistChipDefaults.ContentPadding`. The label keeps 8dp of its own on each side besides it. Not `style { padding(...) }`, which sits outside the container. |

**DSL example:**
```kotlin
AssistChip(
    id = "call",
    text = "Call support",
    leadingIcon = icon("call"),
    enabled = true,
    shape = cutCornerShape(all = 10),
    colors = chipColors(labelColor = color(themeColorTertiary())),
    events = { OpenExternalLink(trigger = EventTriggers.onClick(), url = "tel:+15551234567") }
)
```

**Triggers fired:** `OnClick` — fired when tapped.

**Notes:** stateless — no selected state. Both icons are purely decorative: tapping either one fires the same chip-level click as tapping anywhere else on the chip.

### `FilterChip`

Renders a Material 3 filter chip with a toggleable `selected` state — used to filter a list or result set. `shape`, `colors`, `elevation`, `border`, `horizontalArrangement` and `contentPadding` override the matching Compose parameters; each left out keeps the default of the selected chip and variant. `variant` picks the composable: `DEFAULT` → `FilterChip` (outlined), `ELEVATED` → `ElevatedFilterChip`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `text` | `String` | required | Label displayed on the chip. |
| `selected` | `Boolean` | required (no default) | Current selection state. |
| `leadingIcon` | `IconSchema?` | `null` | Optional icon before the text. |
| `trailingIcon` | `IconSchema?` | `null` | Optional icon after the text. |
| `enabled` | `Boolean` | required (no default) | Forwarded directly to the underlying Material composable. |
| `variant` | `Variant` (`DEFAULT`/`ELEVATED`) | `defaultFilterChip()` | Visual variant — `defaultFilterChip()`/`elevatedFilterChip()`. |
| `shape` | `ShapeSchema?` | `null` | Shape of the container, any shape schema. `null` keeps the default shape of the chip (`FilterChipDefaults.shape`). |
| `colors` | `FilterChipColorsSchema?` | `null` | Chip colors — `filterChipColors(...)`. Each color set replaces the matching color of the selected variant's default colors; the rest keep them. |
| `elevation` | `SelectableChipElevationSchema?` | `null` | Elevation per state — `selectableChipElevation(...)`. A state left out keeps the default of the selected variant. On the default variant only the disabled state follows the resting `elevation`; pressed, focused and hovered keep their own defaults. `draggedElevation` has no visible effect: nothing puts a chip in the dragged state. `filterChipColors(iconColor = ...)` paints both icons; the `selected*` colors apply while selected. |
| `border` | `BorderStrokeSchema?` | `null` | The chip's own border — `borderStroke(color, thickness)`, drawn along `shape`. Absent: the default variant keeps the border for its current `enabled` and `selected` state, the elevated one has none. Not `style { border(...) }`, which wraps the whole tile box. |
| `horizontalArrangement` | `ArrangementSchema.Horizontal?` | `null` | How the icons and the label are laid out (`arrangeHorizontallySpacedBy(...)` and the like). `null` keeps `FilterChipDefaults.horizontalArrangement()`. |
| `contentPadding` | `PaddingSchema?` | `null` | Space between the container edge and the content — `paddingValues(...)`. Absent: `FilterChipDefaults.ContentPadding`. The label keeps 8dp of its own on each side besides it. Not `style { padding(...) }`, which sits outside the container. |

**DSL example:**
```kotlin
FilterChip(
    id = "filter_active",
    text = "Active",
    selected = true,
    enabled = true,
    events = { UpdateTiles(trigger = EventTriggers.onCheckChanged(), updates = { /* refresh list */ }) }
)
```

**Triggers fired (in this order, on every tap):** `OnCheck` (becomes selected) or `OnUncheck` (becomes unselected), then always `OnCheckChanged`.

**Notes:** tapping the chip flips `selected` locally first (no round trip needed for the visual state to update) — the triggers fire after that, so the events they run already read the new value. Being selected adds no check icon by itself: set `leadingIcon` for that. The holder exposes the current `selected` boolean by this tile's `id`, so `GetData`/`EvaluateData` can read it via the `Tile` data source.

### `InputChip`

Renders a Material 3 `InputChip` with a toggleable `selected` state — represents a piece of user input (e.g. a selected tag). `shape`, `colors`, `elevation`, `border`, `horizontalArrangement` and `contentPadding` override the matching Compose parameters; each left out keeps the default of the chip. `avatar` is a child tile shown at the start of the chip. Always maps to the flat `InputChip` composable; unlike the other three chips, it has no `variant`/elevated option.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `text` | `String` | required | Label displayed on the chip. |
| `selected` | `Boolean` | required (no default) | Current selection state. |
| `leadingIcon` | `IconSchema?` | `null` | Optional icon before the text. |
| `trailingIcon` | `IconSchema?` | `null` | Optional icon after the text — decorative, see Notes. |
| `enabled` | `Boolean` | required (no default) | Forwarded directly to the underlying Material composable. |
| `shape` | `ShapeSchema?` | `null` | Shape of the container, any shape schema. `null` keeps the default shape of the chip (`InputChipDefaults.shape`). |
| `colors` | `InputChipColorsSchema?` | `null` | Chip colors — `inputChipColors(...)`. Each color set replaces the matching default color; the rest keep theirs. |
| `elevation` | `SelectableChipElevationSchema?` | `null` | Elevation per state — `selectableChipElevation(...)`. A state left out keeps its default. The pressed, focused, hovered and disabled states follow the resting `elevation`. `draggedElevation` has no visible effect: nothing puts a chip in the dragged state. `inputChipColors` has separate leading and trailing icon colors and `selected*` colors. |
| `border` | `BorderStrokeSchema?` | `null` | The chip's own border — `borderStroke(color, thickness)`, drawn along `shape`. Absent: the border for the current `enabled` and `selected` state. Not `style { border(...) }`, which wraps the whole tile box. |
| `horizontalArrangement` | `ArrangementSchema.Horizontal?` | `null` | How the icons and the label are laid out (`arrangeHorizontallySpacedBy(...)` and the like). `null` keeps `InputChipDefaults.horizontalArrangement()`. |
| `contentPadding` | `PaddingSchema?` | `null` | Space between the container edge and the content — `paddingValues(...)`. Absent: the Compose padding for whether the chip has an avatar and icons. The label keeps 8dp of its own on each side besides it. Not `style { padding(...) }`, which sits outside the container. |
| `avatar` | `TileSchema?` | `null` | A child tile rendered at the start of the chip in the position of the leading icon, typically a round image. A full tile with its own events and style; it can be updated by its id. Built in the DSL with a block: `avatar = { AsyncImage(...) }`; only the last tile of the block is used. The chip cuts it into a circle, and draws it instead of `leadingIcon` when both are set. A tap on an avatar with `OnClick` events of its own runs them instead of toggling the chip. |

**DSL example:**
```kotlin
InputChip(
    id = "tag_kotlin",
    text = "Kotlin",
    selected = true,
    enabled = true,
    colors = inputChipColors(selectedContainerColor = color(themeColorTertiary())),
    avatar = { AsyncImage(model = "https://example.com/kotlin.png", style = { size(width = fixedHorizontally(24), height = fixedVertically(24)); clip(circleShape()) }) }
)
```

**Triggers fired (in this order, on every tap):** `OnCheck`/`OnUncheck`, then always `OnCheckChanged` — identical sequence to `FilterChip`.

**Notes:** same local-selection-first mechanism as `FilterChip`; the holder exposes `selected` by `id` for `GetData`/`EvaluateData`. `trailingIcon` does **not** fire a separate dismiss trigger despite what its position suggests — tapping anywhere on the chip toggles it the same way.

### `SuggestionChip`

Renders a Material 3 suggestion chip — surfaces a dynamically generated suggestion. `shape`, `colors`, `elevation`, `border`, `horizontalArrangement` and `contentPadding` override the matching Compose parameters; each left out keeps the default of the selected chip and variant. `variant` picks the composable: `DEFAULT` → `SuggestionChip` (outlined), `ELEVATED` → `ElevatedSuggestionChip`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `text` | `String` | required | Label displayed on the chip. |
| `icon` | `IconSchema?` | `null` | Optional leading icon. |
| `enabled` | `Boolean` | required (no default) | Forwarded directly to the underlying Material composable. |
| `variant` | `Variant` (`DEFAULT`/`ELEVATED`) | `defaultSuggestionChip()` | Visual variant — `defaultSuggestionChip()`/`elevatedSuggestionChip()`. |
| `shape` | `ShapeSchema?` | `null` | Shape of the container, any shape schema. `null` keeps the default shape of the chip (`SuggestionChipDefaults.shape`). |
| `colors` | `ChipColorsSchema?` | `null` | Chip colors — `chipColors(...)`. Each color set replaces the matching color of the selected variant's default colors; the rest keep them. |
| `elevation` | `ChipElevationSchema?` | `null` | Elevation per state — `chipElevation(...)`. A state left out keeps the default of the selected variant. On the default variant the pressed, focused, hovered and disabled states follow the resting `elevation`. `draggedElevation` has no visible effect: nothing puts a chip in the dragged state. |
| `border` | `BorderStrokeSchema?` | `null` | The chip's own border — `borderStroke(color, thickness)`, drawn along `shape`. Absent: the default variant keeps its outline, the elevated one has none. Not `style { border(...) }`, which wraps the whole tile box. |
| `horizontalArrangement` | `ArrangementSchema.Horizontal?` | `null` | How the icons and the label are laid out (`arrangeHorizontallySpacedBy(...)` and the like). `null` keeps `SuggestionChipDefaults.horizontalArrangement()`. |
| `contentPadding` | `PaddingSchema?` | `null` | Space between the container edge and the content — `paddingValues(...)`. Absent: `SuggestionChipDefaults.ContentPadding`. The label keeps 8dp of its own on each side besides it. Not `style { padding(...) }`, which sits outside the container. |

**DSL example:**
```kotlin
SuggestionChip(
    id = "suggest_1",
    text = "Try dark mode",
    enabled = true,
    events = { /* ... */ }
)
```

**Triggers fired:** `OnClick` — fired when tapped.

**Notes:** stateless — no selected state. `icon` is decorative only.

## Inputs

### `Checkbox`

Renders a bare Material 3 `Checkbox` reflecting `checked` — no label is drawn, pair with a `SimpleText` inside a `Row` for a caption. `colors` overrides the component colors; each color left out keeps the default of `CheckboxDefaults.colors()`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `checked` | `Boolean` | `false` | Current checked state. |
| `enabled` | `Boolean` | `true` | Forwarded directly to the underlying composable. |
| `colors` | `CheckboxColorsSchema?` | `null` | Checkmark, box, border and disabled colors per state — `checkboxColors(...)`. Each color set replaces the matching color of the default colors; the rest keep the default. Material draws the mark in `checkedCheckmarkColor` even while disabled: `uncheckedCheckmarkColor` and `disabledCheckmarkColor` paint nothing. |

**DSL example:**
```kotlin
Row {
    Checkbox(
        id = "accept_terms",
        checked = false,
        colors = checkboxColors(checkedBoxColor = color(themeColorTertiary()))
    )
    SimpleText(text = "I agree to the terms")
}
```

**Triggers fired (in this order, on every toggle):** `OnCheck` (becomes checked) or `OnUncheck` (becomes unchecked), then always `OnCheckChanged`.

**Notes:** toggling flips the state locally first (no round trip needed for the checkbox to visually update); the holder exposes `checked` by `id` for `GetData`/`EvaluateData`. `style` defaults to wrap-content on both axes.

### `Switch`

Renders a bare Material 3 `Switch` reflecting `checked` — no label is drawn, pair with a `SimpleText` inside a `Row` for a caption. `colors` overrides the component colors and `thumbIcon` draws an icon inside the thumb.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `checked` | `Boolean` | `false` | Current on/off state. |
| `enabled` | `Boolean` | `true` | Forwarded directly to the underlying composable. |
| `colors` | `SwitchColorsSchema?` | `null` | Thumb, track, border and icon colors per state — `switchColors(...)`. Each color set replaces the matching color of `SwitchDefaults.colors()`; the rest keep the default. |
| `thumbIcon` | `IconSchema?` | `null` | Icon drawn inside the thumb in both the checked and the unchecked state (Compose's `thumbContent`). `null` keeps a plain thumb. The thumb is sized for a 16dp icon (`SwitchDefaults.IconSize`), so give the icon `size = 16`. Its color comes from `colors` (`checkedIconColor`, `uncheckedIconColor`). |

**DSL example:**
```kotlin
Switch(
    id = "notifications",
    checked = true,
    colors = switchColors(checkedTrackColor = color(themeColorTertiary())),
    thumbIcon = icon("check", size = 16),
    events = {
        UpdateData(trigger = EventTriggers.onCheckChanged(), updates = { /* ... */ })
    }
)
```

**Triggers fired (in this order, on every toggle):** `OnCheck` (turns on) or `OnUncheck` (turns off), then always `OnCheckChanged`.

**Notes:** same local-first toggle mechanism as `Checkbox`; the holder exposes `checked` by `id` for `GetData`/`EvaluateData`.

### `Slider`

Renders a Material 3 `Slider` that lets the user pick a single number: the thumb sits at `value`. Dragging updates the value locally and fires the two value triggers.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `value` | `Float` | `0` | The number the thumb sits at; coerced into `valueRange`. |
| `valueRange` | `FloatRangeSchema?` | `null` | The interval the slider covers — `floatRange(start, end)`. `null` keeps `0` to `1`; a range whose start is not below its end also falls back to `0` to `1`. |
| `steps` | `Int?` | `null` | Number of discrete stops between the two ends (`4` gives five positions, ends included); `null` or `0` is continuous. A negative number counts as `0`. |
| `enabled` | `Boolean?` | `null` | `null` keeps the Compose default (enabled); `false` makes the slider ignore touch and fire nothing. |
| `colors` | `SliderColorsSchema?` | `null` | Thumb, track and tick colors, normal and disabled — `sliderColors(...)`. Each color set replaces the matching color of `SliderDefaults.colors()`; the rest keep the default. |

**DSL example:**
```kotlin
Slider(
    id = "volume",
    value = 0.4f,
    valueRange = floatRange(0f, 1f),
    steps = 9,
    colors = sliderColors(activeTrackColor = color(themeColorTertiary())),
    events = {
        UpdateData(trigger = EventTriggers.onValueChangeFinished(), updates = { /* ... */ })
    }
)
```

**Triggers fired:** `OnValueChanged` on every change of the value while the user drags, with the new value (a number) as incoming data; `OnValueChangeFinished` once when the user lets go, with the final value. Neither fires while `enabled` is `false`.

**Notes:** the value is kept in the holder, so the thumb follows the finger with no round trip, and a server update of the tile replaces it. `OnValueChanged` fires on every drag step, so use `OnValueChangeFinished` for anything costly. The holder exposes the value (a number) by `id` for `GetData`/`EvaluateData`. The `thumb` and `track` slots, the `SliderState` overload and `interactionSource` are not serializable (see the parity matrix).

### `RangeSlider`

Renders a Material 3 `RangeSlider` that lets the user pick a start and an end: two thumbs sit at `value`'s `start` and `end`, with the active track between them.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `value` | `FloatRangeSchema` | — | The start and end the two thumbs sit at — `floatRange(start, end)`; both coerced into `valueRange`, and a start above the end is swapped. |
| `valueRange` | `FloatRangeSchema?` | `null` | As on `Slider`. |
| `steps` | `Int?` | `null` | As on `Slider`. |
| `enabled` | `Boolean?` | `null` | As on `Slider`. |
| `colors` | `SliderColorsSchema?` | `null` | As on `Slider`. |

**DSL example:**
```kotlin
RangeSlider(
    id = "price",
    value = floatRange(20f, 80f),
    valueRange = floatRange(0f, 100f),
    events = {
        UpdateData(trigger = EventTriggers.onValueChangeFinished(), updates = { /* ... */ })
    }
)
```

**Triggers fired:** `OnValueChanged` and `OnValueChangeFinished` as on `Slider`, with the range as a list of two numbers, start first, as incoming data.

**Notes:** same local-first mechanism as `Slider`; the holder exposes the range as a list of two numbers `[start, end]` by `id`. The `startThumb`, `endThumb` and `track` slots, the `RangeSliderState` overload and `interactionSource` are not serializable.

### `TriStateCheckbox`

Renders a Material 3 `TriStateCheckbox` in the `state` it names: on (a check mark), off (an empty box) or indeterminate (a dash), the state of a parent checkbox whose children are partly checked. No label is drawn, pair with a `SimpleText` inside a `Row` for a caption.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `state` | `ToggleableStateSchema` | `off` | The state drawn — `toggleableOn()`, `toggleableOff()` or `toggleableIndeterminate()`. |
| `enabled` | `Boolean?` | `null` | `null` keeps the Compose default (enabled); `false` makes it ignore taps and fire nothing. |
| `colors` | `CheckboxColorsSchema?` | `null` | The same schema `Checkbox` uses — `checkboxColors(...)`, where `uncheckedCheckmarkColor` and `disabledCheckmarkColor` paint nothing. Each color set replaces the matching color of `CheckboxDefaults.colors()`; the rest keep the default. |

**DSL example:**
```kotlin
Row {
    TriStateCheckbox(
        id = "select_all",
        state = toggleableIndeterminate(),
        events = {
            UpdateTiles(trigger = EventTriggers.onCheckChanged(), updates = { /* check or uncheck the children */ })
        }
    )
    SimpleText(text = "Select all")
}
```

**Triggers fired (in this order, on every tap):** `OnCheck` (the new state is on) or `OnUncheck` (the new state is off), then always `OnCheckChanged` with the new state (`"on"` or `"off"`) as incoming data.

**Notes:** a tap advances the state locally, with no round trip: off or indeterminate becomes on, and on becomes off. A backend that wants another rule sets the state itself with `UpdateTiles` from `OnCheckChanged`. The holder exposes the state (`"on"`, `"off"` or `"indeterminate"`) by `id` for `GetData`/`EvaluateData`. `interactionSource` is not serializable.

### `RadioButton`

Renders a bare Material 3 `RadioButton` reflecting `selected` — no label is drawn, pair with a `SimpleText` inside a `Row` for a caption. `colors` overrides the component colors; each color left out keeps the default of `RadioButtonDefaults.colors()`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `selected` | `Boolean` | `false` | Current selection state. |
| `enabled` | `Boolean` | `true` | Forwarded directly to the underlying composable. |
| `groupId` | `String` | required | Groups radio buttons together for mutual exclusion — see Notes. |
| `colors` | `RadioButtonColorsSchema?` | `null` | Selected, unselected and disabled colors — `radioButtonColors(...)`. Each color set replaces the matching color of the default colors; the rest keep the default. |

**DSL example:**
```kotlin
Column {
    RadioButton(
        id = "plan_free",
        selected = true,
        groupId = "plan",
        colors = radioButtonColors(selectedColor = color(themeColorTertiary()))
    )
    RadioButton(
        id = "plan_pro",
        selected = false,
        groupId = "plan"
    )
}
```

**Triggers fired:** `OnSelect` — fired only on the radio button that becomes selected. Tapping an already-selected radio fires nothing; radio buttons that lose selection fire nothing either.

**Notes:** mutual exclusion is handled entirely client-side — tapping a radio button broadcasts a group event that every `RadioButton` holder with the same `groupId` reacts to, flipping its own `selected` without any server round trip or `UpdateTiles` needed to clear the others. Radio buttons don't need to be siblings for this to work; only `groupId` matters. The holder exposes `selected` by `id` for `GetData`/`EvaluateData`. `style` defaults to wrap-content on both axes.

### `DropdownList`

Renders a Material 3 `ExposedDropdownMenuBox` — a read-only anchor field showing the selected option's label plus a dropdown listing every entry in `options`. `kind` picks the anchor composable: `FILLED` → `TextField`, `OUTLINED` → `OutlinedTextField`. The fields group by the part of the component they feed: the anchor field keeps the `TextField` names (`label`, `placeholder`, `shape`, `colors`), the menu takes the `menu…` fields and the items the `item…` fields. Each one left out keeps the Compose default of its part.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `options` | `List<SelectOption>` (`id`, `label`, `leadingIcon`, `trailingIcon`) | required | The entries listed in the dropdown menu — `selectOption(id, label, leadingIcon, trailingIcon)`. An option's optional `leadingIcon`/`trailingIcon` (`IconSchema?`) are drawn before and after its label. |
| `selectedOptionId` | `String` | required | Id of the option whose label is shown on the anchor. |
| `enabled` | `Boolean` | `true` | Forwarded to the underlying composable. |
| `kind` | `Kind` (`FILLED`/`OUTLINED`) | `outlinedDropdownList()` | Anchor field variant. |
| `supportingText` | `String?` | `null` | Helper text shown below the field. |
| `state` | `State` (`NORMAL`/`ERROR`) | `normalDropdownList()` | `ERROR` switches the field into Material's error styling. |
| `label` | `String?` | `null` | Floating label of the anchor field. |
| `placeholder` | `String?` | `null` | Placeholder of the anchor field. |
| `shape` | `ShapeSchema?` | `null` | Shape of the anchor field. `null` keeps the default shape of the `kind`. |
| `colors` | `TextFieldColorsSchema?` | `null` | Colors of the anchor field — `textFieldColors(...)`. Each color set replaces the matching color of `ExposedDropdownMenuDefaults.textFieldColors()` / `outlinedTextFieldColors()`; the rest keep the default. |
| `menuShape` | `ShapeSchema?` | `null` | Shape of the dropdown menu. `null` keeps `MenuDefaults.shape`. |
| `menuContainerColor` | `ColorSchema?` | `null` | Container color of the menu. `null` keeps `MenuDefaults.containerColor`. |
| `menuTonalElevation` | `ElevationSchema?` | `null` | Tonal elevation of the menu — `elevation(...)`. `null` keeps `MenuDefaults.TonalElevation`. It only tints a menu whose container color is the theme `surface`. |
| `menuShadowElevation` | `ElevationSchema?` | `null` | Shadow elevation of the menu — `elevation(...)`. `null` keeps `MenuDefaults.ShadowElevation`. |
| `menuBorder` | `BorderStrokeSchema?` | `null` | Border drawn around the menu — `borderStroke(color, thickness)`. `null` draws none. |
| `menuMatchAnchorWidth` | `Boolean?` | `null` | `false` sizes the menu by its content instead of the anchor's width. `null` is `true`. |
| `itemColors` | `MenuItemColorsSchema?` | `null` | Colors of every item — `menuItemColors(...)`. Each color set replaces the matching color of `MenuDefaults.itemColors()`; the rest keep the default. |
| `itemContentPadding` | `PaddingSchema?` | `null` | Content padding of every item, replacing `MenuDefaults.DropdownMenuItemContentPadding` (`paddingValues(...)` helper). |

**DSL example:**
```kotlin
DropdownList(
    id = "country",
    options = listOf(
        selectOption("br", "Brazil", leadingIcon = icon(name = "flag")),
        selectOption("us", "United States")
    ),
    selectedOptionId = "br",
    kind = outlinedDropdownList(),
    label = "Country",
    menuShape = themeShape(themeShapeLarge()),
    menuContainerColor = color(themeColorSurfaceVariant()),
    itemColors = menuItemColors(textColor = color(themeColorPrimary()))
)
```

**Triggers fired:** `OnDropdownListOpen` (anchor tapped while closed) → `OnDropdownListItemSelected` (item picked; the picked id is part of the trigger, `onDropdownListItemSelected(id)`, and there is no incoming data) → `OnDropdownListClose` (always fires whenever the menu closes: after picking an item, tapping the anchor while open, or dismissing by tapping outside).

**Notes:** selecting an item and closing the menu are both handled client-side, with no round trip needed. When `selectedOptionId` matches none of `options`, the anchor renders empty but the menu still lists every option, so the user can recover by picking one.

### `DatePicker`

Renders a read-only text field that opens a Material 3 `DatePickerDialog` when tapped. `kind` picks the field composable: `FILLED` → `TextField`, `OUTLINED` → `OutlinedTextField`. Always shows a `calendar_month` leading icon. Typing is impossible — the field is `readOnly`. The fields group by the part of the component they feed: the anchor field keeps the `TextField` names (`label`, `placeholder`, `shape`, `colors`), the dialog takes the `dialog…` fields, the picker the `picker…` fields and the picker's state `yearRange` and `displayMode`. Each one left out keeps the Compose default of its part.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `selectedDate` | `String?` | `null` | Selected date as an ISO string (`yyyy-MM-dd`); shown empty when `null`. |
| `enabled` | `Boolean` | `true` | Forwarded to the underlying composable. |
| `kind` | `Kind` (`FILLED`/`OUTLINED`) | `outlinedDatePicker()` | Field variant. |
| `confirmLabel` | `String` | required | Label of the dialog's confirm button. |
| `cancelLabel` | `String` | required | Label of the dialog's cancel button. |
| `supportingText` | `String?` | `null` | Helper text shown below the field. |
| `state` | `State` (`NORMAL`/`ERROR`) | `normalDatePicker()` | `ERROR` switches the field into Material's error styling. |
| `iconStyle` | `Style` (`OUTLINED`/`ROUNDED`/`SHARP`) | `outlinedDatePickerIcon()` | Glyph style variant of the leading `calendar_month` icon. |
| `label` | `String?` | `null` | Floating label of the anchor field. |
| `placeholder` | `String?` | `null` | Placeholder of the anchor field. |
| `shape` | `ShapeSchema?` | `null` | Shape of the anchor field. `null` keeps the default shape of the `kind`. |
| `colors` | `TextFieldColorsSchema?` | `null` | Colors of the anchor field — `textFieldColors(...)`. Each color set replaces the matching color of the default colors; the rest keep the default. |
| `dialogShape` | `ShapeSchema?` | `null` | Shape of the dialog. `null` keeps `DatePickerDefaults.shape`. |
| `dialogTonalElevation` | `ElevationSchema?` | `null` | Tonal elevation of the dialog — `elevation(...)`. `null` keeps `DatePickerDefaults.TonalElevation`. |
| `dialogDismissOnBackPress` | `Boolean?` | `null` | Whether the back press closes the dialog. `null` is `true`. |
| `dialogDismissOnClickOutside` | `Boolean?` | `null` | Whether a click outside closes the dialog. `null` is `true`. |
| `pickerColors` | `DatePickerColorsSchema?` | `null` | Colors of the picker and of its dialog (both take the same Compose type) — `datePickerColors(...)`. Each color set replaces the matching color of `DatePickerDefaults.colors()`; the rest keep the default. |
| `pickerTitle` | `String?` | `null` | Replaces the default title of the picker. `null` keeps the default of the current display mode. |
| `pickerHeadline` | `String?` | `null` | Replaces the default headline (the selected date). `null` keeps the default. |
| `pickerShowModeToggle` | `Boolean?` | `null` | `false` hides the button that switches between the calendar and the text input. `null` is `true`. |
| `yearRange` | `YearRange?` (`start`, `end`) | `null` | Years that can be chosen — `datePickerYearRange(start, end)`. `null`, or a range whose end is before its start, keeps `DatePickerDefaults.YearRange` (1900 to 2100). |
| `displayMode` | `DisplayMode?` (`PICKER`/`INPUT`) | `null` | Mode the opened picker starts in — `pickerDatePickerMode()`/`inputDatePickerMode()`. `null` is the calendar. |

**DSL example:**
```kotlin
DatePicker(
    id = "birth_date",
    confirmLabel = "OK",
    cancelLabel = "Cancel",
    kind = outlinedDatePicker(),
    iconStyle = roundedDatePickerIcon(),
    label = "Birthday",
    yearRange = datePickerYearRange(1950, 2010),
    pickerColors = datePickerColors(selectedDayContainerColor = color(themeColorTertiary())),
    dialogShape = themeShape(themeShapeLarge())
)
```

**Triggers fired:** `OnDatePickerOpen` (field pressed while closed) → `OnDateSelected` (confirm pressed, the ISO date string is the event's incoming data) → `OnDatePickerClose` (always fires whenever the dialog closes: after confirming, on cancel, or on dismiss).

**Notes:** the Compose `selectableDates` predicate is not carried: it is a function and cannot be serialized, so every date in `yearRange` can be picked. The dialog keeps its platform-independent default width; only the two dismiss flags of `DialogProperties` are exposed. The confirm button stays disabled until a date is picked, so a confirm always yields a date. The renderer converts the ISO string to/from epoch millis only to drive Compose's `DatePickerState` — the schema always stores/produces the ISO string. All of open/confirm/cancel is handled client-side, no round trip needed. `selectedDate` produces no entry at all for `GetData`/`EvaluateData` when `null`, rather than an empty string.

### `TimePicker`

Renders a read-only text field that opens a Material 3 `TimePickerDialog` when tapped. `kind` picks the field composable the same way as `DatePicker`. Always shows an `alarm` leading icon; typing is impossible. The dialog is 24-hour and vertical unless `is24Hour` and `pickerLayoutType` say otherwise. The fields group by the part of the component they feed: the anchor field keeps the `TextField` names (`label`, `placeholder`, `shape`, `colors`), the dialog takes the `dialog…` fields, the picker the `picker…` fields and the state `is24Hour`. Each one left out keeps its default; `is24Hour` and `pickerLayoutType` keep what the tile always did (24-hour, vertical), not Compose's locale-based and adaptive defaults.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `selectedTime` | `String?` | `null` | Selected time as an ISO string (`HH:mm`); shown empty when `null`. Dialog opens at `00:00` when `null` or not a time of the day. |
| `enabled` | `Boolean` | `true` | Forwarded to the underlying composable. |
| `kind` | `Kind` (`FILLED`/`OUTLINED`) | `outlinedTimePicker()` | Field variant. |
| `confirmLabel` | `String` | required | Label of the dialog's confirm button. |
| `cancelLabel` | `String` | required | Label of the dialog's cancel button. |
| `supportingText` | `String?` | `null` | Helper text shown below the field. |
| `state` | `State` (`NORMAL`/`ERROR`) | `normalTimePicker()` | `ERROR` switches the field into Material's error styling. |
| `iconStyle` | `Style` (`OUTLINED`/`ROUNDED`/`SHARP`) | `outlinedTimePickerIcon()` | Glyph style variant of the leading `alarm` icon. |
| `label` | `String?` | `null` | Floating label of the anchor field. |
| `placeholder` | `String?` | `null` | Placeholder of the anchor field. |
| `shape` | `ShapeSchema?` | `null` | Shape of the anchor field. `null` keeps the default shape of the `kind`. |
| `colors` | `TextFieldColorsSchema?` | `null` | Colors of the anchor field — `textFieldColors(...)`. Each color set replaces the matching color of the default colors; the rest keep the default. |
| `dialogShape` | `ShapeSchema?` | `null` | Shape of the dialog. `null` keeps `TimePickerDialogDefaults.shape`. |
| `dialogContainerColor` | `ColorSchema?` | `null` | Container color of the dialog. `null` keeps `TimePickerDialogDefaults.containerColor`. |
| `dialogTitle` | `String?` | `null` | Title of the dialog. `null` keeps the empty title the tile always had. |
| `dialogDismissOnBackPress` | `Boolean?` | `null` | Whether the back press closes the dialog. `null` is `true`. |
| `dialogDismissOnClickOutside` | `Boolean?` | `null` | Whether a click outside closes the dialog. `null` is `true`. |
| `pickerColors` | `TimePickerColorsSchema?` | `null` | Colors of the picker — `timePickerColors(...)`. Each color set replaces the matching color of `TimePickerDefaults.colors()`; the rest keep the default. |
| `pickerLayoutType` | `LayoutType?` (`VERTICAL`/`HORIZONTAL`) | `null` | Layout of the picker — `verticalTimePickerLayout()`/`horizontalTimePickerLayout()`. `null` keeps vertical. |
| `is24Hour` | `Boolean?` | `null` | `false` shows a 12-hour clock with an AM and PM choice. `null` keeps 24-hour. |

**DSL example:**
```kotlin
TimePicker(
    id = "reminder_time",
    confirmLabel = "OK",
    cancelLabel = "Cancel",
    iconStyle = roundedTimePickerIcon(),
    label = "Reminder",
    is24Hour = false,
    pickerLayoutType = horizontalTimePickerLayout(),
    dialogContainerColor = color(themeColorSurfaceVariant())
)
```

**Triggers fired:** `OnTimePickerOpen` → `OnTimeSelected` (confirm pressed, ISO time string as incoming data) → `OnTimePickerClose` (always fires on any close path).

**Notes:** the confirmed time is always the ISO `HH:mm` string, whatever the format shown. The dialog's mode toggle button (clock to text input) is not carried. Only the two dismiss flags of `DialogProperties` are exposed, and the dialog keeps its platform-independent default width. Same client-side open/confirm/cancel handling as `DatePicker`; `selectedTime` produces no `GetData`/`EvaluateData` entry when `null`.

### `TextField`

Renders a Material 3 text input field. `kind` picks the composable: `FILLED` → `TextField`, `OUTLINED` → `OutlinedTextField`. `label`, `prefixText`, `suffixText`, `supportingText` and `placeholder` render only when non-null. `shape`, `colors`, `readOnly` and the text style fields override the matching Compose parameters; each one left out keeps the default of the selected `kind`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `value` | `String` | `""` | Current text content. |
| `enabled` | `Boolean` | `true` | Forwarded to the underlying composable. |
| `leadingIcon` | `IconSchema?` | `null` | Icon before the text — plain by default (see `clickableLeadingIcon`). |
| `clickableLeadingIcon` | `Boolean` | `false` | When `true`, wraps `leadingIcon` in an `IconButton` that fires `OnLeadingIconClick`. |
| `trailingIcon` | `IconSchema?` | `null` | Icon after the text — plain by default (see `clickableTrailingIcon`). |
| `clickableTrailingIcon` | `Boolean` | `true` | When `true`, wraps `trailingIcon` in an `IconButton` that fires `OnTrailingIconClick`. |
| `prefixText` | `String?` | `null` | Fixed text rendered inside the field, before the value. |
| `suffixText` | `String?` | `null` | Fixed text rendered inside the field, after the value. |
| `placeholder` | `String?` | `null` | Text shown when `value` is empty. |
| `label` | `String?` | `null` | Floating label. |
| `supportingText` | `String?` | `null` | Helper text shown below the field. |
| `minLines` | `Int` | `1` | Minimum number of lines reserved. |
| `maxLines` | `Int` | `Int.MAX_VALUE` | Maximum number of lines shown. |
| `kind` | `Kind` (`FILLED`/`OUTLINED`) | `outlinedTextField()` | Field variant. |
| `state` | `State` (`NORMAL`/`ERROR`) | `normalTextField()` | `ERROR` switches the field into Material's error styling. |
| `keyboardOptions` | `KeyboardOptions?` | `null` | Capitalization, keyboard type, IME action, autocorrect, show-on-focus — see helpers below. |
| `visualTransformation` | `VisualTransformation?` | `null` | `None`, `Password` (dots) via `keyboardVisualTransformationPassword()`, or `Custom(mask)` via `keyboardVisualTransformationCustom(mask)`. |
| `shape` | `ShapeSchema?` | `null` | Shape of the field container (and of the outline of an outlined field) — `roundedCornerShape(...)`, `cutCornerShape(...)`, `themeShape(themeShapeMedium())`, .... `null` keeps the default shape of the `kind`. |
| `colors` | `TextFieldColorsSchema?` | `null` | Text, container, cursor, indicator, icon, label, placeholder, prefix, suffix and supporting text colors per state — `textFieldColors(...)`. Each color set replaces the matching color of the default colors; the rest keep the default. |
| `readOnly` | `Boolean?` | `null` | `true` stops the text from being edited while the field can still be focused and selected. `null` is `false`. |
| `color` | `ColorSchema?` | `null` | Color of the typed text, over the text color of `colors`. |
| `typography` | `TypographySchema?` | `null` | Base text style of the typed text. `null` keeps the ambient `LocalTextStyle`. |
| `fontSize` | `Float?` | `null` | Font size of the typed text, in sp, over the base style. |
| `fontStyle` | `FontStyleSchema?` | `null` | Font style (`NORMAL`/`ITALIC`) of the typed text, over the base style. |
| `fontWeight` | `FontWeightSchema?` | `null` | Font weight of the typed text, over the base style. |
| `fontFamily` | `FontFamilySchema?` | `null` | Font family of the typed text, over the base style. |
| `letterSpacing` | `Float?` | `null` | Letter spacing of the typed text, in sp, over the base style. |
| `textDecoration` | `TextDecorationSchema?` | `null` | Text decoration of the typed text, over the base style. |
| `textAlign` | `TextAlignSchema?` | `null` | Text alignment of the typed text, over the base style. |
| `lineHeight` | `Float?` | `null` | Line height of the typed text, in sp, over the base style. |

**DSL example:**
```kotlin
TextField(
    id = "password",
    label = "Password",
    visualTransformation = keyboardVisualTransformationPassword(),
    events = { /* OnTextChanged, keyboard actions, etc. */ }
)
```

**Triggers fired:** `OnTextChanged` (every keystroke where the text actually changes vs. `value`, new text as incoming data) — plus, depending on `keyboardOptions.imeAction`, exactly one of `OnKeyboardDone`/`OnKeyboardGo`/`OnKeyboardNext`/`OnKeyboardPrevious`/`OnKeyboardSearch`/`OnKeyboardSend` — plus `OnLeadingIconClick`/`OnTrailingIconClick`, only when the matching `clickable*Icon` flag is `true`.

**Notes:** the ten text style fields are the same fields, types and meaning as on `SimpleText`: `typography` is the base style and each other field replaces one property of it. There is no `singleLine` field — `maxLines = 1` is the equivalent, and unlike Compose's `singleLine` the field limits the line count but does not scroll horizontally. The Compose `keyboardActions` are the `OnKeyboard*` triggers above. `clickableTrailingIcon` defaults to `true` while `clickableLeadingIcon` defaults to `false` — a real asymmetry, not an oversight (matches the common "clear button on the right" pattern). The renderer re-syncs its local cursor state whenever the server pushes a new `value` (e.g. via `UpdateTiles`), placing the caret at the end of the new text — editing a field the user is actively focused on can move their cursor. `GetData`/`EvaluateData` see no entry at all when `value` is empty, not an empty string.

### `DateRangePicker`

Renders an inline Material 3 `DateRangePicker`: a calendar where the user picks a start and an end date. Unlike
the `DatePicker` tile it has no text field and no dialog; the picker is part of the layout.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `startDate` | `String?` | `null` | Selected start, as an ISO `yyyy-MM-dd` date. Defaults to none. |
| `endDate` | `String?` | `null` | Selected end, as an ISO `yyyy-MM-dd` date. Defaults to none. |
| `displayMode` | `DisplayMode?` | `null` | Initial mode, `pickerDateRangePickerMode` or `inputDateRangePickerMode`. Defaults to the calendar. |
| `yearRange` | `YearRange?` | `null` | Years that can be chosen, built with `dateRangePickerYearRange`. Defaults to the Compose range. |
| `colors` | `DatePickerColorsSchema?` | `null` | Picker colors, built with `datePickerColors`. Defaults to the Compose colors. |
| `title` | `String?` | `null` | Replaces the default title. Defaults to the Compose title. |
| `headline` | `String?` | `null` | Replaces the default headline. Defaults to the Compose headline. |
| `showModeToggle` | `Boolean?` | `null` | `false` hides the calendar/fields toggle. Defaults to `null`, which shows it. |

**DSL example:**
```kotlin
DateRangePicker(startDate = "2026-03-02", endDate = "2026-03-08", style = { size(width = fillHorizontally(), height = fixedVertically(520)) })
```

**Triggers fired:** `OnDateRangeSelectedEventTrigger` — fired every time the user changes the selection, never by a server update, carrying the list of start and end ISO dates as incoming data (the end `null` while it is not chosen).

**Notes:** `startDate` and `endDate` are ISO `yyyy-MM-dd` dates and both optional. A selection the calendar cannot show (a date that does not parse or is outside of `yearRange`, an end without a start or before it) shows as no selection, and fires nothing. The user's picks are kept in the client without a server round trip, and a server update of the dates replaces the selection. The tile exposes the selection under the key a data read asks for, as a list of the two dates (the end `null` while it is not chosen), and produces nothing while no start date is chosen. `displayMode` picks the calendar (`DisplayMode.PICKER`, the default) or the text fields (`DisplayMode.INPUT`) as the initial mode; `yearRange` limits the selectable years (the Compose default when `null` or when its end is before its start); `colors` is the same schema `DatePicker.pickerColors` uses; `title` and `headline` replace the default title and headline text; `showModeToggle` `false` hides the button that switches between calendar and fields (shown when `null`).

### `TimeInput`

Renders an inline Material 3 `TimeInput`: hour and minute text fields to type a time. Unlike the `TimePicker` tile
it has no text field anchor and no dialog, and no clock face; the input is part of the layout.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `time` | `String?` | `null` | Time shown, as an ISO `HH:mm` string. Defaults to none (midnight). |
| `is24Hour` | `Boolean?` | `null` | `false` shows the 12-hour form with AM/PM. Defaults to `null`, which is 24-hour. |
| `colors` | `TimePickerColorsSchema?` | `null` | Colors, built with `timePickerColors`. Defaults to the Compose colors. |

**DSL example:**
```kotlin
TimeInput(time = "14:30")
```

**Triggers fired:** `OnTimeSelectedEventTrigger` — fired every time the user changes the time, never by a server update, carrying the time as an ISO `HH:mm` string as incoming data.

**Notes:** `time` is an ISO `HH:mm` time, optional (midnight when `null` or when it is not a time of the day, such as `25:70`). The user's input is kept in the client without a server round trip, and a server update of `time` replaces it. The tile exposes the time under the key a data read asks for. `is24Hour` `false` shows the 12-hour form with an AM/PM selector (24-hour when `null`) and `colors` is the same schema `TimePicker.pickerColors` uses; left `null` it keeps the Compose default.

## Images & icons

### `Icon`

Renders a single Material Symbol described by `icon` — its name, color, size and style. The standalone icon tile; `style` applies to the icon's own layout node.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `icon` | `IconSchema` | required | Material Symbol name, color, size and style. |
| `badge` | tile block? | `null` | A tile (typically a `Badge`) drawn at the top end of the icon like a `BadgedBox`, overlapping it without enlarging the tile. A child tile: findable by id and updatable with `UpdateTiles`; only the last tile of the block is used. |
| `contentDescription` | `String?` | `null` | Text assistive technology reads for the icon. `null` leaves the icon without a description. |

**DSL example:**
```kotlin
Icon(id = "star", icon = icon(name = "star", color = color(ColorSchema.Theme.Color.PRIMARY)))

Icon(
    id = "favorite",
    icon = icon(name = "favorite"),
    contentDescription = "Add to favorites",
    events = { /* Trigger events on OnClick */ }
)
```

**Triggers fired:** `OnClick` (tapped) and `OnLongPress` (long pressed), each only when the tile declares an event for it. A tile with neither renders with no click target; set a content description when a tile is made tappable. No `OnDisplay`. Use `IconButton` for a tappable icon with the Material button styling.

**Notes:** `style` defaults to wrap-content on both axes.

### `Image`

Renders a Compose `Image` from a drawable bundled with the client application. `resourceName` is looked up in the app's `DrawableResourcesHolder` (populated by the app-host at startup) — when nothing is registered under that name, **nothing is rendered at all**, no fallback, no error trigger.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `resourceName` | `String` | required | Name looked up in the client's `DrawableResourcesHolder`. |
| `contentDescription` | `String?` | `null` | Accessibility description. |
| `contentScale` | `ContentScale` (`CROP`/`FIT`/`FILL_HEIGHT`/`FILL_WIDTH`/`INSIDE`/`FILL_BOUNDS`) | `imageFitContentScale()` | How the image scales to its bounds. |
| `alpha` | `Float` | `1.0f` | Opacity. |
| `alignment` | `AlignmentSchema.TwoDimensional` | `alignToCenter()` | Placement of the image within its bounds when the aspect ratio doesn't fill them. |
| `colorFilter` | `ColorFilterSchema?` | `null` | Filter applied to the pixels the image draws — `tintColorFilter(color, blendMode)` (`null` mode is `SRC_IN`: opaque pixels take the color), `colorMatrixFilter(values)` (exactly 20 values, a 4×5 matrix in row-major order) or `lightingColorFilter(multiply, add)`. `null` draws the image unchanged. |

**DSL example:**
```kotlin
Image(
    id = "logo",
    resourceName = "app_logo",
    contentScale = imageFitContentScale(),
    colorFilter = tintColorFilter(color(themeColorPrimary()))
)
```

**Triggers fired:** `OnClick` (tapped) and `OnLongPress` (long pressed), each only when the tile declares an event for it. A tile with neither renders with no click target; set a content description when a tile is made tappable.

**Notes:** use `AsyncImage` for images from the network or raw bytes — this tile can only show assets bundled with the client app.

### `AsyncImage`

Renders a Coil `AsyncImage` loading its content from `model` — a remote URL, raw bytes, or base64 (decoded client-side before being handed to Coil).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `model` | `Model` (`Url(url)`/`ArrayOfBytes(byteArray)`/`Base64(base64)`) | required | Image source — `urlImageModel(url)`, `arrayOfBytesImageModel(bytes)`, `base64ImageModel(base64)`. |
| `contentDescription` | `String?` | `null` | Accessibility description. |
| `contentScale` | `ContentScale` (`CROP`/`FIT`/`FILL_HEIGHT`/`FILL_WIDTH`/`INSIDE`/`FILL_BOUNDS`) | `fitContentScale()` | How the image scales to its bounds. |
| `alpha` | `Float` | `1.0f` | Opacity. |
| `clipToBounds` | `Boolean` | `true` | Whether the image is clipped to its layout bounds. |
| `alignment` | `AlignmentSchema.TwoDimensional` | `alignToCenter()` | Placement within its bounds. |
| `colorFilter` | `ColorFilterSchema?` | `null` | Filter applied to the pixels the image draws — `tintColorFilter(...)`, `colorMatrixFilter(...)` or `lightingColorFilter(...)`, as on `Image`. `null` draws the image unchanged. |
| `filterQuality` | `FilterQualitySchema?` | `null` | Resampling quality when the image is drawn at another size — `filterQualityNone()`/`filterQualityLow()`/`filterQualityMedium()`/`filterQualityHigh()`. `null` keeps the Coil default, low. |
| `placeholder` | `PainterSchema?` | `null` | Drawn while the image loads — `resourcePainter(name)` (a drawable of the client, as `Image` looks it up) or `colorPainter(color)`. `null` draws nothing. |
| `error` | `PainterSchema?` | `null` | Drawn when loading fails; `OnAsyncImageLoadFailure` still fires. `null` draws nothing. |
| `fallback` | `PainterSchema?` | `null` | Drawn when the model is empty (a blank URL, no bytes, a blank base64 string). `null` uses `error`, as Coil does. |

**DSL example:**
```kotlin
AsyncImage(
    id = "avatar",
    model = urlImageModel("https://example.com/avatar.png"),
    contentScale = cropContentScale(),
    placeholder = colorPainter(color(themeColorSurfaceVariant())),
    error = resourcePainter("avatar_broken"),
    events = {
        AddTiles(
            trigger = EventTriggers.onAsyncImageLoadFailure(),
            groupingTileId = "avatar_box",
            tiles = { /* fallback */ }
        )
    }
)
```

**Triggers fired:** `OnAsyncImageLoadStart` (Coil enters loading state), `OnAsyncImageLoadSuccess` (decoded and drawn), `OnAsyncImageLoadFailure` (load failed) — all three can fire more than once over the tile's lifetime, including on every reload triggered by `model` changing. Also `OnClick` (tapped) and `OnLongPress` (long pressed).

**Notes:** fires no `OnDisplay`. `OnClick` and `OnLongPress` are fired only when the tile declares an event for them. A tile with neither renders with no click target; set a content description when a tile is made tappable. A resource painter naming a drawable the client does not have draws nothing and does not fail. An empty model reaches Coil as no data, so `fallback` (or `error`) is drawn and the failure trigger fires. A base64 string that is not valid (a `data:` prefix or a line break included) is a load that fails: `error` is drawn and the failure trigger fires. A painter that changes while it is shown is drawn again without another load.

## Containers & layout

### `AdaptiveVisibility`

Conditionally renders `tiles` based on the current window size class. Children are composed only when **both** `widthVisibility` and `heightVisibility` are satisfied — otherwise nothing is emitted at all (not composed, not merely hidden).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | The children, composed only when both breakpoints are satisfied. |
| `widthVisibility` | `WidthVisibility` (`VisibleFrom(bp)`/`VisibleUntil(bp)`, `bp` ∈ Compact/Medium/Expanded/Large/ExtraLarge) | `widthVisibleUntilExtraLarge()` | Width condition — `VisibleFrom` satisfied above the breakpoint (exclusive); `VisibleUntil` satisfied at or below it (inclusive). |
| `heightVisibility` | `HeightVisibility` (same shape, `bp` ∈ Compact/Medium/Expanded — 3 levels, not 5) | `heightVisibleUntilExpanded()` | Height condition, same semantics as width. |

**DSL example:**
```kotlin
AdaptiveVisibility(
    widthVisibility = widthVisibleFrom(WidthBreakpoint.Medium)
) {
    NavigationRail(/* ... */)
}
```

**Triggers fired:** `OnDisplay` (always, once, regardless of whether the breakpoints are satisfied), `OnWidthBreakpointSatisfied`/`OnWidthBreakpointNotSatisfied` (on first composition and every width change), `OnHeightBreakpointSatisfied`/`OnHeightBreakpointNotSatisfied` (same, for height).

**Notes:** width and height conditions are evaluated independently — one can report satisfied while the other reports not satisfied, and in that case the children still stay hidden. Width has 5 breakpoint levels, height only 3 — a real asymmetry in the schema. When both conditions hold, children are hosted in a `Box` carrying this tile's `style`/`visibility`.

### `Box`

Renders a Compose `Box` stacking `tiles` on top of each other in declaration order (later children paint above earlier ones), all positioned by `alignment`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | `{}` (empty) | Stacked children. |
| `alignment` | `AlignmentSchema.TwoDimensional` | `alignToTopStart()` | Placement applied to every child. |

**DSL example:**
```kotlin
Box(alignment = alignToCenter()) {
    Image(id = "cover", resourceName = "hero")
    SimpleText(text = "Welcome", color = color(ColorSchema.Theme.Color.ON_PRIMARY))
}
```

**Triggers fired:** `OnDisplay` (always), `OnClick`/`OnLongPress` (only if the matching event is declared on this tile — otherwise the box isn't made interactive at all).

**Notes:** never scrollable. Its children get only the `Box` scope: `style { align(...) }` and `style { matchParentSize() }` work, `weight` and the other column/row instructions are ignored. `propagateMinConstraints` is not carried: every tile's `size` resets minimum constraints, so a child could never observe it.

### `Card`

Renders a Material 3 card hosting `tiles` in a `ColumnScope`. `kind` picks the composable: `DEFAULT` → `Card`, `ELEVATED` → `ElevatedCard`, `OUTLINED` → `OutlinedCard`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | Children, stacked vertically. |
| `kind` | `Kind` (`DEFAULT`/`ELEVATED`/`OUTLINED`) | `defaultCard()` | Visual variant — `defaultCard()`/`elevatedCard()`/`outlinedCard()`. |
| `shape` | `ShapeSchema?` | `null` | Shape of the card, any shape helper (`roundedCornerShape(...)`, `cutCornerShape(...)`, `themeShape(...)`). `null` keeps the shape of the kind. |
| `colors` | `CardColorsSchema?` | `null` | `cardColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)`, applied over the defaults of the kind; a color left out keeps its default. |
| `elevation` | `CardElevationSchema?` | `null` | `cardElevation(defaultElevation, pressedElevation, focusedElevation, hoveredElevation, draggedElevation, disabledElevation)`, applied over the defaults of the kind; a state left out keeps its default. |
| `border` | `BorderStrokeSchema?` | `null` | `borderStroke(color, thickness)` along the card's shape. The outlined kind draws it instead of its default outline, the default kind draws it when set, the elevated kind ignores it. Not `style { border(...) }`, which wraps the whole tile box. |
| `enabled` | `Boolean?` | `null` (`true`) | `false` turns the click of a card that declares `OnClick` or `OnLongPress` off and applies the disabled colors and elevation; no effect on a card with no event. |

**DSL example:**
```kotlin
Card(kind = elevatedCard()) {
    SimpleText(text = "Order #1234")
    SimpleText(text = "Delivered", color = color(ColorSchema.Theme.Color.PRIMARY))
}
```

**Triggers fired:** `OnDisplay` (always), `OnClick` and `OnLongPress` (each only if declared).

**Notes:** the card is clickable only when it declares an event. With no event it is a plain card (no ripple, click action or button role); with `OnClick` it is the clickable `Card`; with `OnLongPress` it is a plain card whose surface also reacts to a long press, clipped to its shape (so the shadow of an elevated card is clipped too), and a tap does nothing unless `OnClick` is declared as well. **Changed in 2.0.0:** every card used to be clickable even with no event. Its children get only the `Column` scope, so `weightVertically` works.

### `Surface`

Renders a Material 3 `Surface` hosting `tiles` stacked like in a `Box`: a container with a shape, a color, a content color, an elevation and a border, that can be plain, clickable, selectable or toggleable. Use it instead of a `Box` plus `style` when text and icons with no color of their own must follow the surface color (`contentColor`), or when the surface must be tinted by `tonalElevation`; use a `Card` for the card look in a column.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | Children, stacked like in a `Box`. |
| `shape` | `ShapeSchema?` | `null` (a rectangle) | Shape of the surface, any shape helper (`roundedCornerShape(...)`, `cutCornerShape(...)`, `themeShape(...)`). |
| `color` | `ColorSchema?` | `null` (the theme `surface` color) | Color of the surface. |
| `contentColor` | `ColorSchema?` | `null` (the color that contrasts with `color`) | Color children that use the ambient content color (text and icons with no color of their own) draw with. |
| `tonalElevation` | `ElevationSchema?` | `null` (none) | `elevation(...)` that tints `color` by the elevation's amount. |
| `shadowElevation` | `ElevationSchema?` | `null` (none) | `elevation(...)` of the shadow drawn along the shape. |
| `border` | `BorderStrokeSchema?` | `null` | `borderStroke(color, thickness)` along the surface's shape. |
| `enabled` | `Boolean?` | `null` (`true`) | `false` turns off the reaction of a clickable, selectable or toggleable surface; no effect on a plain one. |
| `selected` | `Boolean?` | `null` | Makes the surface selectable and sets its selected state. |
| `checked` | `Boolean?` | `null` | Makes the surface toggleable and sets its checked state; wins over `selected`. |

**DSL example:**
```kotlin
Surface(
    shape = roundedCornerShape(12),
    color = color(themeColorPrimary()),
    shadowElevation = elevation(4),
    events = { SendNetworkRequest(trigger = EventTriggers.onClick(), url = "/buy") }
) {
    SimpleText(text = "Buy now")
}
```

**Triggers fired:** `OnClick` (a clickable or selectable surface, only if declared), `OnCheck`, `OnUncheck` and `OnCheckChanged` (a toggleable surface). A plain surface fires none, and `OnDisplay` is not fired.

**Notes:** the mode comes from what the tile declares: plain with no `OnClick` event and neither `selected` nor `checked`; clickable with an `OnClick` event; selectable with `selected`; toggleable with `checked`, which wins over `selected`. A toggleable surface flips `checked` by itself on a tap, keeping it as state. With `checked` set, the tile exposes it under the key a data read asks for, so `GetData` and `EvaluateData` can read it; without it, it exposes nothing. A selectable surface does not change its own look: drive the selection with `UpdateTiles`. Unlike the Compose `Surface`, the children are not forced to fill it: they keep their own size and use `align` like in a `Box`.

### `Column`

Renders a Compose `Column` stacking `tiles` vertically, spaced by `arrangement` and aligned horizontally by `alignment`. When `scrollable` is `true`, gets a `verticalScroll` modifier — every child is still composed eagerly (not lazily), so prefer `LazyColumn` for long lists.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | Children, stacked vertically. |
| `filterChildrenByTerm` | `String?` | `null` | When set, only renders children whose `searchableTerms` contain this term (case-insensitive substring); children without `searchableTerms` are filtered out. |
| `arrangement` | `ArrangementSchema.Vertical` | `arrangeVerticallyToTop()` | Spacing between children along the main axis. |
| `alignment` | `AlignmentSchema.Horizontal` | `alignHorizontallyToStart()` | Cross-axis alignment. **Breaking in 2.0.0:** the centered value's wire name is now `center_horizontally` (was `center`); a payload from an older server that centers a `Column` no longer decodes. |
| `scrollable` | `Boolean` | `false` | Whether the column can be scrolled vertically. |

**DSL example:**
```kotlin
Column(arrangement = arrangeVerticallySpacedBy(12), scrollable = true) {
    SimpleText(text = "Item 1")
    SimpleText(text = "Item 2")
}
```

**Triggers fired:** `OnDisplay` (always), `OnClick`/`OnLongPress` (only if declared), `OnScrolled` (fires when scroll direction changes, so once however long the scroll is — `ScrollDirection.Bottom` forward, `ScrollDirection.Top` backward; only meaningful when `scrollable` is `true`).

**Notes:** its children get only the `Column` scope, so `weightVertically` works and `weightHorizontally` is ignored. A scroll command waits for the tiles added or removed just before it in the same chain. Also listens on the screen broadcast channel for programmatic scroll-to-top/bottom/offset commands addressed to its `id` — the offset variant is a **pixel offset**, not an item index (contrast with `LazyColumn`, below).

### `LazyColumn`

Renders a Compose `LazyColumn` over `tiles` — one lazy item per child, keyed by the child's `id`. Only visible children are composed, making this the tile for long or paginated lists.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | Children, virtualized. |
| `filterChildrenByTerm` | `String?` | `null` | Same substring filter as `Column`. |
| `arrangement` | `ArrangementSchema.Vertical` | `arrangeVerticallyToTop()` | Spacing between items. |
| `alignment` | `AlignmentSchema.Horizontal` | `alignHorizontallyToStart()` | Cross-axis alignment. **Breaking in 2.0.0:** the centered value's wire name is now `center_horizontally` (was `center`); a payload from an older server that centers a `Column` no longer decodes. |
| `scrollThreshold` | `Int?` | `null` | Infinite-scroll pagination guard: how many items from the end count as "near the end". See Notes. |
| `considerLoadingItemAtEndOnThresholdReached` | `Boolean` | `true` | Requires the list to have grown by more than one item to re-fire the threshold trigger, accounting for a trailing loading placeholder. |
| `contentPadding` | `PaddingSchema?` | `null` | Padding around the items inside the list, on its four sides in dp; the first and last item can scroll clear of it. `null` is no padding. |
| `reverseLayout` | `Boolean?` | `null` (`false`) | `true` lays the items out from the bottom: the list still starts at the first item, which sits at the bottom. |
| `userScrollEnabled` | `Boolean?` | `null` (`true`) | `false` stops scrolling by touch or wheel; the scroll commands addressed to this tile's `id` still work. |
| `displayScrollbar` | `Boolean` | `false` | Draws a vertical scrollbar on the trailing edge — honoured on every platform, typically useful on desktop/web. |

**DSL example:**
```kotlin
LazyColumn(scrollThreshold = 5, displayScrollbar = true) {
    items.forEach { item -> Card(id = item.id) { SimpleText(text = item.title) } }
}
```

**Triggers fired:** `OnDisplay` (always), `OnClick` and `OnLongPress` (each only if declared), `OnScrolled` (`ScrollDirection.Bottom`/`Top`, when the direction changes), `OnScrollThresholdReached` (only when `scrollThreshold` is set — fires at most once per item count, see Notes).

**Notes:** its items get only the lazy item scope: a weight means that fraction of the list (`fillParentMaxHeight`), not a share of what is left. The list itself obeys its style in its parent like any tile (`weightVertically`, `align`, `matchParentSize`, `zIndex`), and the scrollbar follows its margin and visibility. A scroll command waits for the tiles added or removed just before it in the same chain. Scrolling to the bottom shows the end of the last item even when it is taller than the list. Programmatic scroll-to-item commands take a **child index**, not a pixel offset (contrast with the non-lazy `Column`). `OnScrollThresholdReached` fires when the end comes within `scrollThreshold` items, and again each time the list grows while it stays that close, so pages too short to fill the list keep asking for the next one. It never repeats a failed page by itself: after the loading placeholder leaves without a page, it fires when the user scrolls away from the end and back. Cutting the list by two items or more starts it over. A `scrollThreshold` changed by the server takes effect at once. For pagination via `scrollThreshold`, give the list a bounded height: a fixed one, `fillVertically()`, or `weightVertically(1f)` inside a `Column`. With a wrapped height inside a scrollable parent every item is laid out at once and it never scrolls. See `skill/mosaic-server/SKILL.md` §9 for the full pagination recipe.

### `LazyRow`

Horizontal counterpart of `LazyColumn` — same virtualization, pagination and scrollbar mechanics, laid out horizontally.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | Children, virtualized. |
| `filterChildrenByTerm` | `String?` | `null` | Same substring filter. |
| `arrangement` | `ArrangementSchema.Horizontal` | `arrangeHorizontallyToStart()` | Spacing between items. |
| `alignment` | `AlignmentSchema.Vertical` | `alignVerticallyToTop()` | Cross-axis alignment. **Breaking in 2.0.0:** the centered value's wire name is now `center_vertically` (was `center`); a payload from an older server that centers a `Row` no longer decodes. |
| `scrollThreshold` | `Int?` | `null` | Same pagination guard as `LazyColumn`. |
| `considerLoadingItemAtEndOnThresholdReached` | `Boolean` | `true` | Same as `LazyColumn`. |
| `contentPadding` | `PaddingSchema?` | `null` | Padding around the items inside the list, on its four sides in dp; the first and last item can scroll clear of it. `null` is no padding. |
| `reverseLayout` | `Boolean?` | `null` (`false`) | `true` lays the items out from the end: the list still starts at the first item, which sits at the end. |
| `userScrollEnabled` | `Boolean?` | `null` (`true`) | `false` stops scrolling by touch or wheel; the scroll commands addressed to this tile's `id` still work. |
| `displayScrollbar` | `Boolean` | `false` | Draws a horizontal scrollbar along the bottom edge. |

**DSL example:**
```kotlin
LazyRow(arrangement = arrangeHorizontallySpacedBy(8)) {
    tags.forEach { tag -> AssistChip(id = tag.id, text = tag.label) }
}
```

**Triggers fired:** `OnDisplay`, `OnClick` and `OnLongPress` (each only if declared), `OnScrolled` (`ScrollDirection.End`/`Start`, when the direction changes), `OnScrollThresholdReached` (same semantics as `LazyColumn`).

**Notes:** its items get only the lazy item scope: a weight means that fraction of the list (`fillParentMaxWidth`), not a share of what is left. The list itself obeys its style in its parent like any tile (`weightHorizontally`, `align`, `matchParentSize`, `zIndex`), and the scrollbar follows its margin and visibility. A scroll command waits for the tiles added or removed just before it in the same chain. Scrolling to the end shows the end of the last item even when it is wider than the list. `scrollThreshold` behaves as in `LazyColumn`. Scroll-to-item commands take a child index. For pagination, give the list a bounded width: a fixed one, `fillHorizontally()`, or `weightHorizontally(1f)` inside a `Row`. See `skill/mosaic-server/SKILL.md` §9 for the full pagination recipe.

### `Row`

Renders a Compose `Row` laying `tiles` out horizontally, spaced by `arrangement` and aligned vertically by `alignment`. When `scrollable` is `true`, gets a `horizontalScroll` modifier — children still composed eagerly, prefer `LazyRow` for long lists.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | Children, laid out horizontally. |
| `filterChildrenByTerm` | `String?` | `null` | Same substring filter as `Column`. |
| `arrangement` | `ArrangementSchema.Horizontal` | `arrangeHorizontallyToStart()` | Spacing between children. |
| `alignment` | `AlignmentSchema.Vertical` | `alignVerticallyToTop()` | Cross-axis alignment. **Breaking in 2.0.0:** the centered value's wire name is now `center_vertically` (was `center`); a payload from an older server that centers a `Row` no longer decodes. |
| `scrollable` | `Boolean` | `false` | Whether the row can be scrolled horizontally. |

**DSL example:**
```kotlin
Row(arrangement = arrangeHorizontallySpacedBy(8), alignment = alignVerticallyToCenter()) {
    Icon(icon = icon("info"))
    SimpleText(text = "Info")
}
```

**Triggers fired:** `OnDisplay`, `OnClick`/`OnLongPress` (only if declared), `OnScrolled` (`ScrollDirection.End`/`Start`, when the direction changes; only meaningful when `scrollable` is `true`).

**Notes:** its children get only the `Row` scope, so `weightHorizontally` works and `weightVertically` is ignored. A scroll command waits for the tiles added or removed just before it in the same chain. Scroll-to-offset commands are a pixel offset, same as `Column`.

### `SelectionContainer`

Wraps `tiles` in a Compose `SelectionContainer`, making text rendered by its descendants selectable and copyable with the platform's selection handles and context menu.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | `{}` (empty) | Children whose text becomes selectable. |

**DSL example:**
```kotlin
SelectionContainer {
    SimpleText(text = "This paragraph can be selected and copied.")
}
```

**Triggers fired:** none — not even `OnDisplay`. `events` declared on this tile are never fired; wire events on the children instead.

**Notes:** its children get no parent scope (`weight`, `align` and `matchParentSize` are ignored) and are stacked, put a `Column`/`Row` inside for a specific arrangement. When `style` gives this tile a size, every child is stretched to at least that size.

### `Shimmer`

Renders a `Box` hosting `tiles` with a continuously animated shimmer effect applied over the whole subtree — the standard way to build a skeleton/loading placeholder out of plain tiles.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | The placeholder shapes to shimmer over. |

**DSL example:**
```kotlin
Shimmer {
    Column {
        Box(style = { size(width = fillHorizontally(), height = fixedVertically(16)) }) {}
    }
}
```

**Triggers fired:** `OnDisplay` — always, once.

**Notes:** the shimmer is purely visual — children stay interactive, so build the placeholder out of non-clickable tiles to avoid confusing taps. The tile itself is never clickable; children are stacked and get only the `Box` scope, so `align` and `matchParentSize` work.

### `Carousel`

Renders a Material 3 horizontal carousel over `tiles`, one child per item. `type` picks the composable: `MultiBrowse` → `HorizontalMultiBrowseCarousel` (items vary in size, edges shrink), `Uncontained` → `HorizontalUncontainedCarousel` (fixed item width).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | One child per carousel item. |
| `type` | `CarouselTypeSchema` — `multiBrowse(preferredItemWidth, minSmallItemWidth?, maxSmallItemWidth?)` or `uncontained(itemWidth)` | required | Layout strategy — see above. |
| `itemSpacing` | `Int` | `0` | Gap between items, dp. |
| `contentPadding` | `Int` | `0` | Horizontal padding around the carousel content, dp (horizontal only). |
| `userScrollEnabled` | `Boolean` | `true` | Whether the user can swipe manually. |

**DSL example:**
```kotlin
Carousel(type = multiBrowse(preferredItemWidth = 280)) {
    items.forEach { item -> Card(id = item.id) { Image(resourceName = item.image) } }
}
```

**Triggers fired:** `OnDisplay` (always), `OnPageChanged` (fires once per matching direction when the current item changes — `Direction.Any` always, `Direction.Start`/`Direction.End` when landing on the first/last item, `Direction.Index(item)` for the new index; the initial item doesn't fire; carries the new item index as `incomingData`), and `OnLongPress` (long pressed, only if declared; the tile fires no `OnClick`).

**Notes:** shares its scroll-control broadcast channel with `Pager` — the same `ScrollColumnTile`/`ScrollPagerTile`-style commands addressed to this tile's `id` drive it (begin/end/next/previous, clamped to the valid range, so requesting past the ends is a no-op). Its children get no parent scope: `weight`, `align` and `matchParentSize` are ignored in them. A scroll command waits for the tiles added or removed just before it in the same chain.

### `FlexBox`

Renders a Compose `FlexBox` hosting `tiles` with CSS-flexbox semantics.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | Children, laid out with flexbox rules. |
| `filterChildrenByTerm` | `String?` | `null` | Same substring filter as `Column`. |
| `direction` | `FlexDirectionSchema` (`Row`/`RowReverse`/`Column`/`ColumnReverse`) | `flexDirectionRow()` | Main axis and its reversal. |
| `justifyContent` | `FlexJustifyContentSchema` (`Start`/`Center`/`End`/`SpaceBetween`/`SpaceAround`/`SpaceEvenly`) | `flexJustifyStart()` | Distribution along the main axis. |
| `alignItems` | `FlexAlignItemsSchema` (`Start`/`End`/`Center`/`Stretch`/`Baseline`) | `flexAlignItemsStart()` | Cross-axis alignment within a line. |
| `alignContent` | `FlexAlignContentSchema` (`Start`/`End`/`Center`/`Stretch`/`SpaceBetween`/`SpaceAround`) | `flexAlignContentStart()` | Distribution of the lines themselves — only takes effect when `wrap` allows multiple lines. |
| `wrap` | `FlexWrapSchema` (`NoWrap`/`Wrap`/`WrapReverse`) | `flexNoWrap()` | Whether items wrap onto new lines. |
| `columnGap` | `Int` | `0` | Column gap, dp. |
| `rowGap` | `Int` | `0` | Row gap, dp. |

**DSL example:**
```kotlin
FlexBox(wrap = flexWrap(), justifyContent = flexJustifySpaceBetween()) {
    tags.forEach { tag -> AssistChip(id = tag.id, text = tag.label) }
}
```

**Triggers fired:** `OnDisplay` (always), `OnClick` and `OnLongPress` (each only if declared).

**Notes:** its children get only the `FlexBox` scope (grow, shrink, basis, align-self, order). A child that measures its content lazily (`LazyColumn`, `LazyRow`, the lazy grids, pagers, carousels) can't take a `flexHorizontally` width: Compose asks it for an intrinsic size it can't give, and the screen fails. Give it a fixed or filling width. Never scrollable, every child composed eagerly.

### `FlowRow`

Renders a Compose `FlowRow` laying `tiles` out horizontally, wrapping onto new lines when they no longer fit.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | Children, wrapped across lines as needed. |
| `filterChildrenByTerm` | `String?` | `null` | Same substring filter as `Column`. |
| `horizontalArrangement` | `ArrangementSchema.Horizontal` | `arrangeHorizontallyToStart()` | Spacing between items within a line. |
| `verticalArrangement` | `ArrangementSchema.Vertical` | `arrangeVerticallyToTop()` | Spacing between the lines themselves. |
| `maxItemsInEachRow` | `Int` | `Int.MAX_VALUE` | Caps how many children a single line may hold. |
| `itemVerticalAlignment` | `AlignmentSchema.Vertical?` | `null` (top) | Vertical alignment of each item within its line, `alignVerticallyTo…()`. |
| `maxLines` | `Int?` | `null` (unbounded) | Maximum number of lines; items that do not fit are not laid out. |
| `overflow` | `FlowOverflowSchema?` | `null` (clip) | What happens to the items beyond `maxLines`: `flowOverflowClip()` or `flowOverflowVisible()` (keeps the clipped items drawn). The Compose expand indicators are not carried: they need a run-time item count. |

**DSL example:**
```kotlin
FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
    filters.forEach { f -> FilterChip(id = f.id, text = f.label, selected = f.active) }
}
```

**Triggers fired:** `OnDisplay` (always), `OnClick` and `OnLongPress` (each only if declared).

**Notes:** its children get only the `FlowRow` scope (`weightHorizontally` and `fillRowVertically`). Never scrollable, every child composed eagerly. Stable (not experimental), unlike `FlexBox`/`Grid`.

### `Grid`

Renders a Compose `Grid` (CSS-grid-like) hosting `tiles`. `columns`/`rows` declare the track template.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | Children, placed onto the grid. |
| `filterChildrenByTerm` | `String?` | `null` | Same substring filter as `Column`. |
| `columns` | `List<GridTrackSchema>` | required | Column tracks — `gridColumnFixed(dp)`, `gridColumnFraction(f)`, `gridColumnFlexible(fr)`, `gridColumnAuto()`, `gridColumnMaxContent()`, `gridColumnMinContent()`. |
| `rows` | `List<GridTrackSchema>` | required (builder), empty allowed in schema | Row tracks — same helpers with `gridRow*` prefix. Empty derives row tracks implicitly. |
| `columnGap` | `Int` | `0` | Column gap, dp. |
| `rowGap` | `Int` | `0` | Row gap, dp. |
| `flow` | `GridFlowSchema` (`Row`/`Column`) | `flowGridThroughRows()` | Whether children are placed row-first or column-first. |

**DSL example:**
```kotlin
Grid(
    columns = listOf(gridColumnFlexible(1f), gridColumnFlexible(1f)),
    rows = emptyList(),
    columnGap = 8, rowGap = 8
) {
    products.forEach { p -> Card(id = p.id) { Image(resourceName = p.image) } }
}
```

**Triggers fired:** `OnDisplay` (always), `OnClick`/`OnLongPress` (only if declared).

**Notes:** the DSL function's `rows` parameter has **no default**, even though the underlying schema defaults it to an empty list — pass `rows = emptyList()` explicitly to get the "derive row tracks implicitly" behavior via the DSL. Its children get only the `Grid` scope (`spanHorizontally` and `spanVertically`, alone or together). Never scrollable, every child composed eagerly.

### `LazyTiles`

Renders a `Column` whose content is fetched from the network at display time — the only tile that issues its own network call directly, outside the event pipeline.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `url` | `String` | required | Endpoint fetched to load the real content. |
| `method` | `HttpMethod` | `httpGet()` | HTTP method used for the fetch. |
| `body` | `AnySerializable?` | `null` | Request body. |
| `headers` | `Map<String, String>?` | `null` | Request headers. |
| `failureTiles` | `List<TileSchema>` | `{}` (empty) | Rendered when the fetch or decode fails. |
| `placeholderTiles` | `List<TileSchema>` | `{}` (empty) | Rendered while the fetch is in flight. |

**DSL example:**
```kotlin
LazyTiles(
    url = "/api/recommendations",
    placeholderTiles = { Shimmer { /* skeleton */ } },
    failureTiles = { SimpleText(text = "Couldn't load recommendations") }
)
```

**Triggers fired:** `OnDisplay` (always), `OnLoadTilesStart` (right before the request), then exactly one of `OnLoadTilesSuccess` (response received and decoded) or `OnLoadTilesFailure` (transport or decode error — the `Throwable` is the incoming data).

**Notes:** the expected response is a JSON array of tile schemas, replacing `placeholderTiles`/`failureTiles` once loaded. The fetch fires once, on the IO dispatcher, via a single-shot effect — since it bypasses the event pipeline entirely, it's not affected by event chaining and there's no `trigger` to hook the request itself to. Reloading is done remotely via the `ReloadLazyTiles` event, targeting this tile's `id`. `OnLoadTilesSuccess` and `OnLoadTilesFailure` fire once the result is on the screen: an event chained to the first can already update the loaded tiles, and a `ReloadLazyTiles` chained to the second asks again. Leaving the screen while loading is not a failure. Children are laid out in a plain `Column` that is never scrollable, and `weightVertically` works in them.

### `Pager`

Renders a Compose `HorizontalPager` over `tiles`, one page per child.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | One child per page. |
| `pageSize` | `PageSizeSchema` (`Fill`/`Fixed(dp)`) | `pageFill()` | Full-width pages or a fixed width — `pageFill()`/`pageFixed(dp)`. |
| `pageSpacing` | `Int` | `0` | Gap between pages, dp. |
| `contentPadding` | `Int` | `0` | Horizontal padding around the pager content, dp (horizontal only, unlike the four-sided `contentPadding` of `LazyColumn`/`LazyRow`). |
| `beyondViewportPageCount` | `Int` | `0` | How many off-screen pages stay composed. |
| `verticalAlignment` | `AlignmentSchema.Vertical?` | `null` (centered) | Vertical alignment of a page shorter than the pager, `alignVerticallyTo…()`. |
| `userScrollEnabled` | `Boolean?` | `null` (`true`) | `false` stops swiping; the page commands addressed to this tile's `id` still work. |
| `reverseLayout` | `Boolean?` | `null` (`false`) | `true` lays the pages out from the end: the pager still starts at the first page, and the next one comes from the other side. |

**DSL example:**
```kotlin
Pager(pageSize = pageFill()) {
    onboardingSteps.forEach { step -> Column(id = step.id) { /* ... */ } }
}
```

**Triggers fired:** `OnDisplay` (always), `OnPageChanged` (fires once per matching direction on every settled page change — `Direction.Any` always, `Direction.Start`/`End` on first/last page, `Direction.Index(page)` for the new index; the initial page doesn't fire; carries the new page index as `incomingData`. Wiring several directions means several chains run for the same page change), and `OnLongPress` (long pressed, only if declared; the tile fires no `OnClick`).

**Notes:** horizontal only. Same scroll-control broadcast mechanism as `Carousel` (begin/end/next/previous, clamped to valid range). Its children get no parent scope: `weight`, `align` and `matchParentSize` are ignored in them. A scroll command waits for the tiles added or removed just before it in the same chain.

### `PullToRefresh`

Renders a Material 3 `PullToRefreshBox` wrapping `tiles`, showing the refresh indicator while `isRefreshing` is `true`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | required | Content wrapped by the pull gesture — put a scrollable tile inside for the gesture to feel natural. |
| `isRefreshing` | `Boolean` | `false` | Whether the refresh indicator is currently shown. |
| `enabled` | `Boolean?` | `null` (`true`) | `false` turns the pull gesture off, so `OnPull` never fires. |
| `threshold` | `Int?` | `null` (Material 3 default) | Distance in dp the indicator must be pulled before the refresh starts; the finger moves about twice that. |
| `contentAlignment` | `AlignmentSchema.TwoDimensional?` | `null` (top start) | Alignment of `tiles` inside the container, `alignTo…()`. |
| `indicator` | `TileSchema?` (a tile block) | `null` (default spinner) | Tile drawn at the top center instead of the default spinner, only while refreshing. It gets no pull progress, so use a static or self-animated tile. Only the last tile of the block is used. |

**DSL example:**
```kotlin
PullToRefresh(id = "feed", isRefreshing = false, events = {
    RefreshScreen(
        trigger = EventTriggers.onPull(),
        events = {
            StopRefreshing(trigger = EventTriggers.onSuccess(), tileId = "feed")
            StopRefreshing(trigger = EventTriggers.onFailure(), tileId = "feed")
        }
    )
}) {
    LazyColumn { /* ... */ }
}
```

**Triggers fired:** `OnDisplay` (always), `OnPull` (fired when the user completes a pull gesture — hook the refresh work to this).

**Notes:** pulling sets `isRefreshing = true` locally, immediately, with no server round trip — but nothing turns it back off automatically. The server must chain a `StopRefreshing` event pointing at this tile's `id` onto **both** the success and the failure branch of the refresh flow, or the indicator spins forever. Children are stacked and get only the `Box` scope, so `align` and `matchParentSize` work.

### `VerticalPager`

Renders a Compose `VerticalPager` over `tiles`, one page per child, scrolling vertically. It is the vertical
counterpart of the `Pager` tile and takes the same parameters, with the axes swapped: `pageSize` chooses between
full-height pages (`PagerTileSchema.PageSizeSchema.Fill`) and fixed-height pages
(`PagerTileSchema.PageSizeSchema.Fixed`, in dp); `pageSpacing` and `contentPadding` are dp values (the padding is
vertical only), and `beyondViewportPageCount` controls how many off-screen pages stay composed.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | `required` | Declares the pages, one child tile each. |
| `pageSize` | `PagerTileSchema.PageSizeSchema` | `PagerTileSchema.PageSizeSchema.Fill` | Page extent along the scroll axis, `pageFill` (default) or `pageFixed` in dp. |
| `pageSpacing` | `Int` | `0` | Gap between pages in dp. Defaults to `0`. |
| `contentPadding` | `Int` | `0` | Vertical padding around the pages in dp. Defaults to `0`. |
| `beyondViewportPageCount` | `Int` | `0` | Off-screen pages kept composed. Defaults to `0`. |
| `horizontalAlignment` | `AlignmentSchema.Horizontal?` | `null` | Aligns narrower pages along the cross axis. Defaults to `null`, which centers them. |
| `userScrollEnabled` | `Boolean?` | `null` | `false` stops swiping. Defaults to `null`, which is `true`. |
| `reverseLayout` | `Boolean?` | `null` | `true` lays pages out from the end. Defaults to `null`, which is `false`. |

**DSL example:**
```kotlin
VerticalPager(style = { size(width = fillHorizontally(), height = fixedVertically(160)) }) {
    repeat(3) { i -> SimpleText(text = "Page $i", style = { padding(horizontal = 12, vertical = 12) }) }
}
```

**Triggers fired:** `OnDisplayEventTrigger` — fired once when the tile enters composition (keyed by tile id). `OnPageChangedEventTrigger` — fired whenever the settled current page changes (the initial page is skipped), once per direction the new page matches, exactly as `Pager` does: `Direction.Any` always, `Direction.Start` on the first page, `Direction.End` on the last page and `Direction.Index(page)` for the new index. `OnLongPressEventTrigger` — fired when the pager is long-pressed, but **only if** an `OnLongPress` event is declared on this tile. The tile fires no `OnClick`: a plain tap passes through.

**Notes:** `horizontalAlignment` aligns pages narrower than the pager along its cross axis (`Alignment.CenterHorizontally` when `null`). `userScrollEnabled` `false` stops the user from swiping it while the page commands addressed to its `id` still work (`true` when `null`). `reverseLayout` lays the pages out from the end; the pager still starts at the first page (`false` when `null`). the tile reacts to the same scroll-to-begin, scroll-to-end, next-page and previous-page commands addressed to its `id` as `Pager`, each optionally animated, with the page clamped to the valid range.

### `LazyVerticalGrid`

Renders a Compose `LazyVerticalGrid`; the grid scrolls vertically and `columns` divides its width. Only the visible children of `tiles` are composed, and each child is laid out in a cell of
`columns` (`GridCellsSchema.Fixed`, `GridCellsSchema.Adaptive` or `GridCellsSchema.FixedSize`).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | `required` | Declares the children, one cell each. |
| `columns` | `GridCellsSchema` | `required` | How the cross axis is divided; use `fixedGridCells`, `adaptiveGridCells` or `fixedSizeGridCells`. |
| `filterChildrenByTerm` | `String?` | `null` | Term used to filter `tiles` by their own `searchableTerms`. Defaults to none (no filtering). |
| `contentPadding` | `PaddingSchema?` | `null` | Padding around the content. Defaults to none. |
| `verticalSpacing` | `Int?` | `null` | Vertical gap between cells in dp. Defaults to none. |
| `horizontalSpacing` | `Int?` | `null` | Horizontal gap between cells in dp. Defaults to none. |
| `reverseLayout` | `Boolean?` | `null` | `true` lays items out from the end. Defaults to `null`, which is `false`. |
| `userScrollEnabled` | `Boolean?` | `null` | `false` stops scrolling. Defaults to `null`, which is `true`. |

**DSL example:**
```kotlin
LazyVerticalGrid(
    columns = fixedGridCells(2),
    style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
) {
    repeat(8) { i -> SimpleText(text = "Cell $i", style = { padding(horizontal = 12, vertical = 12) }) }
}
```

**Triggers fired:** `OnDisplayEventTrigger` — fired once when the tile enters composition (keyed by tile id). `OnClickEventTrigger` — fired when the grid itself is tapped, but **only if** an `OnClick` event is declared on this tile. `OnLongPressEventTrigger` — fired when the grid is long-pressed, but **only if** an `OnLongPress` event is declared on this tile.

**Notes:** `contentPadding` pads the content, `verticalSpacing` and `horizontalSpacing` are the gaps between cells in dp (none when `null`), `reverseLayout` lays the items out from the end, where they stay when they do not fill the grid (`false` when `null`) and `userScrollEnabled` `false` stops the user from scrolling it (`true` when `null`). when `filterChildrenByTerm` is set, only children whose own `searchableTerms` contain it (case-insensitive) are shown; a child without `searchableTerms` is hidden while the filter is active. unlike `LazyColumn` and `LazyRow`, the grids have no scroll threshold, scroll direction triggers or scroll commands: Mosaic's pagination helpers observe a `LazyListState`, which grids do not have.

### `LazyHorizontalGrid`

Renders a Compose `LazyHorizontalGrid`; the grid scrolls horizontally and `rows` divides its height. Only the visible children of `tiles` are composed, and each child is laid out in a cell of
`rows` (`GridCellsSchema.Fixed`, `GridCellsSchema.Adaptive` or `GridCellsSchema.FixedSize`).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | `required` | Declares the children, one cell each. |
| `rows` | `GridCellsSchema` | `required` | How the cross axis is divided; use `fixedGridCells`, `adaptiveGridCells` or `fixedSizeGridCells`. |
| `filterChildrenByTerm` | `String?` | `null` | Term used to filter `tiles` by their own `searchableTerms`. Defaults to none (no filtering). |
| `contentPadding` | `PaddingSchema?` | `null` | Padding around the content. Defaults to none. |
| `verticalSpacing` | `Int?` | `null` | Vertical gap between cells in dp. Defaults to none. |
| `horizontalSpacing` | `Int?` | `null` | Horizontal gap between cells in dp. Defaults to none. |
| `reverseLayout` | `Boolean?` | `null` | `true` lays items out from the end. Defaults to `null`, which is `false`. |
| `userScrollEnabled` | `Boolean?` | `null` | `false` stops scrolling. Defaults to `null`, which is `true`. |

**DSL example:**
```kotlin
LazyHorizontalGrid(
    rows = fixedGridCells(2),
    style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
) {
    repeat(8) { i -> SimpleText(text = "Cell $i", style = { padding(horizontal = 12, vertical = 12) }) }
}
```

**Triggers fired:** `OnDisplayEventTrigger` — fired once when the tile enters composition (keyed by tile id). `OnClickEventTrigger` — fired when the grid itself is tapped, but **only if** an `OnClick` event is declared on this tile. `OnLongPressEventTrigger` — fired when the grid is long-pressed, but **only if** an `OnLongPress` event is declared on this tile.

**Notes:** `contentPadding` pads the content, `verticalSpacing` and `horizontalSpacing` are the gaps between cells in dp (none when `null`), `reverseLayout` lays the items out from the end, where they stay when they do not fill the grid (`false` when `null`) and `userScrollEnabled` `false` stops the user from scrolling it (`true` when `null`). when `filterChildrenByTerm` is set, only children whose own `searchableTerms` contain it (case-insensitive) are shown; a child without `searchableTerms` is hidden while the filter is active. unlike `LazyColumn` and `LazyRow`, the grids have no scroll threshold, scroll direction triggers or scroll commands: Mosaic's pagination helpers observe a `LazyListState`, which grids do not have.

### `LazyVerticalStaggeredGrid`

Renders a Compose `LazyVerticalStaggeredGrid`; items keep their own height, so columns are not aligned in rows, and `columns` divides its width. Only the visible children of `tiles` are composed, and each child is laid out in a cell of
`columns` (`GridCellsSchema.Fixed`, `GridCellsSchema.Adaptive` or `GridCellsSchema.FixedSize`).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | `required` | Declares the children, one cell each. |
| `columns` | `GridCellsSchema` | `required` | How the cross axis is divided; use `fixedGridCells`, `adaptiveGridCells` or `fixedSizeGridCells`. |
| `filterChildrenByTerm` | `String?` | `null` | Term used to filter `tiles` by their own `searchableTerms`. Defaults to none (no filtering). |
| `contentPadding` | `PaddingSchema?` | `null` | Padding around the content. Defaults to none. |
| `verticalSpacing` | `Int?` | `null` | Vertical gap between cells in dp. Defaults to none. |
| `horizontalSpacing` | `Int?` | `null` | Horizontal gap between cells in dp. Defaults to none. |
| `reverseLayout` | `Boolean?` | `null` | `true` lays items out from the end. Defaults to `null`, which is `false`. |
| `userScrollEnabled` | `Boolean?` | `null` | `false` stops scrolling. Defaults to `null`, which is `true`. |

**DSL example:**
```kotlin
LazyVerticalStaggeredGrid(
    columns = fixedGridCells(2),
    style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
) {
    repeat(8) { i -> SimpleText(text = "Cell $i", style = { padding(horizontal = 12, vertical = 12) }) }
}
```

**Triggers fired:** `OnDisplayEventTrigger` — fired once when the tile enters composition (keyed by tile id). `OnClickEventTrigger` — fired when the grid itself is tapped, but **only if** an `OnClick` event is declared on this tile. `OnLongPressEventTrigger` — fired when the grid is long-pressed, but **only if** an `OnLongPress` event is declared on this tile.

**Notes:** `contentPadding` pads the content, `verticalSpacing` and `horizontalSpacing` are the gaps between cells in dp (none when `null`), `reverseLayout` lays the items out from the end, where they stay when they do not fill the grid (`false` when `null`) and `userScrollEnabled` `false` stops the user from scrolling it (`true` when `null`). when `filterChildrenByTerm` is set, only children whose own `searchableTerms` contain it (case-insensitive) are shown; a child without `searchableTerms` is hidden while the filter is active. unlike `LazyColumn` and `LazyRow`, the grids have no scroll threshold, scroll direction triggers or scroll commands: Mosaic's pagination helpers observe a `LazyListState`, which grids do not have.

### `LazyHorizontalStaggeredGrid`

Renders a Compose `LazyHorizontalStaggeredGrid`; items keep their own width, so rows are not aligned in columns, and `rows` divides its height. Only the visible children of `tiles` are composed, and each child is laid out in a cell of
`rows` (`GridCellsSchema.Fixed`, `GridCellsSchema.Adaptive` or `GridCellsSchema.FixedSize`).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | `required` | Declares the children, one cell each. |
| `rows` | `GridCellsSchema` | `required` | How the cross axis is divided; use `fixedGridCells`, `adaptiveGridCells` or `fixedSizeGridCells`. |
| `filterChildrenByTerm` | `String?` | `null` | Term used to filter `tiles` by their own `searchableTerms`. Defaults to none (no filtering). |
| `contentPadding` | `PaddingSchema?` | `null` | Padding around the content. Defaults to none. |
| `verticalSpacing` | `Int?` | `null` | Vertical gap between cells in dp. Defaults to none. |
| `horizontalSpacing` | `Int?` | `null` | Horizontal gap between cells in dp. Defaults to none. |
| `reverseLayout` | `Boolean?` | `null` | `true` lays items out from the end. Defaults to `null`, which is `false`. |
| `userScrollEnabled` | `Boolean?` | `null` | `false` stops scrolling. Defaults to `null`, which is `true`. |

**DSL example:**
```kotlin
LazyHorizontalStaggeredGrid(
    rows = fixedGridCells(2),
    style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
) {
    repeat(8) { i -> SimpleText(text = "Cell $i", style = { padding(horizontal = 12, vertical = 12) }) }
}
```

**Triggers fired:** `OnDisplayEventTrigger` — fired once when the tile enters composition (keyed by tile id). `OnClickEventTrigger` — fired when the grid itself is tapped, but **only if** an `OnClick` event is declared on this tile. `OnLongPressEventTrigger` — fired when the grid is long-pressed, but **only if** an `OnLongPress` event is declared on this tile.

**Notes:** `contentPadding` pads the content, `verticalSpacing` and `horizontalSpacing` are the gaps between cells in dp (none when `null`), `reverseLayout` lays the items out from the end, where they stay when they do not fill the grid (`false` when `null`) and `userScrollEnabled` `false` stops the user from scrolling it (`true` when `null`). when `filterChildrenByTerm` is set, only children whose own `searchableTerms` contain it (case-insensitive) are shown; a child without `searchableTerms` is hidden while the filter is active. unlike `LazyColumn` and `LazyRow`, the grids have no scroll threshold, scroll direction triggers or scroll commands: Mosaic's pagination helpers observe a `LazyListState`, which grids do not have.

### `HorizontalCenteredHeroCarousel`

Renders a Compose `HorizontalCenteredHeroCarousel` over `tiles`, one item per child: a carousel whose focused item
is centered and large, flanked by a smaller item on each side. It is a separate tile from `Carousel`, which covers
the multi-browse and uncontained layouts.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | `List<TileSchema>` | `required` | Declares the items, one child tile each. |
| `maxItemWidth` | `Int?` | `null` | Cap on the width of the focused item in dp. Defaults to none. |
| `itemSpacing` | `Int` | `0` | Gap between items in dp. Defaults to `0`. |
| `contentPadding` | `Int` | `0` | Horizontal padding around the items in dp. Defaults to `0`. |
| `userScrollEnabled` | `Boolean` | `true` | `false` stops manual swiping. Defaults to `true`. |
| `minSmallItemWidth` | `Int?` | `null` | Lower bound of the side items' width in dp. Defaults to the Compose default. |
| `maxSmallItemWidth` | `Int?` | `null` | Upper bound of the side items' width in dp. Defaults to the Compose default. |

**DSL example:**
```kotlin
HorizontalCenteredHeroCarousel(
    maxItemWidth = 220,
    style = { size(width = fillHorizontally(), height = fixedVertically(160)) }
) {
    repeat(4) { i -> SimpleText(text = "Item $i", style = { padding(horizontal = 12, vertical = 12) }) }
}
```

**Triggers fired:** `OnDisplayEventTrigger` — fired once when the tile enters composition (keyed by tile id). `OnPageChangedEventTrigger` — fired whenever the current item changes (the initial item is skipped), once per direction the new item matches: `Direction.Any` always, `Direction.Start` on the first item, `Direction.End` on the last item and `Direction.Index(item)` for the new index. `OnLongPressEventTrigger` — fired when the carousel is long-pressed, but **only if** an `OnLongPress` event is declared on this tile. The tile fires no `OnClick`: a plain tap passes through.

**Notes:** `maxItemWidth` caps the width of the focused item in dp (unbounded when `null`) and `minSmallItemWidth` and `maxSmallItemWidth` bound the shrunken side items in dp (the `CarouselDefaults` values when `null`). `itemSpacing` and `contentPadding` are dp values (the padding is horizontal only) and `userScrollEnabled` toggles manual swiping. like `Carousel`, the tile reacts to the pager scroll commands (to begin, to end, next, previous, each optionally animated) addressed to its `id`, with the item clamped to the valid range.

## Animation

### `AnimatedTransform`

Animates alpha, rotation, scale and translation of `tiles` between a `from` and a `to` set of values, optionally through `keyframes`. It is time-driven: it starts when a `PlayAnimation` event addressed to its `id` arrives (or on first composition when `autoPlay` is `true`), and can be paused, resumed, stopped and sought by the other animation events. With `iterations = infiniteIterations()` it covers spin, pulse and shake loops. Renders a `Box` whose content is drawn through `Modifier.graphicsLayer`, so the children keep their measured size and are not recomposed on every frame.

**Parameters** (beyond the 5 base fields):

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `from` | `AnimatedValuesSchema` (`animatedValues(alpha, rotationX, rotationY, rotationZ, scaleX, scaleY, translationX, translationY)`, all nullable) | empty | Values at progress 0 of a normal iteration. |
| `to` | `AnimatedValuesSchema` | empty | Values at progress 1. |
| `keyframes` | `List<AnimationKeyframeSchema>?` (`animationKeyframe(fraction, values)`) | `null` | Intermediate sets, each at a fraction strictly between 0 and 1; a fraction at or outside 0 or 1 is ignored. |
| `spec` | `AnimationSpecSchema` (`Tween`/`Spring`) | `Tween()` | Timing of one iteration. A tween honours the `speed` of `PlayAnimation`; a spring does not. |
| `iterations` | `AnimationIterations` — `finiteIterations(n)`, `infiniteIterations()` | `finiteIterations(1)` | How many iterations to run; a finite count of 0 or less runs once. |
| `direction` | `AnimationDirection` — `normalDirection()`, `reverseDirection()`, `alternateDirection()` | normal | Which way each iteration runs; alternate runs every second one backwards. |
| `delayMillis` | `Int` | `0` | Wait before the first iteration of a run, in ms. |
| `autoPlay` | `Boolean` | `false` | Start on first composition. |
| `transformOriginX` / `transformOriginY` | `Float` | `0.5f` | Pivot of rotation and scale as a fraction of the width/height. |
| `tiles` | `List<TileSchema>` | required | The animated children. |

**DSL example:**
```kotlin
AnimatedTransform(
    id = "badge",
    from = animatedValues(scaleX = 1f, scaleY = 1f),
    to = animatedValues(scaleX = 1.3f, scaleY = 1.3f),
    iterations = infiniteIterations(),
    direction = alternateDirection(),
    autoPlay = true
) {
    Icon(/* ... */)
}

AnimatedTransform(preset = spin(), autoPlay = true) { Icon(/* ... */) }
```
Presets `pulse()`, `spin()` and `shake()` return an `AnimationPreset` accepted by a second `AnimatedTransform` overload.

**Triggers fired:** `OnDisplay` (once, on first composition), `OnAnimationStart` (when a run starts — a play event or `autoPlay`; not on resume), `OnAnimationRepeat` (start of every iteration after the first; the iteration number is the incoming data), `OnAnimationEnd` (a finite animation completes its last iteration), `OnAnimationCancel` (a running animation is stopped, or the tile leaves composition while running). A pause fires none.

**Notes:** each property interpolates linearly in progress between consecutive sets (`from`, the sorted keyframes that set it, `to`); a property absent from a set takes its neutral value there (alpha 1, rotation 0, scale 1, translation 0) and one absent from every set is never touched. Translation is in dp, rotation in degrees, alpha is clamped to 0..1. `PlayAnimation` with its defaults restarts in every state. `SeekAnimation` sets the time position and leaves the animation paused. A `speed` of 0, negative or NaN counts as 1. Pause when idle, resume when not paused and stop when not running do nothing. Compare the static `alpha`/`rotate`/`scale`/`translate` of `StyleSchema`, which do not animate.

### `AnimatedVisibility`

Shows or hides `tiles` with enter and exit transitions, like Compose's `AnimatedVisibility`. While `visible` is `true` the children are composed, while `false` they are not.

**Parameters** (beyond the 5 base fields):

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `visible` | `Boolean` | `true` | Whether the children are shown. |
| `enter` | `List<EnterTransitionSchema>` | `emptyList()` | Transitions combined with `+` when the children appear (`FadeIn`, `SlideInHorizontally`, `SlideInVertically`, `ScaleIn`, `ExpandIn`, …). |
| `exit` | `List<ExitTransitionSchema>` | `emptyList()` | Same for disappearing (`FadeOut`, `SlideOut…`, `ScaleOut`, `ShrinkOut`, …). |
| `animateSize` | `AnimationSpecSchema?` | `null` | When set, the tile's measured height grows from zero on show and shrinks to zero on hide along this spec, in parallel with `enter`/`exit`, so the tiles below and the parent container move progressively. Without it (or an explicit `ExpandIn`/`ShrinkOut`) fade, slide and scale only change the drawing and the layout takes the final size on the first frame. |
| `tiles` | `List<TileSchema>` | required | The children shown and hidden. |

**DSL example:**
```kotlin
AnimatedVisibility(
    id = "details",
    visible = false,
    enter = listOf(fadeIn(), scaleIn()),
    exit = listOf(fadeOut(), shrinkOut()),
    animateSize = AnimationSpecSchema.Tween(durationMillis = 300, delayMillis = 0, easing = EasingType.FAST_OUT_SLOW_IN)
) {
    SimpleText(text = "Details")
}
```

**Triggers fired:** `OnDisplay` (once), `OnAnimationStart` (an enter or exit transition starts), `OnAnimationEnd` (it finishes), `OnAnimationCancel` (interrupted by another change of the flag, or the tile leaves composition mid-transition).

**Notes:** a tile first composed with `visible = true` shows its children at once, without running `enter`. An empty list means no animation in that direction. The tile keeps a local copy of the flag seeded from `visible`: a screen update that changes `visible` replaces it, and `PlayAnimation` addressed to the tile sets it to `true` (or `false` when the event has `reverse = true`). `PauseAnimation`, `ResumeAnimation`, `StopAnimation` and `SeekAnimation` do nothing on this tile.

### `AnimatedContent`

Swaps its content by key with a transition, like Compose's `AnimatedContent`: renders the entry of `contents` whose key equals `currentKey`.

**Parameters** (beyond the 5 base fields):

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `currentKey` | `String` | required | Key of the entry to show. |
| `contents` | `AnimatedContentScope.() -> Unit` with `content(key) { tiles }` per entry | required | The keyed entries. |
| `transition` | `ContentTransitionSchema` (`enter`, `exit`) | `ContentTransitionSchema()`; `fadeThrough(durationMillis)` is a ready crossfade | Transitions of the swap. |
| `animateSize` | `AnimationSpecSchema?` | `null` | When set, the tile's measured size animates along this spec from the outgoing entry's size to the incoming one's, so the tiles below follow progressively. Without it the size changes at once even if `transition` fades or slides. |

**DSL example:**
```kotlin
AnimatedContent(currentKey = "loading", transition = fadeThrough()) {
    content("loading") { CircularProgressIndicator() }
    content("done") { SimpleText(text = "Done") }
}
```

**Triggers fired:** `OnDisplay` (once), `OnAnimationStart` (a swap starts), `OnAnimationEnd` (it finishes), `OnAnimationCancel` (interrupted by another change of `currentKey`).

**Notes:** a `currentKey` that matches no entry renders nothing and logs a warning; with two entries on the same key the first is used. A screen update that sets `currentKey` to the value it already has runs no transition. Empty enter and exit lists replace the content at once. The animation control events do nothing on this tile.

## App bars

### `TopAppBar`

Renders a Material 3 top app bar. `barStyle` picks the composable: `DEFAULT` → `TopAppBar`, `CENTER_ALIGNED` → `CenterAlignedTopAppBar`, `MEDIUM` → `MediumTopAppBar`, `LARGE` → `LargeTopAppBar`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `title` | tile block | required | Fills the title slot — most often a `SimpleText`. Only the last tile of the block is used. |
| `navigationIcon` | tile block? | `null` | Fills the leading slot — typically an `IconButton`. Empty slot when omitted. Only the last tile of the block is used. |
| `actions` | tile block? | `null` | Fills the trailing slot, a row. Each one can use a horizontal weight and a vertical align. Empty slot when omitted. |
| `barStyle` | `TopAppBarStyle` (`DEFAULT`/`CENTER_ALIGNED`/`MEDIUM`/`LARGE`) | `defaultTopAppBar()` | Visual variant — `defaultTopAppBar()`, `centerAlignedTopAppBar()`, `mediumTopAppBar()`, `largeTopAppBar()`. |
| `colors` | `TopAppBarColorsSchema?` | `null` | `topAppBarColors(containerColor, scrolledContainerColor, navigationIconContentColor, titleContentColor, actionIconContentColor, subtitleContentColor)`, applied over the defaults of the bar; a color left out keeps its default. |
| `containerInsets` | `WindowInsetsSchema?` | `null` (the bar's default) | The bar's own window insets, `containerInsetsStatusBar()` and the like: the background extends under the system area and the content sits below it. Not `style { windowInsets(...) }`, which pads outside the tile. |
| `expandedHeight` | `Int?` | `null` | Height of the expanded bar, dp. |
| `collapsedHeight` | `Int?` | `null` | Height of the collapsed bar, dp. `MEDIUM` and `LARGE` only. |
| `contentPadding` | `PaddingSchema?` | `null` | Padding around the content, `paddingValues(...)`. `DEFAULT` and `CENTER_ALIGNED` only. |
| `subtitle` | tile block? | `null` | Tile drawn under the title. `DEFAULT` only; uses the Material 3 Expressive overload, experimental. Only the last tile of the block is used. |
| `titleHorizontalAlignment` | `AlignmentSchema.Horizontal?` | `null` (start) | Alignment of the title, `alignHorizontallyTo…()`. `DEFAULT` only; Expressive overload, experimental. |
| `scrollBehavior` | `TopAppBarScrollBehaviorSchema?` | `null` (the bar does not react) | `pinnedScrollBehavior()`, `enterAlwaysScrollBehavior()` or `exitUntilCollapsedScrollBehavior()`: how the bar reacts to the **vertical** scrolling of the screen's content. `PINNED` keeps it in place and applies its scrolled container color, `ENTER_ALWAYS` hides it on scroll down and shows it on scroll up, `EXIT_UNTIL_COLLAPSED` collapses `MEDIUM`/`LARGE` bars. |

**DSL example:**
```kotlin
TopAppBar(
    title = { SimpleText(text = "Settings") },
    navigationIcon = { IconButton(icon = icon("arrow_back"), events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "root") }) },
    barStyle = centerAlignedTopAppBar()
)
```

**Triggers fired:** none — not clickable. Wire events on the slot tiles (typically `IconButton`s inside `navigationIcon`/`actions`) instead.

**Notes:** `title` is required — omitting it throws at grid-build time on the server. `title` and `navigationIcon` only keep the **last** tile declared inside their block if more than one is added; declare exactly one. **Scrolling:** with `scrollBehavior` set, the screen applies the bar's scroll connection to its whole content area, so a vertical scroll of any scrollable tile of the screen (a `LazyColumn`, a scrollable `Column`, a `Pager`'s vertical content) moves the bar and a horizontal scroll does not; no scrollable tile needs a field. With several bars that set it, the last one composed wins, and a bar that leaves the screen releases it. Without `scrollBehavior` the bar never moves.

### `BottomAppBar`

Renders a Material 3 `BottomAppBar` with `actions` laid out on the leading side and an optional `floatingActionButton` docked at the trailing edge.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `actions` | `List<TileSchema>` | required | Tiles laid out in a row on the leading side. Each one can use a horizontal weight and a vertical align. |
| `floatingActionButton` | tile block? | `null` | Any tile docked at the trailing edge, typically a `FloatingActionButton`. Only the last tile of the block is used. |
| `containerColor` | `ColorSchema?` | `null` | Color of the bar. |
| `contentColor` | `ColorSchema?` | `null` (follows `containerColor`) | Color of the bar's content. |
| `tonalElevation` | `ElevationSchema?` | `null` | Tints the bar only when its color is the theme's `surface`; it draws no shadow. Built with `elevation(...)`. |
| `contentPadding` | `PaddingSchema?` | `null` | Padding around the content, `paddingValues(...)`. |
| `containerInsets` | `WindowInsetsSchema?` | `null` (the bar's default) | The bar's own window insets, `containerInsetsNavigationBar()` and the like: the background extends under the system area. Not `style { windowInsets(...) }`. |

**DSL example:**
```kotlin
BottomAppBar(
    actions = { IconButton(icon = icon("search"), events = { /* ... */ }) },
    floatingActionButton = { FloatingActionButton(icon = icon("add"), size = standardFloatingActionButton()) }
)
```

**Triggers fired:** none — not clickable. Wire events on the action tiles instead.

**Notes:** `floatingActionButton` also keeps only the last declared tile if more than one is added.

### `FlexibleBottomAppBar`

Renders a Material 3 (expressive, experimental) `FlexibleBottomAppBar`: a bottom bar whose `content` tiles are laid
out freely in a row, unlike `BottomAppBar`, which has a fixed actions area and a docked floating action button.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `content` | `List<TileSchema>` | `required` | Declares the tiles laid out in the bar. |
| `containerColor` | `ColorSchema?` | `null` | Color of the bar. Defaults to the Compose default. |
| `contentColor` | `ColorSchema?` | `null` | Color of the bar content. Defaults to the color that contrasts with the container. |
| `contentPadding` | `PaddingSchema?` | `null` | Padding around the content. Defaults to the Compose default. |
| `horizontalArrangement` | `ArrangementSchema.Horizontal?` | `null` | Placement of the content tiles along the row. Defaults to the Compose default. |
| `expandedHeight` | `Int?` | `null` | Height of the bar in dp. Defaults to the Compose default. |
| `containerInsets` | `WindowInsetsSchema?` | `null` | The bar's own window insets. Defaults to the Compose default. |

**DSL example:**
```kotlin
FlexibleBottomAppBar {
    IconButton(icon = icon("menu"))
    IconButton(icon = icon("search"))
    IconButton(icon = icon("more_vert"))
}
```

**Triggers fired:** none. The bar itself emits no trigger and is not clickable; wire events on the content
tiles instead.

**Notes:** every field below is optional and, when `null`, keeps the Compose default. `containerColor` and `contentColor` color the bar, `contentPadding` pads the content, `horizontalArrangement` places the content tiles along the row, `expandedHeight` is the bar height in dp and `containerInsets` its own window insets.

## Navigation

### `NavigationBar`

Renders a Material 3 `NavigationBar` with one `NavigationBarItem` per entry in `items`. The selected item's icon draws filled; the rest outlined.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `items` | `List<NavigationBarItem>` (`id`, `icon`, `label?`, `enabled?`, `badgeText?`, `selectedIcon?`) — built via `item(id, icon, label?, enabled?, badgeText?, selectedIcon?)` | required | Entries, one per bar item. Items also take `enabled` (`false`: no click trigger, no selection change, disabled colors), `badgeText` (`null` none, `""` the dot, other text as the badge's text, the rule of `TabItem.badgeText`) and `selectedIcon` (drawn instead of `icon` while selected; absent, `icon` is drawn filled). |
| `selectedItemId` | `String` | required | Id of the currently highlighted item. |
| `containerColor` | `ColorSchema?` | `null` | Color of the bar. |
| `contentColor` | `ColorSchema?` | `null` (follows `containerColor`) | Color of the bar's content. It paints nothing of the items, which take their colors from `colors`. |
| `tonalElevation` | `ElevationSchema?` | `null` | Elevation of the bar, `elevation(...)`. |
| `containerInsets` | `WindowInsetsSchema?` | `null` (the default) | The bar's own window insets, `containerInsets…()`: the background extends under the system area. Not `style { windowInsets(...) }`, which pads outside the tile. |
| `colors` | `NavigationBarItemColorsSchema?` | `null` | `navigationBarItemColors(selectedIconColor, selectedTextColor, indicatorColor, unselectedIconColor, unselectedTextColor, disabledIconColor, disabledTextColor)` for every item; a color left out keeps its default. |
| `alwaysShowLabel` | `Boolean?` | `null` (`true`) | `true` shows every item's label, `false` only the selected item's. |

**DSL example:**
```kotlin
NavigationBar(
    selectedItemId = "home",
    items = {
        item(
            id = "home",
            icon = icon("home"),
            label = "Home"
        )
        item(
            id = "profile",
            icon = icon("person"),
            label = "Profile"
        )
    },
    events = { Navigate(trigger = EventTriggers.onNavigationBarItemClick("home"), destination = "home", navigatorId = "root") }
)
```

**Triggers fired:** `OnNavigationBarItemClick` — fired on tap, carrying the tapped item's `id` (so events can be wired per item, matching the trigger's parameter). Tapping the already-selected item still fires it again.

**Notes:** selection moves locally, instantly, with no server round trip — the bar only tracks which item is highlighted; actually navigating is the job of whatever event you wire to the click. Not clickable itself, fires no `OnDisplay`. **Navigation-bound selection:** `item(...)` takes optional `screenId` and `navigatorId` (`root` when `null`) naming the screen it stands for. When at least one does, the highlighted item is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration and back navigation without a server round trip; while the top screen belongs to no item the item of the nearest screen below it in the stack stays highlighted and `selectedItemId` applies when no screen of the stack belongs to one. Without any `screenId` the selection works as before. Example: `item(id = "home", icon = icon("home"), label = "Home", screenId = "home")`.

### `NavigationRail`

Side-rail counterpart of `NavigationBar` — same selection mechanism, plus optional `header`/`footer` slots. The renderer applies 4dp horizontal / 8dp vertical padding.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `items` | `List<NavigationRailItem>` (`id`, `icon`, `label?`, `enabled?`, `badgeText?`, `selectedIcon?`) — built via `addItem(id, icon, label?, enabled?, badgeText?, selectedIcon?)` | required | Entries, one per rail item. Items also take `enabled` (`false`: no click trigger, no selection change, disabled colors), `badgeText` (`null` none, `""` the dot, other text as the badge's text, the rule of `TabItem.badgeText`) and `selectedIcon` (drawn instead of `icon` while selected; absent, `icon` is drawn filled). |
| `selectedItemId` | `String` | required | Id of the currently highlighted item. |
| `header` | tile block? | `null` | Rendered above the items. Only the last tile of the block is used. |
| `footer` | tile block? | `null` | Rendered at the bottom, pushed down by a weighted spacer. Only the last tile of the block is used. |
| `containerColor` | `ColorSchema?` | `null` | Color of the rail. |
| `contentColor` | `ColorSchema?` | `null` (follows `containerColor`) | Color of the rail's content. |
| `containerInsets` | `WindowInsetsSchema?` | `null` (the default) | The rail's own window insets, `containerInsets…()`: the background extends under the system area. Not `style { windowInsets(...) }`, which pads outside the tile. |
| `colors` | `NavigationRailItemColorsSchema?` | `null` | `navigationRailItemColors(selectedIconColor, selectedTextColor, indicatorColor, unselectedIconColor, unselectedTextColor, disabledIconColor, disabledTextColor)` for every item; a color left out keeps its default. |
| `alwaysShowLabel` | `Boolean?` | `null` (`true`) | `true` shows every item's label, `false` only the selected item's. |

**DSL example:**
```kotlin
NavigationRail(
    selectedItemId = "home",
    items = { addItem(id = "home", icon = icon("home"), label = "Home") },
    footer = { IconButton(icon = icon("settings"), events = { /* ... */ }) }
)
```

**Triggers fired:** `OnNavigationRailItemClick` — same semantics as `NavigationBar`'s `OnNavigationBarItemClick`.

**Notes:** before this change the holder built the `footer` from the `header` tile, so a rail with a footer drew the header's tile there (and none without a header); `header` and `footer` are now distinct children, each found by its id. The wide modal rail (`ModalWideNavigationRail`) is a separate component and is not carried by this tile. The sub-builder for adding an item is named `addItem` here, not `item` (as in `NavigationBar`) — a real naming inconsistency between the two, not a typo in this catalog. Same "selection is local-only, navigation is your job" pattern as `NavigationBar`. **Navigation-bound selection:** `item(...)` takes optional `screenId` and `navigatorId` (`root` when `null`) naming the screen it stands for. When at least one does, the highlighted item is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration and back navigation without a server round trip; while the top screen belongs to no item the item of the nearest screen below it in the stack stays highlighted and `selectedItemId` applies when no screen of the stack belongs to one. Without any `screenId` the selection works as before. Example: `item(id = "home", icon = icon("home"), label = "Home", screenId = "home")`.

### `Tabs`

Renders a Material 3 tab row with one `Tab` per entry in `tabItems`. `tabType` picks the emphasis (`PRIMARY`/`SECONDARY`); `scrollable` picks between the fixed row and the scrollable one.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `selectedTabId` | `String` | required | Id of the currently selected tab. |
| `tabItems` | `List<TabItem>` (`id`, `label?`, `icon?`, `badgeText?`, `enabled?`, `screenId?`, `navigatorId?`) — built via `addTab(id, label?, icon?, badgeText?, enabled?, screenId?, navigatorId?)` | required | Entries, one per tab. A tab with `enabled = false` fires no `OnTabItemClick`, does not change the selection and is announced as disabled, but looks like the others. |
| `tabType` | `Type` (`PRIMARY`/`SECONDARY`) | `primaryTabs()` | Visual emphasis — `primaryTabs()`/`secondaryTabs()`. |
| `scrollable` | `Boolean` | required (no default) | `false` for a fixed row, `true` for a horizontally scrollable one. |
| `containerColor` | `ColorSchema?` | `null` | Color of the row. |
| `contentColor` | `ColorSchema?` | `null` | Color of the row's content. |
| `selectedContentColor` | `ColorSchema?` | `null` | Content color of the selected tab. |
| `unselectedContentColor` | `ColorSchema?` | `null` (follows `selectedContentColor`) | Content color of the other tabs. |
| `indicator` | `TabIndicatorSchema?` | `null` | `tabIndicator(color, width, height, shape)`: the indicator under the selected tab. A secondary row takes `color` and `height` only. Defaults (Material 3 `1.12.0-alpha03`): the tab's content width, 3dp, the primary color, a 3dp rounded rectangle. |
| `divider` | `TabDividerSchema?` | `null` | `tabDivider(visible, color, thickness)`: the line under the row; `tabDivider(visible = false)` hides it. |
| `iconPosition` | `IconPosition?` (`TOP`/`START`) | `null` (`TOP`) | `iconAboveLabel()` (the Compose `Tab`) or `iconBeforeLabel()` (the `LeadingIconTab`), for tabs that have both an icon and a label. |
| `edgePadding` | `Int?` | `null` | Padding before the first tab, dp; scrollable rows only. |
| `minTabWidth` | `Int?` | `null` | Minimum width of a tab, dp; scrollable rows only. |

**DSL example:**
```kotlin
Tabs(
    selectedTabId = "all",
    scrollable = false,
    tabItems = {
        addTab(id = "all", label = "All")
        addTab(
            id = "unread",
            label = "Unread",
            badgeText = ""
        )
    },
    events = { UpdateTiles(trigger = EventTriggers.onTabItemClick("unread"), updates = { /* filter list */ }) }
)
```

**Triggers fired:** `OnTabItemClick` — fired on tap, carrying the tapped tab's `id`.

**Notes:** `badgeText` on a `TabItem`: `null` = no badge, empty string = small dot badge, any other value = badge with that text — 3 states, not 2. The badge attaches to the icon if present, otherwise to the label. When `selectedTabId` matches none of `tabItems`, the indicator goes under the first tab and no tab is drawn or announced as selected. An empty `tabItems` renders nothing. Selection is local-only, same as the other two navigation tiles. **Navigation-bound selection:** `addTab(...)` takes optional `screenId` and `navigatorId` (`root` when `null`) naming the screen it stands for. When at least one does, the highlighted tab is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration and back navigation without a server round trip; while the top screen belongs to no tab the tab of the nearest screen below it in the stack stays highlighted and `selectedTabId` applies when no screen of the stack belongs to one. Without any `screenId` the selection works as before. Example: `addTab(id = "all", label = "All", screenId = "all_tab", navigatorId = "inner")`.

### `NestedNavigationGraph`

Hosts a self-contained Navigation 3 `NavDisplay` inside a tile — a region of a screen gets its own back stack, independent of the screen it lives in.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `navigatorId` | `String` | required | Id under which this graph's `NavigationController` is registered — `Navigate`/`NavigateUp`/`NavigateClearingStack` events target it by this id. |
| `startEntryId` | `String` | required | `screenId` of the entry shown first. |
| `entries` | `NestedNavigationGraphEntryBuilderScope.() -> Unit` — built via `entry(screenId, initialTiles?, initialEvents?, failureTiles?, failureEvents?, transition?, popTransition?, predictivePopTransition?)` | required | Every screen this graph can show. An entry's `initialEvents` defaults to `GetScreen` on display followed by `ChangeScreenState` to success, with the fixed ids `"<screenId>::getScreen"` and `"<screenId>::changeScreenState"`. |
| `defaultTransition` | `ContentTransitionSchema?` | `null` | Fallback enter/exit transition for entries that don't declare their own. |
| `defaultPopTransition` | `ContentTransitionSchema?` | `null` | Fallback transition for popping back. |
| `defaultPredictivePopTransition` | `ContentTransitionSchema?` | `null` | Fallback transition for the predictive-back gesture. |

**DSL example:**
```kotlin
NestedNavigationGraph(
    navigatorId = "settings_graph",
    startEntryId = "settings_home",
    entries = {
        entry(screenId = "settings_home")
        entry(screenId = "settings_profile")
    }
)
```

**Triggers fired:** `OnNavigationEntrySet` — fired whenever an entry is displayed, carrying that entry's `screenId`. Fires for the start destination too, and again every time navigation returns to an already-visited entry.

**Notes:** registration of the `navigatorId` and every `entry` is tied to this tile's own composition — both are undone the moment the tile leaves the screen, so events targeting this graph's `navigatorId` only work while it's actually on screen. Each entry's `initialEvents` defaults to the framework-wide `GetScreen(onDisplay()) { ChangeScreenState(onSuccess(), successState()) }` pair (see §6 "Event Chaining") unless overridden. Each entry keeps its own saveable state and `ViewModelStore`, so navigating back and forth within the graph preserves screen state. The system back gesture pops this graph's own stack, not the screen's. Extras of this graph's entries are kept under its own `navigatorId`, so an entry may reuse the screen id of a root or other nested entry without colliding. The stack starts at `startEntryId`, unless a stack was requested for this `navigatorId` before the tile composed (a link or restored location targeting a screen inside it), in which case it starts from that stack; a request is used once.

### `NavigationDrawerItem`

Renders a Material 3 `NavigationDrawerItem`: a destination of a navigation drawer, with a `label`, an optional
`icon` and an optional `badge` tile.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `label` | `String` | `required` | Text of the item. |
| `selected` | `Boolean` | `required` | Whether the item is drawn selected. The server drives it; a tap fires `onClick`. |
| `icon` | `IconSchema?` | `null` | Icon drawn before the label. Defaults to none. |
| `badge` | `TileSchema?` | `null` | Declares the tile drawn as the badge at the end. Defaults to none. Only the last tile of the block is used. |
| `shape` | `ShapeSchema?` | `null` | Shape of the item and its selection indicator. Defaults to the Compose indicator shape. |
| `colors` | `NavigationDrawerItemColorsSchema?` | `null` | Color overrides; see `navigationDrawerItemColors`. Defaults to the Compose colors. |
| `screenId` | `String?` | `null` | Screen the item stands for; the item is selected while it is on top of `navigatorId`'s back stack, whatever `selected` says. |
| `navigatorId` | `String?` | `null` | Navigator compared with `screenId`. Defaults to `root`. |

**DSL example:**
```kotlin
Column(arrangement = arrangeVerticallySpacedBy(4), style = { size(width = fixedHorizontally(280), height = wrapVertically()) }) {
    NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"))
    NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
}
```

**Triggers fired:** `OnClickEventTrigger` — fired when the item is tapped.

**Notes:** `selected` draws the item with the selected container, icon, text and badge colors. The selection is driven by the server (for example by `UpdateTiles` on a tap); the tile keeps no selection state of its own. `shape` is any `ShapeSchema` (the Compose indicator shape when `null`) and `colors` overrides any of the eight colors; each left `null` keeps the Compose default. **Navigation-bound selection:** with `screenId` set the item is selected while that screen is on top of its navigator (`root` when `navigatorId` is `null`), so it follows deep links, the address bar, restoration and back navigation, in the screen's drawer (`navigationDrawerTiles`) and in the drawer tiles alike. The item has no sibling to remember, so it is not selected while a screen of no item is on top. Without `screenId`, `selected` applies as before. Example: `NavigationDrawerItem(label = "Inbox", selected = false, screenId = "inbox")`.

### `ModalNavigationDrawer`

Renders a Material 3 `ModalNavigationDrawer`: a drawer that slides over the content with a scrim, closed by a tap on the scrim or a swipe.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `drawerContent` | `List<TileSchema>` | `required` | Declares the tiles inside the drawer sheet, typically `NavigationDrawerItem`s. |
| `content` | `List<TileSchema>` | `required` | Declares the tiles of the screen content. |
| `opened` | `Boolean?` | `null` | Whether the drawer is open. Defaults to `null`, which is closed. |
| `gesturesEnabled` | `Boolean?` | `null` | `false` turns the swipe gestures and the tap on the scrim off, so only the Escape key, the dismiss action of accessibility, a server update of `opened` or a control inside the sheet closes the drawer. Defaults to `null`, which is `true`. |
| `scrimColor` | `ColorSchema?` | `null` | Color over the content while open. Defaults to the Compose scrim. |
| `drawerShape` | `ShapeSchema?` | `null` | Shape of the drawer sheet. Defaults to the Compose default of this drawer. |
| `drawerContainerColor` | `ColorSchema?` | `null` | Container color of the sheet. Defaults to the Compose default. |
| `drawerContentColor` | `ColorSchema?` | `null` | Content color of the sheet. Defaults to the color that contrasts with the container. |
| `drawerTonalElevation` | `ElevationSchema?` | `null` | Tonal elevation of the sheet. Defaults to the Compose default. |

**DSL example:**
```kotlin
ModalNavigationDrawer(
    opened = true,
    style = { size(width = fillHorizontally(), height = fixedVertically(320)) },
    drawerContent = {
        NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"))
        NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
        NavigationDrawerItem(label = "Trash", selected = false, icon = icon("delete"))
    },
    content = { SimpleText(text = "Screen content", style = { padding(horizontal = 16, vertical = 16) }) }
)
```

**Triggers fired:** `OnDrawerOpenEventTrigger` — when the drawer opens. `OnDrawerCloseEventTrigger` — when the drawer closes.

**Notes:** `drawerContent` are the tiles drawn inside the drawer sheet, in a column (typically `NavigationDrawerItem` tiles), and `content` the tiles of the screen content next to the drawer, in a column. `opened` tells whether the drawer is open (closed when `null`). A swipe, a tap on the scrim, the Escape key, the dismiss action of accessibility or a server update of `opened` moves the drawer, the client keeps the state without a round trip, and every change after the first composition fires the triggers below. `gesturesEnabled` `false` turns the swipe gestures and the tap on the scrim off (`true` when `null`), so only the Escape key, the dismiss action of accessibility, a server update of `opened` or a control inside the sheet closes the drawer. `drawerShape`, `drawerContainerColor`, `drawerContentColor` and `drawerTonalElevation` style the `ModalDrawerSheet`; `scrimColor` is the color over the content while the drawer is open (the Compose scrim when `null`). Each left `null` keeps the Compose default of this drawer. 

### `DismissibleNavigationDrawer`

Renders a Material 3 `DismissibleNavigationDrawer`: a drawer that pushes the content aside when open and that the user can dismiss.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `drawerContent` | `List<TileSchema>` | `required` | Declares the tiles inside the drawer sheet, typically `NavigationDrawerItem`s. |
| `content` | `List<TileSchema>` | `required` | Declares the tiles of the screen content. |
| `opened` | `Boolean?` | `null` | Whether the drawer is open. Defaults to `null`, which is closed. |
| `gesturesEnabled` | `Boolean?` | `null` | `false` turns the swipe gestures off. Defaults to `null`, which is `true`. |
| `drawerShape` | `ShapeSchema?` | `null` | Shape of the drawer sheet. Defaults to the Compose default of this drawer. |
| `drawerContainerColor` | `ColorSchema?` | `null` | Container color of the sheet. Defaults to the Compose default. |
| `drawerContentColor` | `ColorSchema?` | `null` | Content color of the sheet. Defaults to the color that contrasts with the container. |
| `drawerTonalElevation` | `ElevationSchema?` | `null` | Tonal elevation of the sheet. Defaults to the Compose default. |

**DSL example:**
```kotlin
DismissibleNavigationDrawer(
    opened = true,
    style = { size(width = fillHorizontally(), height = fixedVertically(320)) },
    drawerContent = {
        NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"))
        NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
        NavigationDrawerItem(label = "Trash", selected = false, icon = icon("delete"))
    },
    content = { SimpleText(text = "Screen content", style = { padding(horizontal = 16, vertical = 16) }) }
)
```

**Triggers fired:** `OnDrawerOpenEventTrigger` — when the drawer opens. `OnDrawerCloseEventTrigger` — when the drawer closes.

**Notes:** `drawerContent` are the tiles drawn inside the drawer sheet, in a column (typically `NavigationDrawerItem` tiles), and `content` the tiles of the screen content next to the drawer, in a column. `opened` tells whether the drawer is open (closed when `null`). A swipe, the Escape key, the dismiss action of accessibility (a tap on the content does not close it) or a server update of `opened` moves the drawer, the client keeps the state without a round trip, and every change after the first composition fires the triggers below. `gesturesEnabled` `false` turns the swipe gestures off (`true` when `null`). `drawerShape`, `drawerContainerColor`, `drawerContentColor` and `drawerTonalElevation` style the `DismissibleDrawerSheet`; each left `null` keeps the Compose default of this drawer. 

### `PermanentNavigationDrawer`

Renders a Material 3 `PermanentNavigationDrawer`: a drawer that is always visible beside the content.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `drawerContent` | `List<TileSchema>` | `required` | Declares the tiles inside the drawer sheet, typically `NavigationDrawerItem`s. |
| `content` | `List<TileSchema>` | `required` | Declares the tiles of the screen content. |
| `drawerShape` | `ShapeSchema?` | `null` | Shape of the drawer sheet. Defaults to the Compose default of this drawer. |
| `drawerContainerColor` | `ColorSchema?` | `null` | Container color of the sheet. Defaults to the Compose default. |
| `drawerContentColor` | `ColorSchema?` | `null` | Content color of the sheet. Defaults to the color that contrasts with the container. |
| `drawerTonalElevation` | `ElevationSchema?` | `null` | Tonal elevation of the sheet. Defaults to the Compose default. |

**DSL example:**
```kotlin
PermanentNavigationDrawer(
    style = { size(width = fillHorizontally(), height = fixedVertically(320)) },
    drawerContent = {
        NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"))
        NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
        NavigationDrawerItem(label = "Trash", selected = false, icon = icon("delete"))
    },
    content = { SimpleText(text = "Screen content", style = { padding(horizontal = 16, vertical = 16) }) }
)
```

**Triggers fired:** none.

**Notes:** `drawerContent` are the tiles drawn inside the drawer sheet, in a column (typically `NavigationDrawerItem` tiles), and `content` the tiles of the screen content next to the drawer, in a column. the drawer is always visible; it has no open state and fires no trigger. `drawerShape`, `drawerContainerColor`, `drawerContentColor` and `drawerTonalElevation` style the `PermanentDrawerSheet`; each left `null` keeps the Compose default of this drawer. 

### `ShortNavigationBar`

Renders a Material 3 (expressive, experimental) `ShortNavigationBar` with one `ShortNavigationBarItem` per entry in
`items`. An item is selected when its `ShortNavigationBarItem.id` equals `selectedItemId`; the selected item's icon
is drawn in its filled variant, the others outlined.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `items` | `List<ShortNavigationBarItem>` | `required` | Declares the entries with `addItem`. |
| `selectedItemId` | `String` | `required` | Id of the selected item. A tap on an item moves it in the client and fires `onNavigationBarItemClick`. |
| `containerColor` | `ColorSchema?` | `null` | Color of the bar. Defaults to the Compose default. |
| `contentColor` | `ColorSchema?` | `null` | Color of the bar content. Defaults to the Compose default. It paints nothing of the items, which take their colors from `itemColors`. |
| `containerInsets` | `WindowInsetsSchema?` | `null` | The component's own window insets. Defaults to the Compose default. |
| `arrangement` | `Arrangement?` | `null` | Item placement; use `shortNavigationBarEqualWeight()` or `shortNavigationBarCentered()`. Defaults to the Compose default. |
| `iconPosition` | `NavigationItemIconPositionSchema?` | `null` | Icon above or before the label; use `navigationItemIconPositionTop()` or `navigationItemIconPositionStart()`. Defaults to the Compose default. |
| `itemColors` | `NavigationItemColorsSchema?` | `null` | Color overrides for every item, built with `navigationItemColors`. Defaults to none. |

**Item parameters** (declared inside `items`):

| Parameter | What it's for |
|---|---|
| `id` | Identifier matched against `selectedItemId` and carried by `onNavigationBarItemClick` when tapped. |
| `icon` | Icon of the item, drawn filled when selected and outlined otherwise. |
| `label` | Text next to the icon. Defaults to none (icon only). |
| `enabled` | `false` turns the item off. Defaults to `null`, which is `true`. |
| `badgeText` | Badge on the icon: `null` none, an empty string the small dot, any other value as the badge's text. |
| `selectedIcon` | Icon drawn instead of `icon` while selected. Defaults to `null`, which draws `icon` filled. |
| `screenId` | Screen the item stands for; selected while it is on top of `navigatorId`'s back stack. Defaults to `null`. |
| `navigatorId` | Navigator compared with `screenId`. Defaults to `null`, which is `root`. |

**DSL example:**
```kotlin
ShortNavigationBar(selectedItemId = "home") {
    addItem(id = "home", icon = icon("home"), label = "Home")
    addItem(id = "search", icon = icon("search"), label = "Search", badgeText = "")
    addItem(id = "library", icon = icon("video_library"), label = "Library", badgeText = "3")
}
```

**Triggers fired:** `OnNavigationBarItemClickEventTrigger` — when an item is tapped, carrying that item's `ShortNavigationBarItem.id`.

**Notes:** every field below is optional and, when `null`, keeps the Compose default. `containerColor` and `contentColor` color the bar, `containerInsets` are its own window insets, `arrangement` places the items (`Arrangement.EQUAL_WEIGHT` or `Arrangement.CENTERED`), `iconPosition` puts every icon above or before its label and `itemColors` is applied over the defaults of every item. an item's `enabled` `false` turns it off (it fires nothing and takes the disabled colors). Its `badgeText` draws a badge on the icon: `null` no badge, an empty string the small dot, any other value as the badge's text. Its `selectedIcon`, when set, is drawn instead of `icon` while the item is selected. tapping an item stores the new `selectedItemId` in the client, so the highlight moves without a server round trip. **Navigation-bound selection:** `addItem(...)` takes optional `screenId` and `navigatorId` (`root` when `null`) naming the screen it stands for. When at least one does, the highlighted item is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration and back navigation without a server round trip; while the top screen belongs to no item the item of the nearest screen below it in the stack stays highlighted and `selectedItemId` applies when no screen of the stack belongs to one. Without any `screenId` the selection works as before. Example: `addItem(id = "home", icon = icon("home"), label = "Home", screenId = "home")`.

### `WideNavigationRail`

Renders a Material 3 (expressive, experimental) `WideNavigationRail` that is either collapsed to a narrow rail or
expanded to a wide one, with one `WideNavigationRailItem` per entry in `items`. An item is selected when its
`WideNavigationRailItem.id` equals `selectedItemId`; the selected item's icon is drawn filled.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `items` | `List<WideNavigationRailItem>` | `required` | Declares the entries with `addItem`. |
| `selectedItemId` | `String` | `required` | Id of the selected item. A tap on an item moves it in the client and fires `onNavigationRailItemClick`. |
| `expanded` | `Boolean?` | `null` | `true` shows the wide rail, `false` or `null` the collapsed one. |
| `header` | `TileSchema?` | `null` | Declares the tile drawn above the items. Defaults to none. Only the last tile of the block is used. |
| `shape` | `ShapeSchema?` | `null` | Shape of the rail. Defaults to the Compose default. |
| `colors` | `WideNavigationRailColorsSchema?` | `null` | Rail colors, built with `wideNavigationRailColors`. Defaults to the Compose colors. Its `modal…` colors paint nothing here: they are for a modal rail, which this tile is not. |
| `itemColors` | `NavigationItemColorsSchema?` | `null` | Color overrides for every item, built with `navigationItemColors`. Defaults to none. |
| `containerInsets` | `WindowInsetsSchema?` | `null` | The component's own window insets. Defaults to the Compose default. |
| `arrangement` | `ArrangementSchema.Vertical?` | `null` | Vertical placement of the items. Defaults to the Compose default. |
| `contentPadding` | `PaddingSchema?` | `null` | Padding around the items. Defaults to the Compose default. |
| `iconPosition` | `NavigationItemIconPositionSchema?` | `null` | Icon above or before the label; use `navigationItemIconPositionTop()` or `navigationItemIconPositionStart()`. Defaults to the Compose default. |

**Item parameters** (declared inside `items`):

| Parameter | What it's for |
|---|---|
| `id` | Identifier matched against `selectedItemId` and carried by `onNavigationRailItemClick` when tapped. |
| `icon` | Icon of the item, drawn filled when selected and outlined otherwise. |
| `label` | Text next to the icon. Defaults to none (icon only). |
| `enabled` | `false` turns the item off. Defaults to `null`, which is `true`. |
| `badgeText` | Badge on the icon: `null` none, an empty string the small dot, any other value as the badge's text. |
| `selectedIcon` | Icon drawn instead of `icon` while selected. Defaults to `null`, which draws `icon` filled. |
| `screenId` | Screen the item stands for; selected while it is on top of `navigatorId`'s back stack. Defaults to `null`. |
| `navigatorId` | Navigator compared with `screenId`. Defaults to `null`, which is `root`. |

**DSL example:**
```kotlin
WideNavigationRail(selectedItemId = "home", style = { size(width = wrapHorizontally(), height = fixedVertically(320)) }) {
    addItem(id = "home", icon = icon("home"), label = "Home")
    addItem(id = "search", icon = icon("search"), label = "Search", badgeText = "")
    addItem(id = "library", icon = icon("video_library"), label = "Library", badgeText = "3")
}
```

**Triggers fired:** `OnNavigationRailItemClickEventTrigger` — when an item is tapped, carrying that item's `WideNavigationRailItem.id`.

**Notes:** `expanded` `true` shows the wide rail with labels beside the icons, `false` or `null` the collapsed one. The rail does not expand by itself: the server (or an event) changes `expanded`. `iconPosition`, when `null`, is the Compose default for the current expansion. `header` is an optional tile drawn above the items, `shape`, `colors` (the rail), `itemColors` (every item), `containerInsets`, `arrangement` (vertical placement of the items) and `contentPadding` each keep the Compose default when `null`. same fields and rules as the items of `ShortNavigationBar`. **Navigation-bound selection:** `addItem(...)` takes optional `screenId` and `navigatorId` (`root` when `null`) naming the screen it stands for. When at least one does, the highlighted item is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration and back navigation without a server round trip; while the top screen belongs to no item the item of the nearest screen below it in the stack stays highlighted and `selectedItemId` applies when no screen of the stack belongs to one. Without any `screenId` the selection works as before. Example: `addItem(id = "home", icon = icon("home"), label = "Home", screenId = "home")`.

## Progress

### `CircularProgressIndicator`

Renders a Material 3 `CircularProgressIndicator`. `null` progress → indeterminate spinner; a value → determinate arc (`0f` empty, `1f` complete).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `progress` | `Float?` | `null` (indeterminate) | Determinate fraction, `0f`–`1f`. |
| `color` | `ColorSchema?` | `null` | Color of the moving part. |
| `trackColor` | `ColorSchema?` | `null` | Color of the track behind it; its default differs for the determinate and indeterminate forms. |
| `strokeWidth` | `Int?` | `null` | Thickness of the ring, dp. |
| `strokeCap` | `StrokeCapSchema?` | `null` | `strokeCapButt()`, `strokeCapRound()` or `strokeCapSquare()`: how the ends of the stroke are drawn; the default differs by form. |

**DSL example:**
```kotlin
CircularProgressIndicator(progress = 0.6f)
```

**Triggers fired:** none — not clickable.

**Notes:** `style` defaults to a **fixed 48×48dp** size (the only progress tile with a non-trivial style default, since a circle has no intrinsic content to wrap). Drive a determinate indicator over time by pushing new `progress` values via `UpdateTiles`.

### `LinearProgressIndicator`

Renders a Material 3 `LinearProgressIndicator`. Same `progress` semantics as `CircularProgressIndicator`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `progress` | `Float?` | `null` (indeterminate) | Determinate fraction, `0f`–`1f`. |
| `color` | `ColorSchema?` | `null` | Color of the moving part. |
| `trackColor` | `ColorSchema?` | `null` | Color of the track behind it. |
| `strokeCap` | `StrokeCapSchema?` | `null` | `strokeCapButt()`, `strokeCapRound()` or `strokeCapSquare()`: how the ends of the stroke are drawn; rounded by default. |

**DSL example:**
```kotlin
LinearProgressIndicator(progress = null, style = { size(width = fillHorizontally(), height = fixedVertically(4)) })
```

**Triggers fired:** none — not clickable.

**Notes:** unlike `CircularProgressIndicator`, `style` uses the plain framework default (fill/wrap) — it can stretch horizontally on its own since it's a bar, not a circle.

### `LoadingIndicator`

Renders a Material 3 (expressive, experimental) `LoadingIndicator`: a shape that morphs while it loads. When
`progress` is `null` it is indeterminate (keeps morphing); when set, it is determinate and shows that fraction,
where `0f` is empty and `1f` is complete.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `progress` | `Float?` | `null` | Fraction from `0f` to `1f` for the determinate form. Defaults to `null`, which is indeterminate. |
| `color` | `ColorSchema?` | `null` | Indicator color. Defaults to the Compose default. |

**DSL example:**
```kotlin
LoadingIndicator()
```

**Triggers fired:** none. The tile emits no trigger and is not clickable.

**Notes:** `color` is the indicator color; left `null` it keeps the Compose default. The morphing polygons are not serializable and keep the Compose defaults of the form in use. drive a determinate indicator by pushing new `progress` values with `UpdateTiles`.

### `ContainedLoadingIndicator`

Renders a Material 3 (expressive, experimental) `ContainedLoadingIndicator`: the `LoadingIndicator` drawn on a
container. When `progress` is `null` it is indeterminate; when set, it is determinate and shows that fraction.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `progress` | `Float?` | `null` | Fraction from `0f` to `1f` for the determinate form. Defaults to `null`, which is indeterminate. |
| `containerColor` | `ColorSchema?` | `null` | Container color. Defaults to the Compose default. |
| `indicatorColor` | `ColorSchema?` | `null` | Indicator color. Defaults to the Compose default. |
| `containerShape` | `ShapeSchema?` | `null` | Container shape. Defaults to the Compose default. |

**DSL example:**
```kotlin
ContainedLoadingIndicator()
```

**Triggers fired:** none. The tile emits no trigger and is not clickable.

**Notes:** `containerColor` and `indicatorColor` are the container and the indicator colors and `containerShape` the shape of the container; each left `null` keeps the Compose default. The morphing polygons are not serializable and keep the Compose defaults of the form in use.

### `CircularWavyProgressIndicator`

Renders a Material 3 (expressive, experimental) `CircularWavyProgressIndicator`. When `progress` is `null` the
indicator is indeterminate; when set, it is determinate and shows that fraction.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `progress` | `Float?` | `null` | Fraction from `0f` to `1f` for the determinate form. Defaults to `null`, which is indeterminate. |
| `color` | `ColorSchema?` | `null` | Wave color. Defaults to the Compose default. |
| `trackColor` | `ColorSchema?` | `null` | Track color. Defaults to the Compose default. |
| `strokeWidth` | `Int?` | `null` | Wave thickness in dp. Defaults to the Compose default. |
| `trackStrokeWidth` | `Int?` | `null` | Track thickness in dp. Defaults to the Compose default. |
| `gapSize` | `Int?` | `null` | Gap between the wave and the track in dp. Defaults to the Compose default. |
| `amplitude` | `Float?` | `null` | Wave height from `0f` to `1f`, constant over the progress. Defaults to the Compose default, which flattens the wave near the ends of a determinate indicator. |
| `wavelength` | `Int?` | `null` | Length of one wave in dp. Defaults to the Compose default. |
| `waveSpeed` | `Int?` | `null` | Wave speed in dp per second; `0` stands still. Defaults to `wavelength`. |

**DSL example:**
```kotlin
CircularWavyProgressIndicator()
```

**Triggers fired:** none. The tile emits no trigger and is not clickable.

**Notes:** `color` is the wave and `trackColor` the track; `strokeWidth` and `trackStrokeWidth` are the thickness of each. Widths, `gapSize`, `wavelength` and `waveSpeed` are in dp. `amplitude` is the wave height from `0f` to `1f`, constant over the progress; left `null` it keeps the Compose default, which fades the wave near the ends of a determinate indicator. `waveSpeed` defaults to `wavelength`, one wavelength per second. Every value left `null` keeps the Compose default.

### `LinearWavyProgressIndicator`

Renders a Material 3 (expressive, experimental) `LinearWavyProgressIndicator`. When `progress` is `null` the
indicator is indeterminate; when set, it is determinate and shows that fraction.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `progress` | `Float?` | `null` | Fraction from `0f` to `1f` for the determinate form. Defaults to `null`, which is indeterminate. |
| `color` | `ColorSchema?` | `null` | Wave color. Defaults to the Compose default. |
| `trackColor` | `ColorSchema?` | `null` | Track color. Defaults to the Compose default. |
| `strokeWidth` | `Int?` | `null` | Wave thickness in dp. Defaults to the Compose default. |
| `trackStrokeWidth` | `Int?` | `null` | Track thickness in dp. Defaults to the Compose default. |
| `gapSize` | `Int?` | `null` | Gap between the wave and the track in dp. Defaults to the Compose default. |
| `amplitude` | `Float?` | `null` | Wave height from `0f` to `1f`, constant over the progress. Defaults to the Compose default, which flattens the wave near the ends of a determinate indicator. |
| `wavelength` | `Int?` | `null` | Length of one wave in dp. Defaults to the Compose default. |
| `waveSpeed` | `Int?` | `null` | Wave speed in dp per second; `0` stands still. Defaults to `wavelength`. |
| `stopSize` | `Int?` | `null` | Size in dp of the dot at the end of the determinate track. Defaults to the Compose default. |

**DSL example:**
```kotlin
LinearWavyProgressIndicator(style = { size(width = fillHorizontally(), height = wrapVertically()) })
```

**Triggers fired:** none. The tile emits no trigger and is not clickable.

**Notes:** `color` is the wave and `trackColor` the track; `strokeWidth` and `trackStrokeWidth` are the thickness of each; `stopSize` is the size of the dot at the end of the track and only applies to the determinate form. Widths, `gapSize`, `wavelength` and `waveSpeed` are in dp. `amplitude` is the wave height from `0f` to `1f`, constant over the progress; left `null` it keeps the Compose default, which fades the wave near the ends of a determinate indicator. `waveSpeed` defaults to `wavelength`, one wavelength per second. Every value left `null` keeps the Compose default.

## Dividers

### `HorizontalDivider`

Renders a Material 3 `HorizontalDivider`: a horizontal line as wide as the space its parent gives it and `thickness` dp tall.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `thickness` | `Int?` | `null` (1dp) | Line thickness in dp; `0` draws no line. |
| `color` | `ColorSchema?` | `null` (the Material 3 divider color) | Line color. |

**DSL example:**
```kotlin
HorizontalDivider(thickness = 2, color = color(themeColorPrimary()), style = { margin(start = 16, end = 16) })
```

**Triggers fired:** none — not clickable.

**Notes:** the line spans the width its parent gives it; a `style` margin insets it. A `Spacer` has no tile: an empty `Box` with `size(...)` or a weight does the same job.

### `VerticalDivider`

Renders a Material 3 `VerticalDivider`: a vertical line as tall as the space its parent gives it and `thickness` dp wide. Same parameters, defaults and behavior as `HorizontalDivider`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `thickness` | `Int?` | `null` (1dp) | Line thickness in dp; `0` draws no line. |
| `color` | `ColorSchema?` | `null` (the Material 3 divider color) | Line color. |

**DSL example:**
```kotlin
Row(style = { size(width = wrapHorizontally(), height = fixedVertically(48)) }) {
    SimpleText(text = "Left")
    VerticalDivider()
    SimpleText(text = "Right")
}
```

**Triggers fired:** none — not clickable.

**Notes:** it needs a parent of bounded height, such as a `Row` with a fixed height, to have a length.

## Lists

### `ListItem`

Renders a Material 3 `ListItem`: a list row with a headline and optional overline, supporting, leading and trailing parts, each a tile. The leading tile is at the start, the trailing tile at the end, and overline, headline and supporting are stacked between them; text with no style of its own in a slot takes the Material 3 style and color of that slot. A slot left out takes no space, and the slot tiles are child tiles of the row (found by id, updatable, returned when the row is read back).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `headline` | `TileSchema` | required | The main content. In the DSL, the trailing block; the last tile it adds is used. |
| `overline` | `TileSchema?` | `null` | Content above the headline. Only the last tile of the block is used. |
| `supporting` | `TileSchema?` | `null` | Content below the headline. Only the last tile of the block is used. |
| `leading` | `TileSchema?` | `null` | Content at the start of the row. Only the last tile of the block is used. |
| `trailing` | `TileSchema?` | `null` | Content at the end of the row. Only the last tile of the block is used. |
| `colors` | `ListItemColorsSchema?` | `null` | `listItemColors(...)`: container, content, leading, trailing, overline and supporting colors, each in its default, `disabled`, `selected` and `dragged` state, applied over the defaults of the form; a color left out keeps its default. |
| `tonalElevation` | `ElevationSchema?` | `null` | `elevation(...)` that tints the container. Stable form only. |
| `shadowElevation` | `ElevationSchema?` | `null` | `elevation(...)` of the shadow. Stable form only. |
| `elevation` | `ListItemElevationSchema?` | `null` | `listItemElevation(elevation, draggedElevation)`. Interactive forms only. |
| `shapes` | `ListItemShapesSchema?` | `null` | `listItemShapes(shape, selectedShape, pressedShape, focusedShape, hoveredShape, draggedShape)`. Interactive forms only. |
| `enabled` | `Boolean?` | `null` (`true`) | `false` stops an interactive row from reacting and from firing its triggers. Interactive forms only. |
| `selected` | `Boolean?` | `null` | Makes the row selectable and sets its selected state. |
| `checked` | `Boolean?` | `null` | Makes the row toggleable and sets its checked state; wins over `selected`. |
| `verticalAlignment` | `AlignmentSchema.Vertical?` | `null` | `alignVerticallyToTop()`, `alignVerticallyToCenter()` or `alignVerticallyToBottom()`; Compose centers a short row and tops a tall one by default. Interactive forms only. |
| `contentPadding` | `PaddingSchema?` | `null` | `paddingValues(...)` inside the row; defaults to the Material 3 list item padding. Interactive forms only. |
| `onLongClickLabel` | `String?` | `null` | Accessibility label of the long-press action. Interactive forms only. |

**DSL example:**
```kotlin
ListItem(
    events = { Navigate(trigger = EventTriggers.onClick(), destination = "details") },
    overline = { SimpleText(text = "ORDER #1234") },
    supporting = { SimpleText(text = "Delivered on Tuesday") },
    leading = { Icon(icon = icon("package_2")) },
    trailing = { SimpleText(text = "$24.90") }
) {
    SimpleText(text = "Headphones")
}
```

**Triggers fired:** `OnClick` (clickable or selectable row, only if declared), `OnLongPress` (interactive row, only if declared), `OnCheck`, `OnUncheck` and `OnCheckChanged` (toggleable row).

**Notes:** the form comes from what the tile declares. With no `OnClick` or `OnLongPress` event and neither `selected` nor `checked`, it is the stable `ListItem`; with one of those events it is clickable; `selected` makes it selectable; `checked` makes it toggleable and wins over `selected`. A toggleable row flips `checked` by itself on a tap, before its triggers fire, so their events see the new state and can change it back. With `checked` set, the tile exposes it under the key a data read asks for, so `GetData` and `EvaluateData` can read it; without it, it exposes nothing. **The interactive forms are experimental in Material 3 (`ExperimentalMaterial3ExpressiveApi`).** The fields marked "interactive forms only" are ignored by the stable form, and `tonalElevation` and `shadowElevation` by the interactive ones. Adding a click event to a row changes its form, which changes its paddings and shape. The `dragged` colors, elevation and shape matter only to a client that sets the dragged state, which nothing in Mosaic does.

### `SegmentedListItem`

Renders a Material 3 `SegmentedListItem`: a list row of a visually segmented group, with the same slots as `ListItem` and a required `shapes` that gives the row its own corners. Stack the rows in a `Column` spaced by the Material 3 segment gap (2dp) to build the group.

**Parameters:** the slots, `colors`, `elevation`, `enabled`, `selected`, `checked`, `verticalAlignment`, `contentPadding` and `onLongClickLabel` of `ListItem`, plus:

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `shapes` | `ListItemShapesSchema` | required | `listItemShapes(...)`; each shape left out keeps the Compose default. |

`colors` defaults to the segmented colors (`ListItemDefaults.segmentedColors()`), and there is no `tonalElevation` or `shadowElevation`.

**DSL example:**
```kotlin
Column(arrangement = arrangeVerticallySpacedBy(2)) {
    SegmentedListItem(shapes = listItemShapes(shape = roundedCornerShape(12))) { SimpleText(text = "Wi-Fi") }
    SegmentedListItem(shapes = listItemShapes(shape = roundedCornerShape(12))) { SimpleText(text = "Bluetooth") }
}
```

**Triggers fired:** same as `ListItem`.

**Notes:** it is selectable with `selected`, toggleable with `checked` (which wins) and clickable otherwise; a row that declares no event is a clickable one whose click does nothing, because the Compose overloads need one. With `checked` set, the tile exposes it under the key a data read asks for, so `GetData` and `EvaluateData` can read it; without it, it exposes nothing. **Experimental in Material 3 (`ExperimentalMaterial3ExpressiveApi`).**

## Feedback & overlays

### `Badge`

Renders a Material 3 `Badge`. Non-null `content` → pill-shaped badge with that text; `null` → small empty dot.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `content` | `String?` | `null` (dot form) | Text shown inside the badge. |
| `containerColor` | `ColorSchema?` | `null` | Color of the badge. |
| `contentColor` | `ColorSchema?` | `null` (follows `containerColor`) | Color of the badge's text. |

**DSL example:**
```kotlin
Box(alignment = alignToTopEnd()) {
    Icon(icon = icon("notifications"))
    Badge(content = "3")
}
```

**Triggers fired:** `OnClick` (tapped) and `OnLongPress` (long pressed), each only when the tile declares an event for it. A tile with neither renders with no click target; set a content description when a tile is made tappable.

**Notes:** a standalone badge, **not** a `BadgedBox` — it doesn't attach itself to a sibling automatically. Position it yourself, typically inside a `Box` aligned over the tile it decorates (as in the example above), or hand it to the `badge` slot of an `Icon` or an `IconButton`, which draws it at their top end.

### `Menu`

Renders an anchor (`tiles`) with a Material 3 `DropdownMenu` attached, listing one entry per `items`. Uses the theme's large shape, respects system bars, caps at 400dp tall (scrolls beyond that).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | tile block | required | The anchor — laid out with `Box` semantics, carries `style`/`visibility`. |
| `items` | `List<MenuItem>` (`id`, `label`, `leadingIcon?`, `trailingIcon?`, `enabled?`) — built via `addMenuItem(id, label, leadingIcon?, trailingIcon?, enabled?)` | required | Entries in the dropdown. |
| `expanded` | `Boolean` | `false` | Whether the menu is currently open. |
| `offsetX` | `Int?` | `null` | Horizontal offset of the dropdown from its anchor, dp. |
| `offsetY` | `Int?` | `null` | Vertical offset of the dropdown from its anchor, dp. |
| `focusable`, `dismissOnBackPress`, `dismissOnClickOutside` | `Boolean?` | `null` (`true`) | The popup properties, named as on `Popup`. With `dismissOnClickOutside = false` a tap outside no longer closes the menu; with `focusable = false` going back does not reach it, whatever `dismissOnBackPress` says. |
| `shape` | `ShapeSchema?` | `null` (large theme shape) | Shape of the dropdown, any shape helper. |
| `containerColor` | `ColorSchema?` | `null` | Color of the dropdown. |
| `tonalElevation`, `shadowElevation` | `ElevationSchema?` | `null` | `elevation(...)` of the dropdown. |
| `border` | `BorderStrokeSchema?` | `null` | `borderStroke(color, thickness)` along the dropdown's shape. |
| `colors` | `MenuItemColorsSchema?` | `null` | `menuItemColors(textColor, leadingIconColor, trailingIconColor, disabledTextColor, ...)` for every item; a color left out keeps its default. |
| `contentPadding` | `PaddingSchema?` | `null` | Padding inside every item, `paddingValues(...)`. |

**DSL example:**
```kotlin
Menu(
    id = "item_menu",
    expanded = false,
    items = {
        addMenuItem(
            id = "edit",
            label = "Edit",
            leadingIcon = icon("edit")
        )
        addMenuItem(
            id = "delete",
            label = "Delete",
            leadingIcon = icon("delete")
        )
    },
    events = { ToggleMenu(trigger = EventTriggers.onMenuItemClick("edit"), menuId = "item_menu") }
) {
    IconButton(
        icon = icon("more_vert"),
        events = { ToggleMenu(trigger = EventTriggers.onClick(), menuId = "item_menu") }
    )
}
```

**Triggers fired:** `OnMenuItemClick` — fired when an item is tapped, carrying that item's `id`.

**Notes:** an item with `enabled = false` fires no `OnMenuItemClick` and takes the disabled colors. Absent appearance fields keep the current look (large theme shape, 400dp maximum height), not the Compose menu defaults. dismissing by gesture (tap outside, back) closes the menu locally, no round trip needed. Opening the menu, or closing it programmatically (e.g. after acting on a selection), requires the `ToggleMenu` event pointed at this tile's `id` — it's a toggle, not separate open/close events. `style`/`visibility` apply only to the anchor; the dropdown itself is positioned by Material and unaffected by them.

### `Popup`

Renders an anchor (`tiles`) with a Compose `Popup` containing `popupTiles` floating over it, composed only while `expanded` is `true`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | tile block | required | The anchor. |
| `popupTiles` | tile block | required | Content of the floating popup — unstyled by default, see Notes. |
| `expanded` | `Boolean` | `false` | Whether the popup is currently shown. |
| `alignment` | `AlignmentSchema.TwoDimensional` | `alignToTopStart()` | Placement relative to the anchor's bounds — see behavior notes below. |
| `offsetX` | `Int` | `0` | Horizontal dp offset — meaning depends on `alignment` (see Notes). |
| `offsetY` | `Int` | `0` | Vertical dp offset — meaning depends on `alignment`. |
| `focusable` | `Boolean` | `false` | Whether the popup can take focus. With `true` the popup captures the tap that dismisses it, so a tap on the anchor only closes the popup; with `false` that tap also reaches the anchor, and a `TogglePopup` wired to it reopens the popup right after the dismissal closed it. |
| `dismissOnBackPress` | `Boolean` | `true` | Whether the back gesture dismisses it. It reaches only a `focusable` popup, so with the default `focusable = false` going back does not close it. |
| `dismissOnClickOutside` | `Boolean` | `true` | Whether tapping outside dismisses it. |

**DSL example:**
```kotlin
Popup(
    id = "info_popup",
    expanded = false,
    alignment = alignToBottomStart(),
    offsetY = 8,
    focusable = true,
    tiles = { IconButton(icon = icon("info"), events = { TogglePopup(trigger = EventTriggers.onClick(), popupId = "info_popup") }) },
    popupTiles = { Card { SimpleText(text = "More information here") } }
)
```

**Triggers fired:** none. `events` declared on this tile are never fired — wire events on the anchor and popup tiles instead.

**Notes:** the meaning of `offsetX`/`offsetY` is not uniform across `alignment` values: `Top*`/`Bottom*` alignments put the popup fully above/below the anchor with `offsetY` as the gap; `CenterStart`/`CenterEnd` put it fully to the side with `offsetX` as the gap (mirrored in RTL); corner alignments flush-align the matching edges, with `offsetX` as a plain translation (mirrored in RTL too). The final position is always clamped to the window — a popup can never be pushed off screen. Dismissal by gesture sets `expanded` to `false` locally, no round trip; programmatic open/close is via `TogglePopup` pointed at this tile's `id`, typically wired to the anchor's click — set `focusable = true` so that a tap on the anchor while the popup is open closes it instead of reopening it. `popupTiles` renders completely unstyled — add a `Card` or a styled `Box` inside if you want a visible surface behind the content.

### `SearchBar`

Renders a search field — a `Surface` (extra-large shape, high surface-container color) wrapping a single-line text field. The keyboard's IME action is always "Search".

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `query` | `String` | `""` | Current search text. |
| `placeholder` | `String?` | `null` | Shown when `query` is empty. |
| `leadingIcon` | tile block? | `null` | **Any tile** in the leading slot (not just `IconSchema`). Only the last tile of the block is used. |
| `trailingIcon` | tile block? | `null` | **Any tile** in the trailing slot — cross-fades out for a built-in clear button once `query` has text, see Notes. Only the last tile of the block is used. |
| `clearIconStyle` | `Style` (`OUTLINED`/`ROUNDED`/`SHARP`) | `outlinedSearchBarClearIcon()` | Glyph style variant of the built-in `clear` icon shown once `query` has text. |
| `shape` | `ShapeSchema?` | `null` (extra-large theme shape) | Shape of the field's surface and of the dropdown. |
| `containerColor` | `ColorSchema?` | `null` | Color of the surface (default `surfaceContainerHigh`). |
| `contentColor` | `ColorSchema?` | `null` (follows `containerColor`) | Color of the typed text, the placeholder, the icons and the suggestions. `null` uses the color that goes with a theme `containerColor` (such as `onPrimary` on `primary`); on any other color the field keeps the theme's default text colors, so set it on a dark hex container. |
| `tonalElevation`, `shadowElevation` | `ElevationSchema?` | `null` | `elevation(...)` of the surface. |
| `border` | `BorderStrokeSchema?` | `null` | `borderStroke(color, thickness)` along the surface's shape. |
| `suggestions` | tile block? | `null` | Child tiles drawn in a docked dropdown right under the field, as wide as the field, while `expanded` is true. Findable by id and updatable with `UpdateTiles`. No suggestions never draws the dropdown. A suggestion reacts to a tap only if its tile fires a trigger: `SimpleText` fires none, so wrap it in a `Box` with an `onClick` event. |
| `expanded` | `Boolean?` | `null` (collapsed) | Whether the dropdown is open. Focusing the field expands it (when there are suggestions); a search, a tap outside or Back collapses it; the server can set it with `UpdateTiles`. |

**DSL example:**
```kotlin
SearchBar(
    id = "search",
    placeholder = "Search tiles…",
    clearIconStyle = roundedSearchBarClearIcon(),
    events = {
        TransformData(
            trigger = EventTriggers.onQueryChanged(),
            template = mapOf("filterChildrenByTerm" to "<||>"),
            events = { UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update(tileId = "results", updateData = incomingTileUpdateData()) }) }
        )
    }
)
```

**Triggers fired:** `OnQueryChanged` (every keystroke, new text as incoming data — clearing also fires it, with an empty string), `OnQueryCleared` (clear button pressed, fires right before `OnQueryChanged` above), `OnSearch` (IME "Search" pressed, current `query` as incoming data), `OnSearchBarExpand` and `OnSearchBarCollapse` (once each time the dropdown opens or closes, each only if an event for it is declared).

**Notes:** without `suggestions` the tile is only the input field; a full-screen expanded search bar is not supported. `leadingIcon`/`trailingIcon` accept **any tile**, not just an icon — the one exception among all icon-bearing fields across the tile catalog. The trailing slot is shared with a built-in clear button: while `query` is empty it shows `trailingIcon` (if set); as soon as there's text it cross-fades to `clear`, so a custom trailing icon and the clear button are never visible together. To show results in the page instead of `suggestions`, pair it with a `LazyColumn`/`Column`'s `filterChildrenByTerm`, as in the example.

### `DockedSearchBar`

Renders a native Material 3 `DockedSearchBar`: a search input that, when `expanded`, drops its `suggestions` in a panel docked right under it. It is a separate tile from `SearchBar`, which is Mosaic's own search field; this one is Compose's component with its input field, divider and expand animation.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `query` | `String` | `""` | Text in the input. Defaults to empty; typing keeps it in the client. |
| `placeholder` | `String?` | `null` | Text shown while the query is empty. Defaults to none. |
| `leadingIcon` | `TileSchema?` | `null` | Declares the tile drawn in the leading slot. Defaults to none. Only the last tile of the block is used. |
| `trailingIcon` | `TileSchema?` | `null` | Declares the tile drawn in the trailing slot while the query is empty. Defaults to none. Only the last tile of the block is used. |
| `clearIconStyle` | `SearchBarTileSchema.Style` | `SearchBarTileSchema.Style.OUTLINED` | Glyph style of the clear button; see `outlinedSearchBarClearIcon`. Defaults to outlined. |
| `containerColor` | `ColorSchema?` | `null` | Container color. Defaults to the Compose default. |
| `dividerColor` | `ColorSchema?` | `null` | Divider color between input and panel. Defaults to the Compose default. |
| `tonalElevation` | `ElevationSchema?` | `null` | Tonal elevation. Defaults to the Compose default. |
| `shadowElevation` | `ElevationSchema?` | `null` | Shadow elevation. Defaults to the Compose default. |
| `suggestions` | `List<TileSchema>?` | `null` | Declares the tiles shown in the expanded panel. Defaults to none. A suggestion reacts to a tap only if its tile fires a trigger: `SimpleText` fires none, so wrap it in a `Box` with an `onClick` event. |
| `expanded` | `Boolean?` | `null` | Whether the panel is open. Defaults to `null`, which is `false`. |
| `enabled` | `Boolean?` | `null` | `false` disables the input and its clear button. Defaults to `null`, which is `true`. |
| `shape` | `ShapeSchema?` | `null` | Shape of the bar and its panel. Defaults to `SearchBarDefaults.dockedShape`. |

**DSL example:**
```kotlin
DockedSearchBar(
    query = "",
    placeholder = "Search fruit",
    leadingIcon = { Icon(icon = icon("search")) },
    style = { size(width = fillHorizontally(), height = fixedVertically(300)) },
    suggestions = {
        SimpleText(text = "Apple")
        SimpleText(text = "Banana")
    }
)
```

**Triggers fired:** `OnQueryChangedEventTrigger` — on every keystroke, with the new text as the incoming data; pressing clear also fires it, with an empty string. `OnQueryClearedEventTrigger` — when the clear button is pressed, right before the query-changed trigger above. `OnSearchEventTrigger` — when the IME "Search" action is pressed, with the current `query` as the incoming data. It also collapses the panel. `OnSearchBarExpandEventTrigger` and `OnSearchBarCollapseEventTrigger` — once each time the search bar expands or collapses, only if an event for it is declared.

**Notes:** typing dispatches a local event that updates the holder, so the text survives without a round trip to the server; the clear button (shown once `query` has text, drawn in the `clearIconStyle` glyph style) empties it. `leadingIcon` is an arbitrary tile in the leading slot; the trailing slot shows `trailingIcon` while `query` is empty and the clear button once it has text. `containerColor` and `dividerColor` are the two colors of Compose's `SearchBarColors`, `tonalElevation` and `shadowElevation` its elevations, and `enabled` `false` disables the input and its clear button (`true` when `null`); each left `null` keeps the Compose default. `suggestions` is the block of child tiles shown in the expanded panel; the server sets `expanded` with `UpdateTiles` and the holder keeps the state, so expanding and collapsing by gesture needs no round trip. The suggestion tiles can be found by their ids and updated with `UpdateTiles`. `shape` is the shape of the docked bar and its panel; `null` keeps `SearchBarDefaults.dockedShape`.

### `ExpandedFullScreenSearchBar`

Renders a native Material 3 search bar that takes over the screen when expanded: a collapsed `SearchBar` with its input and, when `expanded`, an `ExpandedFullScreenSearchBar` surface showing the `suggestions` over the whole screen. It is a separate tile from `SearchBar` (Mosaic's own field) and from `DockedSearchBar`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `query` | `String` | `""` | Text in the input. Defaults to empty; typing keeps it in the client. |
| `placeholder` | `String?` | `null` | Text shown while the query is empty. Defaults to none. |
| `leadingIcon` | `TileSchema?` | `null` | Declares the tile drawn in the leading slot. Defaults to none. Only the last tile of the block is used. |
| `trailingIcon` | `TileSchema?` | `null` | Declares the tile drawn in the trailing slot while the query is empty. Defaults to none. Only the last tile of the block is used. |
| `clearIconStyle` | `SearchBarTileSchema.Style` | `SearchBarTileSchema.Style.OUTLINED` | Glyph style of the clear button; see `outlinedSearchBarClearIcon`. Defaults to outlined. |
| `containerColor` | `ColorSchema?` | `null` | Container color. Defaults to the Compose default. |
| `dividerColor` | `ColorSchema?` | `null` | Divider color between input and panel. Defaults to the Compose default. |
| `tonalElevation` | `ElevationSchema?` | `null` | Tonal elevation. Defaults to the Compose default. |
| `shadowElevation` | `ElevationSchema?` | `null` | Shadow elevation. Defaults to the Compose default. |
| `suggestions` | `List<TileSchema>?` | `null` | Declares the tiles shown in the expanded panel. Defaults to none. A suggestion reacts to a tap only if its tile fires a trigger: `SimpleText` fires none, so wrap it in a `Box` with an `onClick` event. |
| `expanded` | `Boolean?` | `null` | Whether the panel is open. Defaults to `null`, which is `false`. |
| `enabled` | `Boolean?` | `null` | `false` disables the input and its clear button. Defaults to `null`, which is `true`. |
| `collapsedShape` | `ShapeSchema?` | `null` | Shape of the collapsed bar. Defaults to `SearchBarDefaults.inputFieldShape`. |
| `dismissOnBackPress` | `Boolean?` | `null` | `false` keeps the expanded surface on Back and on the Escape key. Defaults to `null`, which is `true`. |
| `dismissOnClickOutside` | `Boolean?` | `null` | Passed to the dialog, but it changes nothing: the expanded surface covers the screen, so no tap is outside it. Defaults to `null`, which is `true`. |

**DSL example:**
```kotlin
ExpandedFullScreenSearchBar(
    query = "",
    placeholder = "Search fruit",
    leadingIcon = { Icon(icon = icon("search")) },
    style = { size(width = fillHorizontally(), height = fixedVertically(300)) },
    suggestions = {
        SimpleText(text = "Apple")
        SimpleText(text = "Banana")
    }
)
```

**Triggers fired:** `OnQueryChangedEventTrigger` — on every keystroke, with the new text as the incoming data; pressing clear also fires it, with an empty string. `OnQueryClearedEventTrigger` — when the clear button is pressed, right before the query-changed trigger above. `OnSearchEventTrigger` — when the IME "Search" action is pressed, with the current `query` as the incoming data. The surface stays open: set `expanded` to `false` to close it. `OnSearchBarExpandEventTrigger` and `OnSearchBarCollapseEventTrigger` — once each time the search bar expands or collapses, only if an event for it is declared.

**Notes:** typing dispatches a local event that updates the holder, so the text survives without a round trip to the server; the clear button (shown once `query` has text, drawn in the `clearIconStyle` glyph style) empties it. `leadingIcon` is an arbitrary tile in the leading slot; the trailing slot shows `trailingIcon` while `query` is empty and the clear button once it has text. `containerColor` and `dividerColor` are the two colors of Compose's `SearchBarColors`, `tonalElevation` and `shadowElevation` its elevations, and `enabled` `false` disables the input and its clear button (`true` when `null`); each left `null` keeps the Compose default. `suggestions` is the block of child tiles shown in the expanded panel; the server sets `expanded` with `UpdateTiles` and the holder keeps the state, so expanding and collapsing by gesture needs no round trip. The suggestion tiles can be found by their ids and updated with `UpdateTiles`. `collapsedShape` is the shape of the bar while collapsed (`SearchBarDefaults.inputFieldShape` when `null`); `dismissOnBackPress` and `dismissOnClickOutside` are the matching `DialogProperties` of the expanded surface (`true` when `null`); `dismissOnBackPress` also covers the Escape key on the field, and `dismissOnClickOutside` changes nothing, as the surface covers the screen.

### `SystemBroadcastListener`

Renders `tiles` and, while they're on screen, subscribes to the app-wide system broadcast channel — every broadcast received becomes a trigger.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | tile block | required | Children, hosted in a `Box`. |

**DSL example:**
```kotlin
SystemBroadcastListener(events = { RefreshScreen(trigger = EventTriggers.onSystemBroadcast("push_received")) }) {
    Column { /* screen content */ }
}
```

**Triggers fired:** `OnSystemBroadcast` — fired per broadcast received, carrying the broadcast's own id (so events can be wired per broadcast) with the payload as incoming data.

**Notes:** this is how host-app signals (push notifications, connectivity changes, anything the app publishes on the system broadcast channel — see the `mosaic-client` skill's explicit-mechanisms table) drive server-declared event flows. The subscription lives only as long as the tile is composed — off screen, broadcasts aren't observed. Multiple instances across different screens each react independently to the same broadcast.

### `Tooltip`

Wraps `tiles` in a Material 3 `TooltipBox` showing a `PlainTooltip` with `text`. Driven entirely by the platform's own gestures (long press on touch, hover on pointer) — the server never opens or observes it.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tiles` | tile block | required | The anchor content. |
| `text` | `String` | required | Tooltip text. |
| `position` | `Position` (`ABOVE`/`BELOW`/`LEFT`/`RIGHT`/`START`/`END`) | `tooltipPositionAbove()` | Where the tooltip appears relative to the anchor. |
| `spacing` | `Int?` | `null` (Material default) | Gap from the anchor, dp. |
| `showCaret` | `Boolean` | `false` | Whether to show the little pointer arrow. |
| `maxWidth` | `Int?` | `null` | Maximum tooltip width, dp. |
| `shape` | `ShapeSchema?` | `null` | Overrides the tooltip surface's shape. |
| `contentColor` | `ColorSchema?` | `null` | Overrides the tooltip text color. |
| `containerColor` | `ColorSchema?` | `null` | Overrides the tooltip surface color. |
| `tonalElevation` | `ElevationSchema?` | `null` (0dp) | Tonal elevation of the tooltip surface, `elevation(...)`. |
| `shadowElevation` | `ElevationSchema?` | `null` (0dp) | Shadow elevation of the tooltip surface, `elevation(...)`. |
| `focusable` | `Boolean?` | `null` (`false`) | `true` makes the tooltip consume touch while shown and move accessibility focus into it. Android only: Material ignores it on the other platforms. |
| `enableUserInput` | `Boolean?` | `null` (`true`) | `false` stops a long press, hover or keyboard focus on the anchor from showing the tooltip. |
| `hasAction` | `Boolean?` | `null` (`false`) | Tells Material the tooltip contains an action, which forces it focusable for assistive technology. Android only, like `focusable`. |

**DSL example:**
```kotlin
Tooltip(text = "Copies the invite link", position = tooltipPositionBelow()) {
    IconButton(icon = icon("content_copy"), enabled = true)
}
```

**Triggers fired:** `OnTooltipDismiss` — when the user taps outside the shown tooltip, which dismisses it, and only if an event for it is declared (a tooltip that goes away on its own, a moment after a long press or when the pointer leaves, does not fire it). Other `events` declared on this tile are never fired — wire events on the wrapped tiles.

**Notes:** `style`/`visibility` apply to the `TooltipBox` (the anchor), not to the tooltip surface — that's controlled by `shape`/`contentColor`/`containerColor` above. Only plain tooltips are supported, no rich variant with a title/actions.
