package dev.catbit.mosaic.server.builder.tile.builders.text

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.text.FontFamilySchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.text.TextOverflowSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextSpan
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.text.stepBasedAutoSize
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

class RichTextParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private val autoSize = stepBasedAutoSize(minFontSize = 10f, maxFontSize = 20f, stepSize = 0.5f)

    private val bold = TextSpan.Style(0, 4, spanStyle(fontWeight = FontWeightSchema.BOLD))

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    private fun expected(spans: List<TextSpan>?) = RichTextTileSchema(
        id = "t",
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = terms,
        visibility = TileSchema.Visibility.GONE,
        text = "Bold",
        spans = spans?.let { persistentListOf(*it.toTypedArray()) },
        color = ColorSchema.Hex("#010203"),
        typography = TypographySchema.TITLE_LARGE,
        autoSize = autoSize,
        fontSize = 11.5f,
        fontStyle = FontStyleSchema.ITALIC,
        fontWeight = FontWeightSchema.LIGHT,
        fontFamily = FontFamilySchema.MONOSPACE,
        letterSpacing = 1.25f,
        textDecoration = TextDecorationSchema.UNDERLINE,
        textAlign = TextAlignSchema.JUSTIFY,
        lineHeight = 18.5f,
        overflow = TextOverflowSchema.ELLIPSIS,
        softWrap = false,
        maxLines = 4,
        minLines = 2
    )

    @Test
    fun theRawFormPutsEveryParameterInItsField() = testCase {
        val result = whenever {
            single {
                    RichText(
                        text = "Bold", id = "t", events = events, style = style, visibility = gone(), searchableTerms = terms,
                        spans = listOf(bold), color = ColorSchema.Hex("#010203"), typography = TypographySchema.TITLE_LARGE,
                        autoSize = autoSize, fontSize = 11.5f, fontStyle = FontStyleSchema.ITALIC, fontWeight = FontWeightSchema.LIGHT,
                        fontFamily = FontFamilySchema.MONOSPACE, letterSpacing = 1.25f, textDecoration = TextDecorationSchema.UNDERLINE,
                        textAlign = TextAlignSchema.JUSTIFY, lineHeight = 18.5f, overflow = TextOverflowSchema.ELLIPSIS,
                        softWrap = false, maxLines = 4, minLines = 2
                    )
                }
        }

        then { assertEquals(expected(spans = listOf(bold)), result) }
    }

    @Test
    fun theBuilderFormPutsEveryParameterInItsFieldAndTheTextAndSpansComeFromTheBlock() = testCase {
        val result = whenever {
            single {
                    RichText(
                        id = "t", events = events, style = style, visibility = gone(), searchableTerms = terms,
                        color = ColorSchema.Hex("#010203"), typography = TypographySchema.TITLE_LARGE,
                        autoSize = autoSize, fontSize = 11.5f, fontStyle = FontStyleSchema.ITALIC, fontWeight = FontWeightSchema.LIGHT,
                        fontFamily = FontFamilySchema.MONOSPACE, letterSpacing = 1.25f, textDecoration = TextDecorationSchema.UNDERLINE,
                        textAlign = TextAlignSchema.JUSTIFY, lineHeight = 18.5f, overflow = TextOverflowSchema.ELLIPSIS,
                        softWrap = false, maxLines = 4, minLines = 2
                    ) { bold("Bold") }
                }
        }

        then { assertEquals(expected(spans = listOf(bold)), result) }
    }

    @Test
    fun bothFormsWrapTheirTextAndLeaveEveryTextFieldUnsetByDefault() = testCase {
        val plain = given {
            RichTextTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                text = "Bold",
                spans = null,
                color = null,
                typography = null,
                autoSize = null,
                fontSize = null,
                fontStyle = null,
                fontWeight = null,
                fontFamily = null,
                letterSpacing = null,
                textDecoration = null,
                textAlign = null,
                lineHeight = null,
                overflow = null,
                softWrap = null,
                maxLines = null,
                minLines = null
            )
        }

        val results = whenever { listOf(single { RichText(text = "Bold", id = "t") }, single { RichText(id = "t") { append("Bold") } }) }

        then { assertEquals(listOf(plain, plain), results) }
    }
}
