package dev.catbit.mosaic.core.data.schemas.tile.tiles.text

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.ItemTrigger
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnLongPressEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnTextLinkClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.text.AutoSizeSchema
import dev.catbit.mosaic.core.data.schemas.text.FontFamilySchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.text.TextOverflowSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Compose `Text` of an `AnnotatedString`: the string [text] plus a list of [spans], each of which
 * styles, formats, links or replaces a range of its characters. A tile with no [spans] renders like a
 * `SimpleText` with the same text and whole-text fields.
 *
 * **Whole-text fields:** the same fields, with the same names, types and meaning, as `SimpleText`. [typography]
 * is the base `TextStyle` (the ambient `LocalTextStyle` when `null`) and [color], [autoSize], [fontSize] (sp),
 * [fontStyle], [fontWeight], [fontFamily], [letterSpacing] (sp), [textDecoration], [textAlign] and
 * [lineHeight] (sp) each replace one property of it. [overflow] defaults to clipping, [softWrap] to `true`,
 * [maxLines] to unbounded and [minLines] to `1`. A span overrides these over its own range.
 *
 * **Spans:** every [TextSpan] has a [TextSpan.start] (inclusive) and a [TextSpan.end] (exclusive), character
 * indexes into [text]; `0 <= start < end <= text.length`. The server DSL checks it when it builds the tile,
 * and a client ignores a span that breaks it.
 * - [TextSpan.Style] — a [SpanStyleSchema] over the range: typography token, color, background, font size,
 *   style, weight and family, letter spacing, text decoration and baseline shift (superscript, subscript or a
 *   custom multiplier).
 * - [TextSpan.Paragraph] — a [ParagraphStyleSchema] over the paragraphs the range touches: text alignment, line
 *   height and indent. As in Compose, a paragraph span is a paragraph of its own: it starts on a new line and
 *   ends the line where its range ends, so it needs no line break after it.
 * - [TextSpan.Url] — a link that opens [TextSpan.Url.url] in the platform when activated.
 * - [TextSpan.Clickable] — a link that carries a [TextSpan.Clickable.tag] and fires `OnTextLinkClick` with it
 *   when activated.
 * - [TextSpan.InlineIcon] — an icon drawn inline in place of the characters of its range (its alternate text,
 *   read by assistive technology), optionally tappable through a tag; two icon spans must not overlap.
 *
 * **Triggers dispatched:**
 * - `OnClickEventTrigger` — when tapped, only if an event for it is declared.
 * - `OnLongPressEventTrigger` — when long pressed, only if an event for it is declared.
 * - `OnTextLinkClickEventTrigger` — when a [TextSpan.Clickable] link is activated or a [TextSpan.InlineIcon] with a tag is tapped; the trigger carries the
 *   link's tag, so an event is wired to one tag (two links with one tag run the same events).
 *
 * **Test tags:** the tile carries its [id] as its `testTag`. A link or a tagged icon is a range of the text, not a
 * node of its own, so it has no tag; a test reaches it through the text it covers.
 *
 * A tile is interactive only when it declares an event for the matching trigger, so a tile with neither
 * `OnClick` nor `OnLongPress` has no click target of its own; its links are always active.
 *
 * **Notes:** the Compose `Text` `inlineContent` is carried by [TextSpan.InlineIcon]; `onTextLayout` is not
 * carried (a function with a non-serializable argument). `SpanStyle` and `ParagraphStyle` properties not
 * listed above (`brush`, `shadow`, `fontFeatureSettings`, `fontSynthesis`, `textGeometricTransform`,
 * `localeList`, `drawStyle`, `textDirection`, `lineBreak`, `hyphens`) are not carried.
 */
@Serializable
@SerialName("RichText")
@Immutable
@Triggers(
    [
        OnClickEventTrigger::class,
        OnLongPressEventTrigger::class,
        OnTextLinkClickEventTrigger::class,
    ],
    itemTriggers = [ItemTrigger(OnTextLinkClickEventTrigger::class, "spans")]
)
data class RichTextTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("text") val text: String,
    @SerialName("spans") val spans: SerializableImmutableList<TextSpan>? = null,
    @SerialName("color") val color: ColorSchema? = null,
    @SerialName("typography") val typography: TypographySchema? = null,
    @SerialName("autoSize") val autoSize: AutoSizeSchema? = null,
    @SerialName("fontSize") val fontSize: Float? = null,
    @SerialName("fontStyle") val fontStyle: FontStyleSchema? = null,
    @SerialName("fontWeight") val fontWeight: FontWeightSchema? = null,
    @SerialName("fontFamily") val fontFamily: FontFamilySchema? = null,
    @SerialName("letterSpacing") val letterSpacing: Float? = null,
    @SerialName("textDecoration") val textDecoration: TextDecorationSchema? = null,
    @SerialName("textAlign") val textAlign: TextAlignSchema? = null,
    @SerialName("lineHeight") val lineHeight: Float? = null,
    @SerialName("overflow") val overflow: TextOverflowSchema? = null,
    @SerialName("softWrap") val softWrap: Boolean? = null,
    @SerialName("maxLines") val maxLines: Int? = null,
    @SerialName("minLines") val minLines: Int? = null
) : TileSchema {

    /**
     * A range of [RichTextTileSchema.text], from [start] (inclusive) to [end] (exclusive), and what to do with it.
     */
    @Serializable
    sealed interface TextSpan {
        val start: Int
        val end: Int

        /** A style over the range, the Compose `AnnotatedString.Range<SpanStyle>`. */
        @Serializable
        @SerialName("style")
        data class Style(
            @SerialName("start") override val start: Int,
            @SerialName("end") override val end: Int,
            @SerialName("style") val style: SpanStyleSchema
        ) : TextSpan

        /** A paragraph format over the paragraphs the range touches, the Compose `AnnotatedString.Range<ParagraphStyle>`. */
        @Serializable
        @SerialName("paragraph")
        data class Paragraph(
            @SerialName("start") override val start: Int,
            @SerialName("end") override val end: Int,
            @SerialName("style") val style: ParagraphStyleSchema
        ) : TextSpan

        /** A link that opens [url] in the platform, the Compose `LinkAnnotation.Url`. */
        @Serializable
        @SerialName("url")
        data class Url(
            @SerialName("start") override val start: Int,
            @SerialName("end") override val end: Int,
            @SerialName("url") val url: String,
            @SerialName("styles") val styles: TextLinkStylesSchema? = null
        ) : TextSpan

        /** A link that fires `OnTextLinkClick` with [tag], the Compose `LinkAnnotation.Clickable`. */
        @Serializable
        @SerialName("clickable")
        data class Clickable(
            @SerialName("start") override val start: Int,
            @SerialName("end") override val end: Int,
            @SerialName("tag") val tag: String,
            @SerialName("styles") val styles: TextLinkStylesSchema? = null
        ) : TextSpan

        /**
         * An icon drawn inline in place of the range, the Compose `InlineTextContent` with a `Placeholder`. The icon
         * is drawn whole, at the size its own [IconSchema] gives it (`16`, `24`, `32`, ...; `24` when it has none),
         * in a square slot of exactly that size, so nothing is cut. [verticalAlign] defaults to
         * [PlaceholderVerticalAlignSchema.ABOVE_BASELINE]. The characters of the range are the icon's alternate
         * text: they are the description assistive technology reads for the icon, and the client lays the icon out
         * as one character, shifting every other span accordingly. When [tag] is set the icon is tappable: a tap
         * fires `OnTextLinkClick` with that tag, exactly like a [Clickable] link, and on a platform with a pointer
         * the icon shows the hand cursor.
         */
        @Serializable
        @SerialName("inlineIcon")
        data class InlineIcon(
            @SerialName("start") override val start: Int,
            @SerialName("end") override val end: Int,
            @SerialName("icon") val icon: IconSchema,
            @SerialName("verticalAlign") val verticalAlign: PlaceholderVerticalAlignSchema? = null,
            @SerialName("tag") val tag: String? = null
        ) : TextSpan
    }

    /**
     * The Compose `SpanStyle`. [typography] is the base style of the span and every other property replaces one
     * property of it; a property left `null` keeps the whole-text value. [fontSize] and [letterSpacing] are in sp.
     */
    @Serializable
    data class SpanStyleSchema(
        @SerialName("typography") val typography: TypographySchema? = null,
        @SerialName("color") val color: ColorSchema? = null,
        @SerialName("background") val background: ColorSchema? = null,
        @SerialName("fontSize") val fontSize: Float? = null,
        @SerialName("fontStyle") val fontStyle: FontStyleSchema? = null,
        @SerialName("fontWeight") val fontWeight: FontWeightSchema? = null,
        @SerialName("fontFamily") val fontFamily: FontFamilySchema? = null,
        @SerialName("letterSpacing") val letterSpacing: Float? = null,
        @SerialName("textDecoration") val textDecoration: TextDecorationSchema? = null,
        @SerialName("baselineShift") val baselineShift: BaselineShiftSchema? = null
    )

    /** The Compose `BaselineShift`: how far a span is raised ([Superscript]), lowered ([Subscript]) or shifted by a [Custom] multiplier. */
    @Serializable
    sealed interface BaselineShiftSchema {

        @Serializable
        @SerialName("superscript")
        data object Superscript : BaselineShiftSchema

        @Serializable
        @SerialName("subscript")
        data object Subscript : BaselineShiftSchema

        /** [multiplier] of the font size: positive raises, negative lowers (`BaselineShift(multiplier)`). */
        @Serializable
        @SerialName("custom")
        data class Custom(
            @SerialName("multiplier") val multiplier: Float
        ) : BaselineShiftSchema
    }

    /** The Compose `ParagraphStyle`. [lineHeight] is in sp. A property left `null` keeps the whole-text value. */
    @Serializable
    data class ParagraphStyleSchema(
        @SerialName("textAlign") val textAlign: TextAlignSchema? = null,
        @SerialName("lineHeight") val lineHeight: Float? = null,
        @SerialName("textIndent") val textIndent: TextIndentSchema? = null
    )

    /** The Compose `TextIndent`: the indent of the first line and of the remaining lines, in sp. */
    @Serializable
    data class TextIndentSchema(
        @SerialName("firstLine") val firstLine: Float = 0f,
        @SerialName("restLine") val restLine: Float = 0f
    )

    /**
     * The Compose `TextLinkStyles`: the [SpanStyleSchema] of a link in its normal, focused, hovered and pressed
     * state. A state left `null` keeps the style of the link's normal state.
     */
    @Serializable
    data class TextLinkStylesSchema(
        @SerialName("style") val style: SpanStyleSchema? = null,
        @SerialName("focusedStyle") val focusedStyle: SpanStyleSchema? = null,
        @SerialName("hoveredStyle") val hoveredStyle: SpanStyleSchema? = null,
        @SerialName("pressedStyle") val pressedStyle: SpanStyleSchema? = null
    )

    /** The Compose `PlaceholderVerticalAlign`: how an inline icon sits against the text line. */
    enum class PlaceholderVerticalAlignSchema {
        ABOVE_BASELINE,
        TOP,
        BOTTOM,
        CENTER,
        TEXT_TOP,
        TEXT_BOTTOM,
        TEXT_CENTER
    }
}
