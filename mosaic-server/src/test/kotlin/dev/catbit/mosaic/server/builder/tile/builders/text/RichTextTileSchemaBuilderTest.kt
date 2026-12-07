package dev.catbit.mosaic.server.builder.tile.builders.text

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.BaselineShiftSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.PlaceholderVerticalAlignSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextIndentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextSpan
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.text.boldFontWeight
import dev.catbit.mosaic.server.builder.text.centerTextAlign
import dev.catbit.mosaic.server.builder.text.italicFontStyle
import dev.catbit.mosaic.server.builder.text.lineThroughTextDecoration
import dev.catbit.mosaic.server.builder.text.underlineTextDecoration
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RichTextTileSchemaBuilderTest {

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as RichTextTileSchema

    @Test
    fun theBuilderComputesTheRangeOfEveryPiece() {
        val tile = build {
            RichText {
                append("Read the ")
                bold("terms")
                append(" first")
            }
        }

        assertEquals("Read the terms first", tile.text)
        assertEquals(listOf(TextSpan.Style(9, 14, spanStyle(fontWeight = boldFontWeight()))), tile.spans?.toList())
    }

    @Test
    fun everyShortcutRecordsItsStyle() {
        val tile = build {
            RichText {
                italic("a")
                underline("b")
                strikethrough("c")
                superscript("d")
                subscript("e")
                colored("f", color(themeColorError()))
                highlighted("g", color(themeColorPrimary()))
                sized("h", 20f)
                typographic("i", typographyBodyLarge())
            }
        }

        val styles = tile.spans!!.map { (it as TextSpan.Style).style }
        assertEquals(italicFontStyle(), styles[0].fontStyle)
        assertEquals(underlineTextDecoration(), styles[1].textDecoration)
        assertEquals(lineThroughTextDecoration(), styles[2].textDecoration)
        assertEquals(BaselineShiftSchema.Superscript, styles[3].baselineShift)
        assertEquals(BaselineShiftSchema.Subscript, styles[4].baselineShift)
        assertEquals(color(themeColorError()), styles[5].color)
        assertEquals(color(themeColorPrimary()), styles[6].background)
        assertEquals(20f, styles[7].fontSize)
        assertEquals(typographyBodyLarge(), styles[8].typography)
        assertEquals((0 until 9).toList(), tile.spans!!.map { it.start })
    }

    @Test
    fun aBlockCanHoldOtherPiecesAndTheOuterSpanComesFirst() {
        val tile = build {
            RichText {
                styled(spanStyle(color = color(themeColorPrimary()))) {
                    append("one ")
                    bold("two")
                }
            }
        }

        val spans = tile.spans!!.toList()
        assertEquals("one two", tile.text)
        assertEquals(TextSpan.Style(0, 7, spanStyle(color = color(themeColorPrimary()))), spans[0])
        assertEquals(TextSpan.Style(4, 7, spanStyle(fontWeight = boldFontWeight())), spans[1])
    }

    @Test
    fun paragraphsLinksAndIconsRecordTheirRanges() {
        val icon = IconSchema(name = "star")
        val styles = textLinkStyles(pressedStyle = spanStyle(color = color(themeColorError())))

        val tile = build {
            RichText {
                paragraph(paragraphStyle(textAlign = centerTextAlign(), textIndent = textIndent(8f, 4f))) { append("Center") }
                newLine()
                clickableLink("terms", tag = "terms")
                append(" ")
                urlLink("docs", url = "https://example.com", styles = styles)
                append(" ")
                icon(icon, alternateText = "star", verticalAlign = centerInlineIconAlign())
            }
        }

        assertEquals("Center\nterms docs star", tile.text)
        assertEquals(
            listOf(
                TextSpan.Paragraph(0, 6, paragraphStyle(textAlign = centerTextAlign(), textIndent = TextIndentSchema(8f, 4f))),
                TextSpan.Clickable(7, 12, "terms"),
                TextSpan.Url(13, 17, "https://example.com", styles),
                TextSpan.InlineIcon(18, 22, icon, PlaceholderVerticalAlignSchema.CENTER)
            ),
            tile.spans?.toList()
        )
    }

    @Test
    fun anIconTagReachesTheSpanAndDefaultsToNone() {
        val star = IconSchema(name = "star")

        val tile = build {
            RichText {
                icon(star, alternateText = "Info", tag = "info")
                append(" ")
                icon(star, alternateText = "Plain")
            }
        }

        assertEquals(TextSpan.InlineIcon(0, 4, star, null, "info"), tile.spans!![0])
        assertNull((tile.spans!![1] as TextSpan.InlineIcon).tag)
    }

    @Test
    fun theBlockFormsOfTheLinksCoverEverythingAppended() {
        val tile = build {
            RichText {
                clickableLink(tag = "t") { append("a "); bold("b") }
                urlLink(url = "https://example.com") { append("c") }
            }
        }

        assertEquals("a bc", tile.text)
        assertEquals(TextSpan.Clickable(0, 3, "t"), tile.spans!![0])
        assertTrue(tile.spans!![1] is TextSpan.Style)
        assertEquals(TextSpan.Url(3, 4, "https://example.com"), tile.spans!![2])
    }

    @Test
    fun theTextOfParagraphAndStyledShortFormsAreAppended() {
        val tile = build {
            RichText {
                styled("x", spanStyle(fontSize = 12f))
                paragraph("y", paragraphStyle(lineHeight = 20f))
            }
        }

        assertEquals("xy", tile.text)
        assertEquals(TextSpan.Style(0, 1, spanStyle(fontSize = 12f)), tile.spans!![0])
        assertEquals(TextSpan.Paragraph(1, 2, paragraphStyle(lineHeight = 20f)), tile.spans!![1])
    }

    @Test
    fun theWholeTextFieldsReachTheTile() {
        val tile = build {
            RichText(typography = typographyBodyLarge(), color = color(themeColorPrimary()), maxLines = 3, textAlign = centerTextAlign()) {
                append("hello")
            }
        }

        assertEquals(typographyBodyLarge(), tile.typography)
        assertEquals(color(themeColorPrimary()), tile.color)
        assertEquals(3, tile.maxLines)
        assertEquals(centerTextAlign(), tile.textAlign)
        assertNull(tile.spans)
    }

    @Test
    fun theRawFormPassesTheSpansThrough() {
        val spans = listOf(TextSpan.Clickable(0, 4, "t"))

        val tile = build { RichText(text = "link here", spans = spans) }

        assertEquals("link here", tile.text)
        assertEquals(spans, tile.spans?.toList())
    }

    @Test
    fun aTileWithoutSpansHasNoneInEitherForm() {
        assertNull(build { RichText(text = "plain") }.spans)
        assertNull(build { RichText { append("plain") } }.spans)
    }

    @Test
    fun theRawFormRejectsAnOutOfBoundsSpan() {
        listOf(
            TextSpan.Clickable(0, 10, "t"),
            TextSpan.Clickable(3, 3, "t"),
            TextSpan.Clickable(4, 2, "t"),
            TextSpan.Clickable(-1, 2, "t")
        ).forEach { span ->
            val error = assertFailsWith<IllegalArgumentException> { build { RichText(text = "short", spans = listOf(span)) } }
            assertTrue(error.message.orEmpty().contains("out of bounds"), error.message)
        }
    }

    @Test
    fun twoInlineIconsMayNotOverlapButAdjacentOnesMay() {
        val icon = IconSchema(name = "star")

        val error = assertFailsWith<IllegalArgumentException> {
            build { RichText(text = "abcdef", spans = listOf(TextSpan.InlineIcon(0, 3, icon), TextSpan.InlineIcon(2, 4, icon))) }
        }
        assertTrue(error.message.orEmpty().contains("overlap"), error.message)
        build { RichText(text = "abcdef", spans = listOf(TextSpan.InlineIcon(0, 3, icon), TextSpan.InlineIcon(3, 4, icon))) }
    }

    @Test
    fun styleAndLinkSpansMayOverlap() {
        build { RichText(text = "abcdef", spans = listOf(TextSpan.Style(0, 4, spanStyle()), TextSpan.Clickable(2, 6, "t"))) }
    }

    @Test
    fun anEmptyPieceOrAnEmptyAlternateTextIsRejected() {
        assertFailsWith<IllegalArgumentException> { build { RichText { bold("") } } }
        assertFailsWith<IllegalArgumentException> { build { RichText { styled(spanStyle()) { } } } }
        assertFailsWith<IllegalArgumentException> { build { RichText { icon(IconSchema(name = "star"), alternateText = "") } } }
    }

    @Test
    fun theSchemaHelpersReturnTheirValues() {
        assertEquals(BaselineShiftSchema.Superscript, superscriptBaselineShift())
        assertEquals(BaselineShiftSchema.Subscript, subscriptBaselineShift())
        assertEquals(BaselineShiftSchema.Custom(0.3f), customBaselineShift(0.3f))
        assertEquals(TextIndentSchema(0f, 0f), textIndent())
        assertEquals(
            PlaceholderVerticalAlignSchema.entries,
            listOf(
                aboveBaselineInlineIconAlign(), topInlineIconAlign(), bottomInlineIconAlign(), centerInlineIconAlign(),
                textTopInlineIconAlign(), textBottomInlineIconAlign(), textCenterInlineIconAlign()
            )
        )
    }

    @Test
    fun theBuiltTileSerializesAndDecodesBack() {
        val serializer = MosaicSerializer()
        val tile = build {
            RichText {
                append("Hi ")
                clickableLink("there", tag = "t")
            }
        }

        val json = serializer.json.encodeToString(RichTextTileSchema.serializer(), tile)

        assertEquals(tile, serializer.json.decodeFromString(RichTextTileSchema.serializer(), json))
    }
}
