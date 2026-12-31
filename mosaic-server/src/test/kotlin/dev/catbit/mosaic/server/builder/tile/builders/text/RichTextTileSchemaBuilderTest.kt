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
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RichTextTileSchemaBuilderTest {

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as RichTextTileSchema

    @Test
    fun theBuilderComputesTheRangeOfEveryPiece() = testCase {
        val tile = whenever {
            build {
                RichText {
                    append("Read the ")
                    bold("terms")
                    append(" first")
                }
            }
        }

        then {
            assertEquals("Read the terms first", tile.text)
            assertEquals(listOf(TextSpan.Style(9, 14, spanStyle(fontWeight = boldFontWeight()))), tile.spans?.toList())
        }
    }

    @Test
    fun everyShortcutRecordsItsStyle() = testCase {
        val tile = given {
            build {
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
        }

        val styles = whenever { tile.spans!!.map { (it as TextSpan.Style).style } }

        then {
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
    }

    @Test
    fun aBlockCanHoldOtherPiecesAndTheOuterSpanComesFirst() = testCase {
        val tile = given {
            build {
                RichText {
                    styled(spanStyle(color = color(themeColorPrimary()))) {
                        append("one ")
                        bold("two")
                    }
                }
            }
        }

        val spans = whenever { tile.spans!!.toList() }

        then {
            assertEquals("one two", tile.text)
            assertEquals(TextSpan.Style(0, 7, spanStyle(color = color(themeColorPrimary()))), spans[0])
            assertEquals(TextSpan.Style(4, 7, spanStyle(fontWeight = boldFontWeight())), spans[1])
        }
    }

    @Test
    fun paragraphsLinksAndIconsRecordTheirRanges() = testCase {
        val icon = given { IconSchema(name = "star") }
        val styles = given { textLinkStyles(pressedStyle = spanStyle(color = color(themeColorError()))) }

        val tile = whenever {
            build {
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
        }

        then {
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
    }

    @Test
    fun anIconTagReachesTheSpanAndDefaultsToNone() = testCase {
        val star = given { IconSchema(name = "star") }

        val tile = whenever {
            build {
                RichText {
                    icon(star, alternateText = "Info", tag = "info")
                    append(" ")
                    icon(star, alternateText = "Plain")
                }
            }
        }

        then {
            assertEquals(TextSpan.InlineIcon(0, 4, star, null, "info"), tile.spans!![0])
            assertNull((tile.spans!![1] as TextSpan.InlineIcon).tag)
        }
    }

    @Test
    fun theBlockFormsOfTheLinksCoverEverythingAppended() = testCase {
        val tile = whenever {
            build {
                RichText {
                    clickableLink(tag = "t") { append("a "); bold("b") }
                    urlLink(url = "https://example.com") { append("c") }
                }
            }
        }

        then {
            assertEquals("a bc", tile.text)
            assertEquals(TextSpan.Clickable(0, 3, "t"), tile.spans!![0])
            assertTrue(tile.spans!![1] is TextSpan.Style)
            assertEquals(TextSpan.Url(3, 4, "https://example.com"), tile.spans!![2])
        }
    }

    @Test
    fun theTextOfParagraphAndStyledShortFormsAreAppended() = testCase {
        val tile = whenever {
            build {
                RichText {
                    styled("x", spanStyle(fontSize = 12f))
                    paragraph("y", paragraphStyle(lineHeight = 20f))
                }
            }
        }

        then {
            assertEquals("xy", tile.text)
            assertEquals(TextSpan.Style(0, 1, spanStyle(fontSize = 12f)), tile.spans!![0])
            assertEquals(TextSpan.Paragraph(1, 2, paragraphStyle(lineHeight = 20f)), tile.spans!![1])
        }
    }

    @Test
    fun theWholeTextFieldsReachTheTile() = testCase {
        val tile = whenever {
            build {
                RichText(typography = typographyBodyLarge(), color = color(themeColorPrimary()), maxLines = 3, textAlign = centerTextAlign()) {
                    append("hello")
                }
            }
        }

        then {
            assertEquals(typographyBodyLarge(), tile.typography)
            assertEquals(color(themeColorPrimary()), tile.color)
            assertEquals(3, tile.maxLines)
            assertEquals(centerTextAlign(), tile.textAlign)
            assertNull(tile.spans)
        }
    }

    @Test
    fun theRawFormPassesTheSpansThrough() = testCase {
        val spans = given { listOf(TextSpan.Clickable(0, 4, "t")) }

        val tile = whenever { build { RichText(text = "link here", spans = spans) } }

        then {
            assertEquals("link here", tile.text)
            assertEquals(spans, tile.spans?.toList())
        }
    }

    @Test
    fun aTileWithoutSpansHasNoneInEitherForm() = testCase {
        val results = whenever { listOf(build { RichText(text = "plain") }.spans, build { RichText { append("plain") } }.spans) }

        then { assertEquals(listOf(null, null), results) }
    }

    @Test
    fun theRawFormRejectsAnOutOfBoundsSpan() = testCase {
        val spans = given {
            listOf(
                TextSpan.Clickable(0, 10, "t"),
                TextSpan.Clickable(3, 3, "t"),
                TextSpan.Clickable(4, 2, "t"),
                TextSpan.Clickable(-1, 2, "t")
            )
        }

        forEachCase(spans) { span ->
            val failure = whenever { failureOf { build { RichText(text = "short", spans = listOf(span)) } } }

            then { assertTrue(assertIs<IllegalArgumentException>(failure).message.orEmpty().contains("out of bounds"), failure.message) }
        }
    }

    @Test
    fun twoInlineIconsMayNotOverlap() = testCase {
        val icon = given { IconSchema(name = "star") }

        val failure = whenever {
            failureOf { build { RichText(text = "abcdef", spans = listOf(TextSpan.InlineIcon(0, 3, icon), TextSpan.InlineIcon(2, 4, icon))) } }
        }

        then { assertTrue(assertIs<IllegalArgumentException>(failure).message.orEmpty().contains("overlap"), failure.message) }
    }

    @Test
    fun twoInlineIconsMayTouch() = testCase {
        val icon = given { IconSchema(name = "star") }
        val spans = given { listOf(TextSpan.InlineIcon(0, 3, icon), TextSpan.InlineIcon(3, 4, icon)) }

        val tile = whenever { build { RichText(text = "abcdef", spans = spans) } }

        then { assertEquals<List<TextSpan>?>(spans, tile.spans) }
    }

    @Test
    fun styleAndLinkSpansMayOverlap() = testCase {
        val spans = given { listOf(TextSpan.Style(0, 4, spanStyle()), TextSpan.Clickable(2, 6, "t")) }

        val tile = whenever { build { RichText(text = "abcdef", spans = spans) } }

        then { assertEquals<List<TextSpan>?>(spans, tile.spans) }
    }

    @Test
    fun anEmptyPieceOrAnEmptyAlternateTextIsRejected() = testCase {
        val failures = whenever {
            listOf(
                failureOf { build { RichText { bold("") } } },
                failureOf { build { RichText { styled(spanStyle()) { } } } },
                failureOf { build { RichText { icon(IconSchema(name = "star"), alternateText = "") } } }
            )
        }

        then { failures.forEach { assertIs<IllegalArgumentException>(it) } }
    }

    @Test
    fun theSchemaHelpersReturnTheirValues() = testCase {
        val results = whenever {
            listOf(
                superscriptBaselineShift(),
                subscriptBaselineShift(),
                customBaselineShift(0.3f),
                textIndent(),
                listOf(
                        aboveBaselineInlineIconAlign(), topInlineIconAlign(), bottomInlineIconAlign(), centerInlineIconAlign(),
                        textTopInlineIconAlign(), textBottomInlineIconAlign(), textCenterInlineIconAlign()
                    )
            )
        }

        then {
            assertEquals(
                listOf(
                    BaselineShiftSchema.Superscript,
                    BaselineShiftSchema.Subscript,
                    BaselineShiftSchema.Custom(0.3f),
                    TextIndentSchema(0f, 0f),
                    PlaceholderVerticalAlignSchema.entries
                ),
                results
            )
        }
    }

    @Test
    fun theBuiltTileSerializesAndDecodesBack() = testCase {
        val serializer = given { MosaicSerializer() }

        val tile = given {
            build {
                RichText {
                    append("Hi ")
                    clickableLink("there", tag = "t")
                }
            }
        }

        val json = whenever { serializer.json.encodeToString(RichTextTileSchema.serializer(), tile) }

        then { assertEquals(tile, serializer.json.decodeFromString(RichTextTileSchema.serializer(), json)) }
    }
}
