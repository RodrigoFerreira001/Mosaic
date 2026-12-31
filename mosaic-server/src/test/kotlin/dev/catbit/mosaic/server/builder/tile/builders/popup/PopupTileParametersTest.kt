package dev.catbit.mosaic.server.builder.tile.builders.popup

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.popup.PopupTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.placement.alignToTopStart
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class PopupTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun popupPutsEveryParameterInItsField() = testCase {
        val expandedValue = given { true }
        val alignmentValue = given { AlignmentSchema.TwoDimensional.BottomEnd }
        val offsetXValue = given { 1045 }
        val offsetYValue = given { 1046 }
        val focusableValue = given { true }
        val dismissOnBackPressValue = given { false }
        val dismissOnClickOutsideValue = given { false }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }
        val popupTiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "popupTiles", text = "popupTiles") } }

        val result = whenever {
            single {
                    Popup(
                        id = "t",
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        expanded = expandedValue,
                        alignment = alignmentValue,
                        offsetX = offsetXValue,
                        offsetY = offsetYValue,
                        focusable = focusableValue,
                        dismissOnBackPress = dismissOnBackPressValue,
                        dismissOnClickOutside = dismissOnClickOutsideValue,
                        events = events,
                        tiles = tiles,
                        popupTiles = popupTiles
                    )
                }
        }

        then {
            assertEquals(PopupTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    tiles = TileSchemaBuilderScope().apply(tiles).build(),
                    popupTiles = TileSchemaBuilderScope().apply(popupTiles).build(),
                    expanded = expandedValue,
                    alignment = alignmentValue,
                    offsetX = offsetXValue,
                    offsetY = offsetYValue,
                    focusable = focusableValue,
                    dismissOnBackPress = dismissOnBackPressValue,
                    dismissOnClickOutside = dismissOnClickOutsideValue
                ), result)
        }
    }

    @Test
    fun popupWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }
        val popupTiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "popupTiles", text = "popupTiles") } }

        val result = whenever { single { Popup(id = "t", tiles = tiles, popupTiles = popupTiles) } }

        then {
            assertEquals(PopupTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    tiles = TileSchemaBuilderScope().apply(tiles).build(),
                    popupTiles = TileSchemaBuilderScope().apply(popupTiles).build(),
                    expanded = false,
                    alignment = alignToTopStart(),
                    offsetX = 0,
                    offsetY = 0,
                    focusable = false,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                ), result)
        }
    }
}
