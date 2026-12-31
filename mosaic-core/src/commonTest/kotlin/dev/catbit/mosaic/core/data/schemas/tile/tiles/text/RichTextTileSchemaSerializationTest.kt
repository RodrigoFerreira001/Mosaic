package dev.catbit.mosaic.core.data.schemas.tile.tiles.text

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnTextLinkClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.BaselineShiftSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.ParagraphStyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.PlaceholderVerticalAlignSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.SpanStyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextIndentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextLinkStylesSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextSpan
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class RichTextTileSchemaSerializationTest {

    private val serializer = MosaicSerializer()

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private fun richText(spans: List<TextSpan>? = null) = RichTextTileSchema(
        id = "rich",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        text = "Read the terms of use now",
        spans = spans?.let { persistentListOf(*it.toTypedArray()) }
    )

    private val everySpan = listOf(
        TextSpan.Style(
            0, 4,
            SpanStyleSchema(
                typography = TypographySchema.BODY_LARGE,
                color = ColorSchema.Hex("#FF0000"),
                background = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE_VARIANT),
                fontSize = 18f,
                fontWeight = FontWeightSchema.BOLD,
                letterSpacing = 1f,
                textDecoration = TextDecorationSchema.UNDERLINE,
                baselineShift = BaselineShiftSchema.Superscript
            )
        ),
        TextSpan.Style(5, 8, SpanStyleSchema(baselineShift = BaselineShiftSchema.Subscript)),
        TextSpan.Style(9, 14, SpanStyleSchema(baselineShift = BaselineShiftSchema.Custom(0.4f))),
        TextSpan.Paragraph(0, 25, ParagraphStyleSchema(TextAlignSchema.CENTER, 24f, TextIndentSchema(8f, 4f))),
        TextSpan.Url(
            15, 17, "https://example.com",
            TextLinkStylesSchema(
                style = SpanStyleSchema(color = ColorSchema.Hex("#0000FF")),
                pressedStyle = SpanStyleSchema(color = ColorSchema.Hex("#000080"))
            )
        ),
        TextSpan.Clickable(18, 21, "terms"),
        TextSpan.InlineIcon(22, 23, IconSchema(name = "star", size = 20), PlaceholderVerticalAlignSchema.CENTER, tag = "info")
    )

    private fun encode(tile: RichTextTileSchema) = serializer.json.encodeToString(RichTextTileSchema.serializer(), tile)

    @Test
    fun aTileWithOneSpanOfEveryVariantRoundTrips() = testCase {
        val tile = given { richText(everySpan) }

        val result = whenever { serializer.json.decodeFromString(RichTextTileSchema.serializer(), encode(tile)) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun eachSpanVariantKeepsItsWireName() = testCase {
        val names = whenever {
            everySpan.map {
                serializer.json.encodeToString(TextSpan.serializer(), it).substringAfter("\"type\":\"").substringBefore("\"")
            }
        }

        then { assertEquals(listOf("style", "style", "style", "paragraph", "url", "clickable", "inlineIcon"), names) }
    }

    @Test
    fun aPlainTileEncodesNoSpansAndNoWholeTextOverrides() = testCase {
        val json = whenever { encode(richText()) }

        then { listOf("spans", "color", "typography", "fontSize", "maxLines").forEach { assertFalse(json.contains("\"$it\""), json) } }
    }

    @Test
    fun theTilePolymorphicallyDecodesAsARichText() = testCase {
        val json = given { encode(richText(everySpan)).replaceFirst("{", "{\"type\":\"RichText\",") }

        val decoded = whenever { serializer.decodeTileFromJsonElement(serializer.json.parseToJsonElement(json)) }

        then {
            assertTrue(decoded is RichTextTileSchema)
            assertEquals(everySpan.size, (decoded as RichTextTileSchema).spans?.size)
        }
    }

    @Test
    fun theLinkTriggerCarriesItsTagAndRoundTrips() = testCase {
        val trigger = given { OnTextLinkClickEventTrigger("terms") }

        val decoded = whenever {
            serializer.json.decodeFromString(OnTextLinkClickEventTrigger.serializer(), serializer.json.encodeToString(OnTextLinkClickEventTrigger.serializer(), trigger))
        }

        then {
            assertEquals(trigger, decoded)
            assertNotEquals(EventTriggers.onTextLinkClick("privacy"), decoded)
        }
    }

    @Test
    fun theTextIndentDefaultsToZero() = testCase {
        val result = whenever { serializer.json.decodeFromString(TextIndentSchema.serializer(), "{}") }

        then { assertEquals(TextIndentSchema(0f, 0f), result) }
    }
}
