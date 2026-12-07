# Design

## Context

See `proposal.md` for motivation and scope, and the archived `parity-foundations`, `parity-buttons` and `parity-chips` changes (and the active `parity-inputs`) for the schemas, resolvers and conventions this one reuses. Facts from the code:

- **Leaf tiles are not interactive.** `IconTileSchema`, `ImageTileSchema` and `BadgeTileSchema` declare `@Triggers([])`; `AsyncImageTileSchema` declares only its three load triggers. Their renderers call `Modifier.visible(isVisible()).styledWith(style)` and pass neither `onClick` nor `onLongClick`. `Modifier.styledWith(style, onClick, onLongClick)` already supports both, and `TileRenderingScope.onClick(events)` / `onLongPress(events)` (`TileRenderingScopeExtensions.kt`) return a callback only when the tile declares an event for the trigger, which is how every interactive tile avoids a click target nobody listens to.
- **`Icon`.** `IconTileRenderer` calls Mosaic's own `Icon(schema, modifier)`, which delegates to an `Icon(name, ..., contentDescription: String? = null)` overload that already takes the description; the schema variant does not forward one. `IconSchema` (name, color, size, style) is shared by buttons, chips and inputs and carries no description.
- **`Image`.** `ImageTileRenderer` resolves `resourceName` in `DrawableResourcesHolder` and renders nothing when it is unknown.
- **`AsyncImage`.** `AsyncImageTileRenderer` calls Coil's `AsyncImage` overload with `onLoading`, `onSuccess` and `onError` and fires the three load triggers. The Coil sources were not read, so the overload that also takes `placeholder: Painter?`, `error: Painter?`, `fallback: Painter?` (defaulting to `error`), `colorFilter` and `filterQuality` (default `DefaultFilterQuality`, low) is taken from the public Coil 3 API and checked by compiling.
- **`SimpleText`.** The renderer passes the whole-text fields (`color`, `fontSize`, `fontStyle`, `fontWeight`, `fontFamily`, `letterSpacing`, `textDecoration`, `textAlign`, `lineHeight`, `overflow`, `softWrap`, `maxLines`, `minLines`, `autoSize`) and `style = typography?.toTextStyle() ?: LocalTextStyle.current` to a `Text` with a `String`. `TextFieldTileSchema` (from `parity-inputs`) already repeats ten of these fields with the same names.
- **Triggers.** Triggers are `@Serializable` objects or data classes registered in `MosaicSerializer.defaultEventTriggerSerializers` and given a factory in `EventTriggers`; a data class trigger (`OnDropdownListItemSelected(id)`) carries an item's id, and `@Triggers(itemTriggers = [ItemTrigger(trigger, "listName")])` tells the generated registry which list holds the items.
- **New tile checklist.** Schema in `mosaic-core`, registration in `MosaicSerializer.defaultTileSerializers`, builder and DSL in `mosaic-server`, definition, renderer, holder and holder builder in `mosaic-client` registered in `MosaicModules.baseTilesDefinitions`, a catalog entry, skill entries, a showroom detail page registered in the manager and a card in `TilesScreenBuilder`, and a parity matrix entry.

## Goals / Non-Goals

**Goals:**
- Any leaf tile can be made tappable by declaring an event, with no change for tiles that declare none.
- `Image` and `AsyncImage` expose the color filter, filter quality and Coil painters, with the Compose or Coil default when absent.
- `RichText` can express the styling the roadmap asks for (typography, color, size, centering, superscript, subscript, icons, links, underline) and more of what `AnnotatedString` holds, as a list of spans over a string.

**Non-Goals:**
- Anything in the proposal's out-of-scope list.

## Decisions

### D1. New shared schemas, all in `tile.style`
No new package: `ColorFilterSchema`, `BlendModeSchema`, `FilterQualitySchema` and `PainterSchema` live next to the other appearance schemas.

| Schema | Shape |
|---|---|
| `BlendModeSchema` | enum, every `BlendMode`: `CLEAR`, `SRC`, `DST`, `SRC_OVER`, `DST_OVER`, `SRC_IN`, `DST_IN`, `SRC_OUT`, `DST_OUT`, `SRC_ATOP`, `DST_ATOP`, `XOR`, `PLUS`, `MODULATE`, `SCREEN`, `OVERLAY`, `DARKEN`, `LIGHTEN`, `COLOR_DODGE`, `COLOR_BURN`, `HARDLIGHT`, `SOFTLIGHT`, `DIFFERENCE`, `EXCLUSION`, `MULTIPLY`, `HUE`, `SATURATION`, `COLOR`, `LUMINOSITY` |
| `ColorFilterSchema` | sealed: `Tint(color: ColorSchema, blendMode: BlendModeSchema? = null)` (`null` is `SRC_IN`, Compose's default), `ColorMatrix(values: List<Float>)` (exactly 20, validated in `init`), `Lighting(multiply: ColorSchema, add: ColorSchema)` |
| `FilterQualitySchema` | enum `NONE`, `LOW`, `MEDIUM`, `HIGH` |
| `PainterSchema` | sealed: `Resource(resourceName: String)`, `Color(color: ColorSchema)` |

`ColorMatrix.values` is a `List<Float>` and not a `FloatArray` so the data class has structural equality.

### D2. Leaf interaction is the existing pattern, applied to four renderers and the new one
Each leaf schema adds `OnClickEventTrigger` and `OnLongPressEventTrigger` to `@Triggers`, with the KDoc updated, and each renderer changes `.styledWith(style)` to `.styledWith(style, onClick = onClick(events), onLongClick = onLongPress(events))`. Nothing changes for a tile with no events: both callbacks are `null`. The `Icon` renderer applies the modifier to the icon; `Badge` to the `Badge`. `AsyncImage` keeps its three load triggers. `IconTileSchema` gains `contentDescription: String? = null`, forwarded to the existing icon overload (`IconSchema` is not touched, so buttons and chips are unaffected; the `Icon(schema)` composable gains an optional `contentDescription` parameter).

### D3. Image and AsyncImage
`ImageTileSchema` gains `colorFilter: ColorFilterSchema? = null`. `AsyncImageTileSchema` gains `colorFilter`, `filterQuality: FilterQualitySchema? = null`, `placeholder`, `error` and `fallback: PainterSchema? = null`. The client adds resolvers in `extensions/`: `ColorFilterSchema.toColorFilter()` (a composable, because the colors resolve against the theme), `FilterQualitySchema.toFilterQuality()` and `PainterSchema.toPainter()` (composable, `null` when a resource is unknown, a `ColorPainter` for a color). The renderer passes `placeholder = placeholder?.toPainter()`, `error = error?.toPainter()`, `fallback = fallback?.toPainter() ?: error?.toPainter()` (Coil's own default). Coil uses the fallback only when the request data is `null`, so the renderer hands Coil `null` for an empty model (a blank URL, no bytes, a blank base64 string); without a fallback this is observably what an empty model did before (nothing drawn, the failure trigger fires), `colorFilter = colorFilter?.toColorFilter()`, `filterQuality = filterQuality?.toFilterQuality() ?: FilterQuality.Low` (Coil's default, written out because `DefaultFilterQuality` is not needed once the value is explicit).

### D4. `RichText` schema
`RichTextTileSchema` (serial name `RichText`, package `text`, next to `SimpleText`):

- Base fields `id`, `events`, `style`, `searchableTerms`, `visibility`.
- `text: String`, `spans: SerializableImmutableList<TextSpan>?` (`null` is none).
- The whole-text fields of `SimpleText`, with the same names, types and meaning: `color`, `typography`, `autoSize`, `fontSize`, `fontStyle`, `fontWeight`, `fontFamily`, `letterSpacing`, `textDecoration`, `textAlign`, `lineHeight`, `overflow`, `softWrap`, `maxLines`, `minLines`.

`TextSpan` is a sealed interface nested in the schema, every variant with `start` (inclusive) and `end` (exclusive) character indexes into `text`:

| Variant (`@SerialName`) | Extra fields | Compose |
|---|---|---|
| `Style` | `style: SpanStyleSchema` | `AnnotatedString.Range<SpanStyle>` |
| `Paragraph` | `style: ParagraphStyleSchema` | `AnnotatedString.Range<ParagraphStyle>` |
| `Url` | `url: String`, `styles: TextLinkStylesSchema? = null` | `LinkAnnotation.Url` |
| `Clickable` | `tag: String`, `styles: TextLinkStylesSchema? = null` | `LinkAnnotation.Clickable` |
| `InlineIcon` | `icon: IconSchema`, `verticalAlign: PlaceholderVerticalAlignSchema? = null`, `tag: String? = null` | `InlineTextContent` + `appendInlineContent` |

- `SpanStyleSchema`: `typography: TypographySchema?`, `color: ColorSchema?`, `background: ColorSchema?`, `fontSize: Float?`, `fontStyle`, `fontWeight`, `fontFamily`, `letterSpacing: Float?`, `textDecoration`, `baselineShift: BaselineShiftSchema?`. The typography token is the base (`toTextStyle().toSpanStyle()`) and each other property replaces one of it.
- `BaselineShiftSchema`: sealed `Superscript`, `Subscript`, `Custom(multiplier: Float)`.
- `ParagraphStyleSchema`: `textAlign: TextAlignSchema?`, `lineHeight: Float?`, `textIndent: TextIndentSchema?`; `TextIndentSchema(firstLine: Float = 0f, restLine: Float = 0f)` in sp.
- `TextLinkStylesSchema`: `style`, `focusedStyle`, `hoveredStyle`, `pressedStyle`, each `SpanStyleSchema?`, mirroring `TextLinkStyles`.
- `PlaceholderVerticalAlignSchema`: enum `ABOVE_BASELINE`, `TOP`, `BOTTOM`, `CENTER`, `TEXT_TOP`, `TEXT_BOTTOM`, `TEXT_CENTER`. An absent value keeps Compose's `PlaceholderVerticalAlign.AboveBaseline`.

The five variants keep the rich text in one list, as asked. `SpanStyleSchema`, `ParagraphStyleSchema`, `TextLinkStylesSchema`, `TextIndentSchema`, `BaselineShiftSchema` and `PlaceholderVerticalAlignSchema` are nested in `RichTextTileSchema`, as `TextFieldTileSchema` nests its `KeyboardOptions`, because nothing else uses them yet. `SpanStyle` and `ParagraphStyle` properties not listed stay `missing` in the matrix (proposal, out of scope).

### D5. The new trigger
`OnTextLinkClickEventTrigger(tag: String)` is a data class trigger with `@SerialName("OnTextLinkClick")`, registered in `defaultEventTriggerSerializers`, with the factory `EventTriggers.onTextLinkClick(tag)` and the KDoc entry that lists the triggers carrying data. `RichTextTileSchema` declares `@Triggers([OnClick, OnLongPress, OnTextLinkClick], itemTriggers = [ItemTrigger(OnTextLinkClickEventTrigger::class, "spans")])`: the item list is `spans`, and the item a link names is the `Clickable` span with that `tag`. A tag does not have to be unique: two links with one tag run the same events.

### D6. Server DSL
`mosaic-server` gets `RichTextTileSchemaBuilder` and two DSL forms on `TileSchemaBuilderScope`:

- `RichText(id, events, style, visibility, searchableTerms, text, spans, <whole-text fields>)` with a raw `text` and `spans: List<TextSpan>`.
- `RichText(id, ..., <whole-text fields>, content: RichTextBuilderScope.() -> Unit)`, where `RichTextBuilderScope` appends pieces and records the ranges: `append(text)`, `styled(text, style = spanStyle(...))` with shortcuts such as `bold(...)`, `italic(...)`, `underline(...)`, `superscript(...)`, `subscript(...)`, `colored(...)`, `urlLink(text, url, styles)`, `clickableLink(text, tag, styles)`, `icon(icon, alternateText = "�", width, height, verticalAlign)` and `paragraph(text, style = paragraphStyle(...))`. The builder keeps a running length, so each range is computed, and spans can be given to nested pieces by calling the shortcuts inside `styled`.

Both forms validate in `build()` with `require`: `0 <= start < end <= text.length`, and no two `InlineIcon` ranges overlap. The exact builder surface is shown at the start of the DSL task and agreed before it is coded (AGENTS.md rule 6).

### D7. Client: definition, holder, renderer
Files under `ui/sdui/implementations/tile/tiles/text/rich_text/`: `RichTextTileDefinition`, `RichTextTileHolder` (a leaf with `events`), `RichTextTileHolderBuilder`, `RichTextTileRenderer`, registered in `MosaicModules.baseTilesDefinitions`. The renderer:

1. Drops spans whose range is invalid (negative start, `end <= start`, `end > text.length`), and an `InlineIcon` that overlaps an earlier one.
2. Builds the `AnnotatedString` with `buildAnnotatedString`: Compose lays an inline icon out as a single character whatever the length of the range it replaces, so each `InlineIcon` range is appended as one placeholder character (`appendInlineContent(id)`) and every other span's start and end are moved by the characters the icon ranges before them gave up (a range that starts inside an icon moves to the icon, one that ends inside it moves past it). The alternate text, the substring the icon covered, becomes the content description of the icon, and an icon with a `tag` is clickable and calls `onTextLinkClick(tag)`; the other characters are appended as text; then `addStyle` for `Style` and `Paragraph` spans and `addLink` for `Url` and `Clickable` spans (a `LinkAnnotation.Clickable` with `linkInteractionListener = { triggerEvent(EventTriggers.onTextLinkClick(tag)) }`; a `LinkAnnotation.Url` keeps Compose's default listener, which opens the URL with `LocalUriHandler`).
3. Builds `inlineContent` with one `InlineTextContent(Placeholder(slot, slot, verticalAlign)) { Icon(schema) }` per icon span. The icon is drawn whole at the size of its own schema (24 when it has none), and the slot is a square of that same size, converted from dp to sp with the current density so the two always match; an icon larger than its slot would be cut by the line box, so the span carries no separate width or height.
4. Calls `Text(text = annotated, inlineContent = ..., <whole-text parameters as SimpleText>)` with the modifier of D2.

`SpanStyleSchema` resolves with a composable `resolve()` because typography and colors read the theme; the typography token is merged under the other properties.

### D8. Test strategy
Core: round trip of every schema and span, untouched tiles encode no new key, the twenty-value matrix check, older payloads. Server: builders and the `RichText` builder (computed ranges, validation errors). Client `jvmTest` with the existing harness: leaf interaction (a tap with an `OnClick` event fires it, a tile without events has no click action), `colorFilter` and painters by pixel sampling, `RichText` through the `TextLayoutResult` of the text node (`layoutInput.text` carries the `AnnotatedString`, so span styles, paragraph styles, links and inline content ids are asserted directly, and a link's listener is invoked to check the trigger and its tag). Coil loading is not run in tests: `placeholder` is asserted with a model that never completes, `error` and `fallback` with a model that fails.

### D9. Version
No bump: the framework stays `2.0.0`, which the whole parity roadmap ships as.

## Risks / Trade-offs

- **[The Coil overload was unverified]** The sources were not read. → Resolved in task 3.3: the overload with `placeholder`, `error`, `fallback`, `colorFilter` and `filterQuality` compiles with those names.
- **[Inline content and indexes]** `appendInlineContent` appends text, which would shift later indexes. → The alternate text is the substring the span covers, so the string is identical and every range stays valid; the test asserts the final text equals `text`.
- **[Largest schema surface so far]** Nine nested types and five span variants. → The group is split into schema, server, client and docs tasks, each with tests, and the DSL surface is agreed before it is written.
- **[`SpanStyle` leftovers]** `brush`, `shadow`, `textGeometricTransform` and the others are not carried. → They are listed `missing` in the matrix so the gap is visible and a later change can add them additively.
- **[Clickable leaves and accessibility]** A tappable `Image` needs a role and a description to be usable with a screen reader. → `contentDescription` already exists on `Image`, `AsyncImage` and now `Icon`; the KDoc says to set it when the tile is made tappable.

## Migration Plan

Additive, ships as part of `2.0.0`. No migration. Servers that do not use the new fields or the `RichText` tile are unaffected.
