package dev.catbit.mosaic.server.builder.tile.builders.menu

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.menu.MenuTileSchema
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

class MenuTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun menuPutsEveryParameterInItsField() = testCase {
        val expandedValue = given { true }
        val offsetXValue = given { 899 }
        val offsetYValue = given { 900 }
        val focusableValue = given { false }
        val dismissOnBackPressValue = given { true }
        val dismissOnClickOutsideValue = given { false }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(904, 904, 904, 904)) }
        val containerColorValue = given { ColorSchema.Hex("#000389") }
        val tonalElevationValue = given { ElevationSchema.Dp(906) }
        val shadowElevationValue = given { ElevationSchema.Dp(907) }
        val borderValue = given { BorderStrokeSchema(color = ColorSchema.Hex("#00038C"), thickness = 908) }
        val colorsValue = given { MenuItemColorsSchema(textColor = ColorSchema.Hex("#00038D")) }
        val contentPaddingValue = given { PaddingSchema(top = 910, end = 1910, bottom = 2910, start = 3910) }
        val items: MenuItemSchemaBuilderScope.() -> Unit = given { { addMenuItem(id = "menuA", label = "Menu A") } }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
            single {
                    Menu(
                        id = "t",
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        expanded = expandedValue,
                        offsetX = offsetXValue,
                        offsetY = offsetYValue,
                        focusable = focusableValue,
                        dismissOnBackPress = dismissOnBackPressValue,
                        dismissOnClickOutside = dismissOnClickOutsideValue,
                        shape = shapeValue,
                        containerColor = containerColorValue,
                        tonalElevation = tonalElevationValue,
                        shadowElevation = shadowElevationValue,
                        border = borderValue,
                        colors = colorsValue,
                        contentPadding = contentPaddingValue,
                        items = items,
                        events = events,
                        tiles = tiles
                    )
                }
        }

        then {
            assertEquals(MenuTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    tiles = TileSchemaBuilderScope().apply(tiles).build(),
                    items = MenuItemSchemaBuilderScope().apply(items).build(),
                    expanded = expandedValue,
                    offsetX = offsetXValue,
                    offsetY = offsetYValue,
                    focusable = focusableValue,
                    dismissOnBackPress = dismissOnBackPressValue,
                    dismissOnClickOutside = dismissOnClickOutsideValue,
                    shape = shapeValue,
                    containerColor = containerColorValue,
                    tonalElevation = tonalElevationValue,
                    shadowElevation = shadowElevationValue,
                    border = borderValue,
                    colors = colorsValue,
                    contentPadding = contentPaddingValue
                ), result)
        }
    }

    @Test
    fun menuWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val items: MenuItemSchemaBuilderScope.() -> Unit = given { { addMenuItem(id = "menuA", label = "Menu A") } }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { Menu(id = "t", items = items, tiles = tiles) } }

        then {
            assertEquals(MenuTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    tiles = TileSchemaBuilderScope().apply(tiles).build(),
                    items = MenuItemSchemaBuilderScope().apply(items).build(),
                    expanded = false,
                    offsetX = null,
                    offsetY = null,
                    focusable = null,
                    dismissOnBackPress = null,
                    dismissOnClickOutside = null,
                    shape = null,
                    containerColor = null,
                    tonalElevation = null,
                    shadowElevation = null,
                    border = null,
                    colors = null,
                    contentPadding = null
                ), result)
        }
    }
}
