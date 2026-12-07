package dev.catbit.mosaic.server.builder.tile.builders.text

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.text.AutoSizeSchema
import dev.catbit.mosaic.core.data.schemas.text.FontFamilySchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.text.TextOverflowSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.BaselineShiftSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.ParagraphStyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.PlaceholderVerticalAlignSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.SpanStyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextIndentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextLinkStylesSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextSpan
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.text.boldFontWeight
import dev.catbit.mosaic.server.builder.text.italicFontStyle
import dev.catbit.mosaic.server.builder.text.lineThroughTextDecoration
import dev.catbit.mosaic.server.builder.text.underlineTextDecoration
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class RichTextTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val text: String,
    private val spans: List<TextSpan>?,
    private val color: ColorSchema?,
    private val typography: TypographySchema?,
    private val autoSize: AutoSizeSchema?,
    private val fontSize: Float?,
    private val fontStyle: FontStyleSchema?,
    private val fontWeight: FontWeightSchema?,
    private val fontFamily: FontFamilySchema?,
    private val letterSpacing: Float?,
    private val textDecoration: TextDecorationSchema?,
    private val textAlign: TextAlignSchema?,
    private val lineHeight: Float?,
    private val overflow: TextOverflowSchema?,
    private val softWrap: Boolean?,
    private val maxLines: Int?,
    private val minLines: Int?
) : TileSchemaBuilder<RichTextTileSchema>() {

    override fun build(): RichTextTileSchema {
        spans.orEmpty().forEach { span ->
            require(span.start >= 0 && span.end > span.start && span.end <= text.length) {
                "The span $span is out of bounds: it needs 0 <= start < end <= ${text.length} (the text length)"
            }
        }
        val icons = spans.orEmpty().filterIsInstance<TextSpan.InlineIcon>().sortedBy { it.start }
        icons.zipWithNext().forEach { (first, second) ->
            require(second.start >= first.end) { "The inline icon spans $first and $second overlap" }
        }
        return RichTextTileSchema(
            id = id,
            events = EventSchemaBuilderScope().apply(events).build(),
            style = StyleSchemaBuilderScope().apply(style).buildStyle(),
            searchableTerms = searchableTerms?.toImmutableList(),
            visibility = visibility,
            text = text,
            spans = spans?.takeIf { it.isNotEmpty() }?.toImmutableList(),
            color = color,
            typography = typography,
            autoSize = autoSize,
            fontSize = fontSize,
            fontStyle = fontStyle,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing,
            textDecoration = textDecoration,
            textAlign = textAlign,
            lineHeight = lineHeight,
            overflow = overflow,
            softWrap = softWrap,
            maxLines = maxLines,
            minLines = minLines
        )
    }
}

/**
 * Collects the pieces of a [RichText] built with [RichTextBuilderScope]: it appends text, and every styled,
 * linked or iconed piece records the range of characters it appended, so a screen author never counts
 * characters. A piece given as a block can hold other pieces, and an inner span wins over an outer one where
 * they overlap.
 */
class RichTextBuilderScope internal constructor() {

    private val text = StringBuilder()
    private val spans = mutableListOf<TextSpan>()

    internal fun builtText() = text.toString()

    internal fun builtSpans(): List<TextSpan> = spans.toList()

    /** Appends [text] with no span of its own. */
    fun append(text: String) {
        this.text.append(text)
    }

    /** Appends a line break, which ends the current paragraph. */
    fun newLine() = append("\n")

    private fun piece(text: String, span: (start: Int, end: Int) -> TextSpan) {
        piece({ append(text) }, span)
    }

    private fun piece(content: RichTextBuilderScope.() -> Unit, span: (start: Int, end: Int) -> TextSpan) {
        val start = this.text.length
        val index = spans.size
        content()
        val end = this.text.length
        require(end > start) { "A span needs at least one character of text" }
        spans.add(index, span(start, end))
    }

    /** Appends [text] styled with [style]. */
    fun styled(text: String, style: SpanStyleSchema) = piece(text) { start, end -> TextSpan.Style(start, end, style) }

    /** Styles everything [content] appends with [style]; [content] can hold other pieces. */
    fun styled(style: SpanStyleSchema, content: RichTextBuilderScope.() -> Unit) =
        piece(content) { start, end -> TextSpan.Style(start, end, style) }

    /** Appends [text] in bold. */
    fun bold(text: String) = styled(text, spanStyle(fontWeight = boldFontWeight()))

    /** Appends [text] in italic. */
    fun italic(text: String) = styled(text, spanStyle(fontStyle = italicFontStyle()))

    /** Appends [text] underlined. */
    fun underline(text: String) = styled(text, spanStyle(textDecoration = underlineTextDecoration()))

    /** Appends [text] struck through. */
    fun strikethrough(text: String) = styled(text, spanStyle(textDecoration = lineThroughTextDecoration()))

    /** Appends [text] raised and smaller, as an exponent. */
    fun superscript(text: String) = styled(text, spanStyle(baselineShift = superscriptBaselineShift()))

    /** Appends [text] lowered and smaller, as an index. */
    fun subscript(text: String) = styled(text, spanStyle(baselineShift = subscriptBaselineShift()))

    /** Appends [text] in [color]. */
    fun colored(text: String, color: ColorSchema) = styled(text, spanStyle(color = color))

    /** Appends [text] over a [background] color. */
    fun highlighted(text: String, background: ColorSchema) = styled(text, spanStyle(background = background))

    /** Appends [text] with a font [size], in sp. */
    fun sized(text: String, size: Float) = styled(text, spanStyle(fontSize = size))

    /** Appends [text] with the [typography] token as its base style. */
    fun typographic(text: String, typography: TypographySchema) = styled(text, spanStyle(typography = typography))

    /** Appends [text] as a paragraph formatted with [style]; end it with [newLine] to start the next one. */
    fun paragraph(text: String, style: ParagraphStyleSchema) = piece(text) { start, end -> TextSpan.Paragraph(start, end, style) }

    /** Formats everything [content] appends as paragraphs with [style]. */
    fun paragraph(style: ParagraphStyleSchema, content: RichTextBuilderScope.() -> Unit) =
        piece(content) { start, end -> TextSpan.Paragraph(start, end, style) }

    /** Appends [text] as a link that opens [url] in the platform, styled by [styles] in each state. */
    fun urlLink(text: String, url: String, styles: TextLinkStylesSchema? = null) =
        piece(text) { start, end -> TextSpan.Url(start, end, url, styles) }

    /** Makes everything [content] appends a link that opens [url] in the platform. */
    fun urlLink(url: String, styles: TextLinkStylesSchema? = null, content: RichTextBuilderScope.() -> Unit) =
        piece(content) { start, end -> TextSpan.Url(start, end, url, styles) }

    /** Appends [text] as a link that fires `OnTextLinkClick` with [tag], styled by [styles] in each state. */
    fun clickableLink(text: String, tag: String, styles: TextLinkStylesSchema? = null) =
        piece(text) { start, end -> TextSpan.Clickable(start, end, tag, styles) }

    /** Makes everything [content] appends a link that fires `OnTextLinkClick` with [tag]. */
    fun clickableLink(tag: String, styles: TextLinkStylesSchema? = null, content: RichTextBuilderScope.() -> Unit) =
        piece(content) { start, end -> TextSpan.Clickable(start, end, tag, styles) }

    /**
     * Appends an inline [icon] in place of [alternateText], the text assistive technology reads for it.
     *
     * @param icon The icon drawn inline.
     * @param alternateText What a screen reader says for the icon; also the characters the icon replaces. Required, non-empty.
     * @param width Width of the icon slot, in sp. Defaults to none (the icon's own size, or 24).
     * @param height Height of the icon slot, in sp. Defaults to none (the icon's own size, or 24).
     * @param verticalAlign How the icon sits against the text line, [aboveBaselineInlineIconAlign] and the other `…InlineIconAlign` helpers. Defaults to none (above the baseline).
     */
    fun icon(
        icon: IconSchema,
        alternateText: String,
        width: Float? = null,
        height: Float? = null,
        verticalAlign: PlaceholderVerticalAlignSchema? = null
    ) {
        require(alternateText.isNotEmpty()) { "An inline icon needs a non-empty alternate text" }
        piece(alternateText) { start, end -> TextSpan.InlineIcon(start, end, icon, width, height, verticalAlign) }
    }
}

/**
 * Renders a Compose `Text` of an `AnnotatedString`: [text] plus [spans], each of which styles, formats, links or
 * replaces a range of its characters (`0 <= start < end <= text.length`; a span out of bounds, or two inline
 * icons that overlap, fail when the tile is built). With no spans it renders like a `SimpleText`. Dispatches
 * `onClick` on a tap and `onLongPress` on a long press, only when an event for the trigger is declared, and
 * `onTextLinkClick(tag)` when a clickable link is activated. Use the other form of [RichText], with a builder
 * block, to avoid counting characters.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (`onClick`, `onLongPress`, `onTextLinkClick`).
 * @param style Layout/appearance modifiers (size, padding, background, etc). Defaults to wrapping its content.
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param text The characters the spans refer to.
 * @param spans The spans over [text]. Defaults to none.
 * @param color Text color. Defaults to none (uses the base style's).
 * @param typography Base text style (size, weight, line height, etc as a set). Defaults to none (uses the ambient default).
 * @param autoSize Auto-sizing behavior that shrinks or grows the text to fit its bounds. Defaults to none.
 * @param fontSize Font size override, in sp. Defaults to none (uses the base style's size).
 * @param fontStyle Font style override (e.g. italic). Defaults to none (uses the base style's).
 * @param fontWeight Font weight override. Defaults to none (uses the base style's).
 * @param fontFamily Font family override. Defaults to none (uses the base style's).
 * @param letterSpacing Letter spacing override, in sp. Defaults to none (uses the base style's).
 * @param textDecoration Text decoration override (e.g. underline). Defaults to none (uses the base style's).
 * @param textAlign Text alignment override. Defaults to none (uses the base style's).
 * @param lineHeight Line height override, in sp. Defaults to none (uses the base style's).
 * @param overflow How overflowing text is handled. Defaults to none (clip).
 * @param softWrap Whether the text wraps at the end of a line. Defaults to none (`true`).
 * @param maxLines Maximum number of lines. Defaults to none (unbounded).
 * @param minLines Minimum number of lines reserved. Defaults to none (`1`).
 */
fun TileSchemaBuilderScope.RichText(
    text: String,
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {
        size(
            width = wrapHorizontally(),
            height = wrapVertically()
        )
    },
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    spans: List<TextSpan>? = null,
    color: ColorSchema? = null,
    typography: TypographySchema? = null,
    autoSize: AutoSizeSchema? = null,
    fontSize: Float? = null,
    fontStyle: FontStyleSchema? = null,
    fontWeight: FontWeightSchema? = null,
    fontFamily: FontFamilySchema? = null,
    letterSpacing: Float? = null,
    textDecoration: TextDecorationSchema? = null,
    textAlign: TextAlignSchema? = null,
    lineHeight: Float? = null,
    overflow: TextOverflowSchema? = null,
    softWrap: Boolean? = null,
    maxLines: Int? = null,
    minLines: Int? = null
) {
    addBuilder(
        RichTextTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            text = text,
            spans = spans,
            color = color,
            typography = typography,
            autoSize = autoSize,
            fontSize = fontSize,
            fontStyle = fontStyle,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing,
            textDecoration = textDecoration,
            textAlign = textAlign,
            lineHeight = lineHeight,
            overflow = overflow,
            softWrap = softWrap,
            maxLines = maxLines,
            minLines = minLines
        )
    )
}

/**
 * The builder form of [RichText]: [content] appends the pieces of the text and the tile's `text` and `spans` are
 * what it appended, with every range computed (`append("Read the "); bold("terms")` gives the text
 * `Read the terms` and a bold span over characters 9 to 14). Everything else is as in the other form.
 *
 * @param content Appends the text and its styled, linked and iconed pieces.
 */
fun TileSchemaBuilderScope.RichText(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {
        size(
            width = wrapHorizontally(),
            height = wrapVertically()
        )
    },
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    color: ColorSchema? = null,
    typography: TypographySchema? = null,
    autoSize: AutoSizeSchema? = null,
    fontSize: Float? = null,
    fontStyle: FontStyleSchema? = null,
    fontWeight: FontWeightSchema? = null,
    fontFamily: FontFamilySchema? = null,
    letterSpacing: Float? = null,
    textDecoration: TextDecorationSchema? = null,
    textAlign: TextAlignSchema? = null,
    lineHeight: Float? = null,
    overflow: TextOverflowSchema? = null,
    softWrap: Boolean? = null,
    maxLines: Int? = null,
    minLines: Int? = null,
    content: RichTextBuilderScope.() -> Unit
) {
    val scope = RichTextBuilderScope().apply(content)
    RichText(
        text = scope.builtText(),
        id = id,
        events = events,
        style = style,
        visibility = visibility,
        searchableTerms = searchableTerms,
        spans = scope.builtSpans(),
        color = color,
        typography = typography,
        autoSize = autoSize,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines
    )
}

/**
 * Builds a [SpanStyleSchema], the style of a [TextSpan.Style] or of a link state. A property left `null` keeps the whole-text value.
 *
 * @param typography Base style of the span; every other property replaces one property of it.
 * @param color Text color.
 * @param background Background color behind the characters.
 * @param fontSize Font size, in sp.
 * @param fontStyle Font style.
 * @param fontWeight Font weight.
 * @param fontFamily Font family.
 * @param letterSpacing Letter spacing, in sp.
 * @param textDecoration Text decoration.
 * @param baselineShift [superscriptBaselineShift], [subscriptBaselineShift] or [customBaselineShift].
 */
fun spanStyle(
    typography: TypographySchema? = null,
    color: ColorSchema? = null,
    background: ColorSchema? = null,
    fontSize: Float? = null,
    fontStyle: FontStyleSchema? = null,
    fontWeight: FontWeightSchema? = null,
    fontFamily: FontFamilySchema? = null,
    letterSpacing: Float? = null,
    textDecoration: TextDecorationSchema? = null,
    baselineShift: BaselineShiftSchema? = null
) = SpanStyleSchema(
    typography = typography,
    color = color,
    background = background,
    fontSize = fontSize,
    fontStyle = fontStyle,
    fontWeight = fontWeight,
    fontFamily = fontFamily,
    letterSpacing = letterSpacing,
    textDecoration = textDecoration,
    baselineShift = baselineShift
)

/**
 * Builds a [ParagraphStyleSchema], the format of a [TextSpan.Paragraph]. A property left `null` keeps the whole-text value.
 *
 * @param textAlign Text alignment — [centerTextAlign], [startTextAlign] and the other `…TextAlign` helpers.
 * @param lineHeight Line height, in sp.
 * @param textIndent Indent of the first and the remaining lines, built with [textIndent].
 */
fun paragraphStyle(
    textAlign: TextAlignSchema? = null,
    lineHeight: Float? = null,
    textIndent: TextIndentSchema? = null
) = ParagraphStyleSchema(textAlign = textAlign, lineHeight = lineHeight, textIndent = textIndent)

/** Builds a [TextIndentSchema]: the indent of the [firstLine] and of the [restLine] lines of a paragraph, in sp. */
fun textIndent(firstLine: Float = 0f, restLine: Float = 0f) = TextIndentSchema(firstLine = firstLine, restLine = restLine)

/**
 * Builds a [TextLinkStylesSchema]: how a link looks in each state. A state left `null` keeps the link's normal style.
 *
 * @param style Normal state.
 * @param focusedStyle Focused state.
 * @param hoveredStyle Hovered state.
 * @param pressedStyle Pressed state.
 */
fun textLinkStyles(
    style: SpanStyleSchema? = null,
    focusedStyle: SpanStyleSchema? = null,
    hoveredStyle: SpanStyleSchema? = null,
    pressedStyle: SpanStyleSchema? = null
) = TextLinkStylesSchema(style = style, focusedStyle = focusedStyle, hoveredStyle = hoveredStyle, pressedStyle = pressedStyle)

/** Raises the span and shrinks it, as an exponent. */
fun superscriptBaselineShift() = BaselineShiftSchema.Superscript

/** Lowers the span and shrinks it, as an index. */
fun subscriptBaselineShift() = BaselineShiftSchema.Subscript

/** Shifts the span by [multiplier] of the font size: positive raises it, negative lowers it. */
fun customBaselineShift(multiplier: Float) = BaselineShiftSchema.Custom(multiplier)

/** Aligns the bottom of an inline icon to the text baseline. */
fun aboveBaselineInlineIconAlign() = PlaceholderVerticalAlignSchema.ABOVE_BASELINE

/** Aligns the top of an inline icon to the top of the line. */
fun topInlineIconAlign() = PlaceholderVerticalAlignSchema.TOP

/** Aligns the bottom of an inline icon to the bottom of the line. */
fun bottomInlineIconAlign() = PlaceholderVerticalAlignSchema.BOTTOM

/** Centers an inline icon vertically in the line. */
fun centerInlineIconAlign() = PlaceholderVerticalAlignSchema.CENTER

/** Aligns the top of an inline icon to the top of the text. */
fun textTopInlineIconAlign() = PlaceholderVerticalAlignSchema.TEXT_TOP

/** Aligns the bottom of an inline icon to the bottom of the text. */
fun textBottomInlineIconAlign() = PlaceholderVerticalAlignSchema.TEXT_BOTTOM

/** Centers an inline icon vertically against the text. */
fun textCenterInlineIconAlign() = PlaceholderVerticalAlignSchema.TEXT_CENTER
