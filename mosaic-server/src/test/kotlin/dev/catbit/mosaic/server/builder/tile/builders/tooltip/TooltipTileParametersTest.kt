package dev.catbit.mosaic.server.builder.tile.builders.tooltip

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.tooltip.TooltipTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class TooltipTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun tooltipPutsEveryParameterInItsField() = testCase {
        val textValue = given { "text" }
        val positionValue = given { TooltipTileSchema.Position.END }
        val spacingValue = given { 1206 }
        val showCaretValue = given { true }
        val maxWidthValue = given { 1208 }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(1209, 1209, 1209, 1209)) }
        val contentColorValue = given { ColorSchema.Hex("#0004BA") }
        val containerColorValue = given { ColorSchema.Hex("#0004BB") }
        val tonalElevationValue = given { ElevationSchema.Dp(1212) }
        val shadowElevationValue = given { ElevationSchema.Dp(1213) }
        val focusableValue = given { true }
        val enableUserInputValue = given { false }
        val hasActionValue = given { true }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
            single {
                    Tooltip(
                        id = "t",
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        text = textValue,
                        position = positionValue,
                        spacing = spacingValue,
                        showCaret = showCaretValue,
                        maxWidth = maxWidthValue,
                        shape = shapeValue,
                        contentColor = contentColorValue,
                        containerColor = containerColorValue,
                        tonalElevation = tonalElevationValue,
                        shadowElevation = shadowElevationValue,
                        focusable = focusableValue,
                        enableUserInput = enableUserInputValue,
                        hasAction = hasActionValue,
                        events = events,
                        tiles = tiles
                    )
                }
        }

        then {
            assertEquals(TooltipTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    tiles = TileSchemaBuilderScope().apply(tiles).build(),
                    text = textValue,
                    position = positionValue,
                    spacing = spacingValue,
                    showCaret = showCaretValue,
                    maxWidth = maxWidthValue,
                    shape = shapeValue,
                    contentColor = contentColorValue,
                    containerColor = containerColorValue,
                    tonalElevation = tonalElevationValue,
                    shadowElevation = shadowElevationValue,
                    focusable = focusableValue,
                    enableUserInput = enableUserInputValue,
                    hasAction = hasActionValue
                ), result)
        }
    }

    @Test
    fun tooltipWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val textValue = given { "text" }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { Tooltip(id = "t", text = textValue, tiles = tiles) } }

        then {
            assertEquals(TooltipTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    tiles = TileSchemaBuilderScope().apply(tiles).build(),
                    text = textValue,
                    position = tooltipPositionAbove(),
                    spacing = null,
                    showCaret = false,
                    maxWidth = null,
                    shape = null,
                    contentColor = null,
                    containerColor = null,
                    tonalElevation = null,
                    shadowElevation = null,
                    focusable = null,
                    enableUserInput = null,
                    hasAction = null
                ), result)
        }
    }
}
