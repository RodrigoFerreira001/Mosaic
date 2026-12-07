package dev.catbit.mosaic.client.extensions

import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.BaselineShiftSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.ParagraphStyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.PlaceholderVerticalAlignSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.SpanStyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextLinkStylesSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextSpan

private const val DEFAULT_ICON_SIZE = 24f

/** Maps each [BaselineShiftSchema] to the Compose [BaselineShift]. */
fun BaselineShiftSchema.toBaselineShift(): BaselineShift = when (this) {
    BaselineShiftSchema.Superscript -> BaselineShift.Superscript
    BaselineShiftSchema.Subscript -> BaselineShift.Subscript
    is BaselineShiftSchema.Custom -> BaselineShift(multiplier)
}

/** Maps each [PlaceholderVerticalAlignSchema] to the Compose [PlaceholderVerticalAlign] of the same name. */
fun PlaceholderVerticalAlignSchema.toPlaceholderVerticalAlign(): PlaceholderVerticalAlign = when (this) {
    PlaceholderVerticalAlignSchema.ABOVE_BASELINE -> PlaceholderVerticalAlign.AboveBaseline
    PlaceholderVerticalAlignSchema.TOP -> PlaceholderVerticalAlign.Top
    PlaceholderVerticalAlignSchema.BOTTOM -> PlaceholderVerticalAlign.Bottom
    PlaceholderVerticalAlignSchema.CENTER -> PlaceholderVerticalAlign.Center
    PlaceholderVerticalAlignSchema.TEXT_TOP -> PlaceholderVerticalAlign.TextTop
    PlaceholderVerticalAlignSchema.TEXT_BOTTOM -> PlaceholderVerticalAlign.TextBottom
    PlaceholderVerticalAlignSchema.TEXT_CENTER -> PlaceholderVerticalAlign.TextCenter
}

/**
 * Converts this [SpanStyleSchema] into a Compose [SpanStyle]: the [SpanStyleSchema.typography] token is the base
 * (its `TextStyle` as a span style) and every other property replaces one property of it. `@Composable` because
 * the typography and the colors resolve against the theme.
 */
@Composable
fun SpanStyleSchema.toSpanStyle(): SpanStyle {
    val base = typography?.toTextStyle()?.toSpanStyle() ?: SpanStyle()
    return base.merge(
        SpanStyle(
            color = color?.toComposeColor() ?: Color.Unspecified,
            fontSize = fontSize?.sp ?: TextUnit.Unspecified,
            fontWeight = fontWeight?.toFontWeight(),
            fontStyle = fontStyle?.toFontStyle(),
            fontFamily = fontFamily?.toFontFamily(),
            letterSpacing = letterSpacing?.sp ?: TextUnit.Unspecified,
            baselineShift = baselineShift?.toBaselineShift(),
            background = background?.toComposeColor() ?: Color.Unspecified,
            textDecoration = textDecoration?.toTextDecoration()
        )
    )
}

/** Converts this [ParagraphStyleSchema] into a Compose [ParagraphStyle]; a property left `null` stays unspecified. */
fun ParagraphStyleSchema.toParagraphStyle(): ParagraphStyle = ParagraphStyle(
    textAlign = textAlign?.toTextAlign() ?: TextAlign.Unspecified,
    lineHeight = lineHeight?.sp ?: TextUnit.Unspecified,
    textIndent = textIndent?.let { TextIndent(firstLine = it.firstLine.sp, restLine = it.restLine.sp) }
)

/** Converts this [TextLinkStylesSchema] into the Compose [TextLinkStyles]. */
@Composable
fun TextLinkStylesSchema.toTextLinkStyles(): TextLinkStyles = TextLinkStyles(
    style = style?.toSpanStyle(),
    focusedStyle = focusedStyle?.toSpanStyle(),
    hoveredStyle = hoveredStyle?.toSpanStyle(),
    pressedStyle = pressedStyle?.toSpanStyle()
)

/**
 * The spans of this tile a client honors: a span whose start is negative, whose end is not past its start or
 * lies beyond the text, is dropped, and so is an inline icon that overlaps an earlier one.
 */
fun RichTextTileSchema.validSpans(): List<TextSpan> {
    val inBounds = spans.orEmpty().filter { it.start >= 0 && it.end > it.start && it.end <= text.length }
    var lastIconEnd = 0
    return inBounds.filter { span ->
        if (span !is TextSpan.InlineIcon) return@filter true
        (span.start >= lastIconEnd).also { if (it) lastIconEnd = span.end }
    }
}

/** What a `RichText` hands to `Text`: the [annotated] string and the [inlineContent] its icon spans refer to. */
class RichTextContent(
    val annotated: AnnotatedString,
    val inlineContent: Map<String, InlineTextContent>
)

/**
 * Folds this tile into a [RichTextContent]: the text with a `SpanStyle` for each style span, a `ParagraphStyle`
 * for each paragraph span, a link annotation for each URL or clickable link (a clickable one calls
 * [onLinkClick] with its tag), and, for each inline icon span, the characters of its range appended as inline
 * content so every index stays where the server put it.
 */
@Composable
fun RichTextTileSchema.toRichTextContent(onLinkClick: (tag: String) -> Unit): RichTextContent {
    val spans = validSpans()
    val icons = spans.filterIsInstance<TextSpan.InlineIcon>().sortedBy { it.start }
    val annotated = buildAnnotatedString {
        var cursor = 0
        icons.forEachIndexed { index, icon ->
            append(text.substring(cursor, icon.start))
            appendInlineContent(inlineIconId(index), text.substring(icon.start, icon.end))
            cursor = icon.end
        }
        append(text.substring(cursor))
        spans.forEach { span ->
            when (span) {
                is TextSpan.Style -> addStyle(span.style.toSpanStyle(), span.start, span.end)
                is TextSpan.Paragraph -> addStyle(span.style.toParagraphStyle(), span.start, span.end)
                is TextSpan.Url -> addLink(LinkAnnotation.Url(span.url, span.styles?.toTextLinkStyles()), span.start, span.end)
                is TextSpan.Clickable -> addLink(
                    LinkAnnotation.Clickable(span.tag, span.styles?.toTextLinkStyles()) { onLinkClick(span.tag) },
                    span.start,
                    span.end
                )
                is TextSpan.InlineIcon -> Unit
            }
        }
    }
    val inlineContent = icons.mapIndexed { index, span ->
        inlineIconId(index) to InlineTextContent(
            Placeholder(
                width = (span.width ?: span.icon.size?.toFloat() ?: DEFAULT_ICON_SIZE).sp,
                height = (span.height ?: span.icon.size?.toFloat() ?: DEFAULT_ICON_SIZE).sp,
                placeholderVerticalAlign = span.verticalAlign?.toPlaceholderVerticalAlign() ?: PlaceholderVerticalAlign.AboveBaseline
            )
        ) {
            val side = minOf(span.width ?: DEFAULT_ICON_SIZE, span.height ?: DEFAULT_ICON_SIZE).toInt()
            Icon(schema = span.icon.copy(size = span.icon.size ?: side))
        }
    }.toMap()
    return RichTextContent(annotated, inlineContent)
}

private fun inlineIconId(index: Int) = "mosaic-inline-icon-$index"
