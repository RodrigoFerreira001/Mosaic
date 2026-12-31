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
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.SimpleTextTileSchema
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.text.stepBasedAutoSize
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class TextTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun simpleTextPutsEveryParameterInItsField() = testCase {
        val textValue = given { "text" }
        val colorValue = given { ColorSchema.Hex("#0004A1") }
        val typographyValue = given { TypographySchema.LABEL_SMALL }
        val autoSizeValue = given { stepBasedAutoSize(minFontSize = 1187f, maxFontSize = 1187.5f, stepSize = 0.5f) }
        val fontSizeValue = given { 1188.5f }
        val fontStyleValue = given { FontStyleSchema.ITALIC }
        val fontWeightValue = given { FontWeightSchema.BLACK }
        val fontFamilyValue = given { FontFamilySchema.CURSIVE }
        val letterSpacingValue = given { 1192.5f }
        val textDecorationValue = given { TextDecorationSchema.LINE_THROUGH }
        val textAlignValue = given { TextAlignSchema.END }
        val lineHeightValue = given { 1195.5f }
        val overflowValue = given { TextOverflowSchema.VISIBLE }
        val softWrapValue = given { false }
        val maxLinesValue = given { 1198 }

        val minLinesValue = whenever { 1199 }

        then {
            assertEquals(
                SimpleTextTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    text = textValue,
                    color = colorValue,
                    typography = typographyValue,
                    autoSize = autoSizeValue,
                    fontSize = fontSizeValue,
                    fontStyle = fontStyleValue,
                    fontWeight = fontWeightValue,
                    fontFamily = fontFamilyValue,
                    letterSpacing = letterSpacingValue,
                    textDecoration = textDecorationValue,
                    textAlign = textAlignValue,
                    lineHeight = lineHeightValue,
                    overflow = overflowValue,
                    softWrap = softWrapValue,
                    maxLines = maxLinesValue,
                    minLines = minLinesValue
                ),
                single {
                    SimpleText(
                        text = textValue,
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        color = colorValue,
                        typography = typographyValue,
                        autoSize = autoSizeValue,
                        fontSize = fontSizeValue,
                        fontStyle = fontStyleValue,
                        fontWeight = fontWeightValue,
                        fontFamily = fontFamilyValue,
                        letterSpacing = letterSpacingValue,
                        textDecoration = textDecorationValue,
                        textAlign = textAlignValue,
                        lineHeight = lineHeightValue,
                        overflow = overflowValue,
                        softWrap = softWrapValue,
                        maxLines = maxLinesValue,
                        minLines = minLinesValue
                    )
                }
            )
        }
    }

    @Test
    fun simpleTextWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val textValue = given { "text" }
        val textDecorationValue = given { TextDecorationSchema.LINE_THROUGH }
        val textAlignValue = given { TextAlignSchema.END }

        val result = whenever { single { SimpleText(id = "t", text = textValue) } }

        then {
            assertEquals(SimpleTextTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    text = textValue,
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
                ), result)
        }
    }
}
