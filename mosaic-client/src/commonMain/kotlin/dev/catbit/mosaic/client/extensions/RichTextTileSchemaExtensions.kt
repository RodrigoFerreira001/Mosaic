package dev.catbit.mosaic.client.extensions

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.BaselineShiftSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.ParagraphStyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.PlaceholderVerticalAlignSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.SpanStyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextLinkStylesSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextSpan

private const val DEFAULT_ICON_SIZE = 24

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
 * for each paragraph span and a link annotation for each URL or clickable link (a clickable one calls
 * [onLinkClick] with its tag).
 *
 * Compose lays an inline icon out as a single character, whatever the length of the range it replaces, so each
 * icon span is appended as one placeholder character and every other span is moved by the characters its icon
 * ranges before it gave up: a link or a style after an icon with a long alternate text still lands on the
 * characters the server meant. The alternate text of an icon is kept as the content description of its icon, and
 * an icon with a tag calls [onLinkClick] with it when tapped.
 */
@Composable
fun RichTextTileSchema.toRichTextContent(onLinkClick: (tag: String) -> Unit): RichTextContent {
    val spans = validSpans()
    val icons = spans.filterIsInstance<TextSpan.InlineIcon>().sortedBy { it.start }
    val annotated = buildAnnotatedString {
        var cursor = 0
        icons.forEachIndexed { index, icon ->
            append(text.substring(cursor, icon.start))
            appendInlineContent(inlineIconId(index))
            cursor = icon.end
        }
        append(text.substring(cursor))
        spans.forEach { span ->
            val start = icons.collapsedStart(span.start)
            val end = icons.collapsedEnd(span.end)
            when (span) {
                is TextSpan.Style -> addStyle(span.style.toSpanStyle(), start, end)
                is TextSpan.Paragraph -> addStyle(span.style.toParagraphStyle(), start, end)
                is TextSpan.Url -> addLink(LinkAnnotation.Url(span.url, span.styles?.toTextLinkStyles()), start, end)
                is TextSpan.Clickable -> addLink(
                    LinkAnnotation.Clickable(span.tag, span.styles?.toTextLinkStyles()) { onLinkClick(span.tag) },
                    start,
                    end
                )
                is TextSpan.InlineIcon -> Unit
            }
        }
    }
    val density = LocalDensity.current
    val inlineContent = icons.mapIndexed { index, span ->
        val iconSize = span.icon.size ?: DEFAULT_ICON_SIZE
        val slot = with(density) { iconSize.dp.toSp() }
        val description = text.substring(span.start, span.end)
        inlineIconId(index) to InlineTextContent(
            Placeholder(
                width = slot,
                height = slot,
                placeholderVerticalAlign = span.verticalAlign?.toPlaceholderVerticalAlign() ?: PlaceholderVerticalAlign.AboveBaseline
            )
        ) {
            val tag = span.tag
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (tag == null) Modifier
                        else Modifier
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable(onClickLabel = description, role = Role.Button) { onLinkClick(tag) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    schema = span.icon.copy(size = iconSize),
                    modifier = Modifier.wrapContentSize(unbounded = true),
                    contentDescription = description
                )
            }
        }
    }.toMap()
    return RichTextContent(annotated, inlineContent)
}

private fun List<TextSpan.InlineIcon>.collapsedStart(position: Int) = collapsed(position, isEnd = false)

private fun List<TextSpan.InlineIcon>.collapsedEnd(position: Int) = collapsed(position, isEnd = true)

private fun List<TextSpan.InlineIcon>.collapsed(position: Int, isEnd: Boolean): Int {
    var given = 0
    for (icon in this) {
        when {
            position >= icon.end -> given += icon.end - icon.start - 1
            position > icon.start -> return icon.start - given + if (isEnd) 1 else 0
        }
    }
    return position - given
}

private fun inlineIconId(index: Int) = "mosaic-inline-icon-$index"
