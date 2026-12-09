package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.fab

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.clickablePixels
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.redColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.themeColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class FloatingActionButtonTileRendererTest {

    private val red = ColorSchema.Hex("#FF0000")

    private fun fab(
        size: FloatingActionButtonTileSchema.Size = FloatingActionButtonTileSchema.Size.MEDIUM,
        shape: ShapeSchema? = null,
        containerColor: ColorSchema? = null,
        contentColor: ColorSchema? = null,
        elevation: FloatingActionButtonElevationSchema? = null,
        events: List<EventSchema>? = null
    ) = FloatingActionButtonTileSchema(
        id = "fab",
        events = events?.let { persistentListOf(*it.toTypedArray()) },
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        icon = IconSchema(name = "add", size = 24),
        size = size,
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        elevation = elevation
    )

    private fun pixelsOf(tile: FloatingActionButtonTileSchema): PixelMap {
        lateinit var pixels: PixelMap
        runComposeUiTest {
            renderTile(FloatingActionButtonTileRenderer, tile)
            pixels = clickablePixels()
        }
        return pixels
    }

    private fun PixelMap.contains(color: Color) =
        (0 until width).any { x -> (0 until height).any { y -> at(x, y) == color } }

    @Test
    fun containerColorAppliesToEverySize() {
        FloatingActionButtonTileSchema.Size.entries.forEach { size ->
            val pixels = pixelsOf(fab(size = size, containerColor = red))

            assertEquals(redColor, pixels.at(3, pixels.height / 2), size.name)
        }
    }

    @Test
    fun withoutAContainerColorTheDefaultIsKept() {
        val default = themeColor { primaryContainer }
        val pixels = pixelsOf(fab())

        assertEquals(default, pixels.at(3, pixels.height / 2))
    }

    @Test
    fun aContainerColorAloneGetsTheContrastingContentColor() {
        val onContainer = themeColor { onSecondaryContainer }
        val pixels = pixelsOf(fab(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SECONDARY_CONTAINER)))

        assertNotEquals(Color.White, onContainer)
        assertTrue(pixels.contains(onContainer), "the icon should be drawn in onSecondaryContainer")
    }

    @Test
    fun anExplicitContentColorWins() {
        val onContainer = themeColor { onSecondaryContainer }
        val pixels = pixelsOf(
            fab(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SECONDARY_CONTAINER), contentColor = red)
        )

        assertTrue(pixels.contains(redColor), "the icon should be drawn in the explicit color")
        assertFalse(pixels.contains(onContainer))
    }

    @Test
    fun shapeAppliesToEverySizeAndEachKeepsItsOwnDefault() {
        FloatingActionButtonTileSchema.Size.entries.forEach { size ->
            val rectangle = pixelsOf(fab(size = size, containerColor = red, shape = ShapeSchema.Rectangle))
            val default = pixelsOf(fab(size = size, containerColor = red))

            assertEquals(redColor, rectangle.at(3, 3), size.name)
            assertNotEquals(redColor, default.at(3, 3), size.name)
        }
        val small = pixelsOf(fab(size = FloatingActionButtonTileSchema.Size.DEFAULT))
        val large = pixelsOf(fab(size = FloatingActionButtonTileSchema.Size.LARGE))
        assertTrue(small.width < large.width)
    }

    @Test
    fun anElevationSchemaRendersTheFab() {
        val pixels = pixelsOf(
            fab(
                containerColor = red,
                elevation = FloatingActionButtonElevationSchema(
                    defaultElevation = ElevationSchema.Dp(0),
                    hoveredElevation = ElevationSchema.Level(ElevationSchema.Level.Value.LEVEL_5)
                )
            )
        )

        assertEquals(redColor, pixels.at(3, pixels.height / 2))
    }

    @Test
    fun aTapFiresTheOnClickTrigger() {
        val received = mutableListOf<UIEvent>()
        val event = TriggerEventEventSchema("e", EventTriggers.onClick(), null, "target")

        runComposeUiTest {
            renderTile(FloatingActionButtonTileRenderer, fab(events = listOf(event)), onEvent = { received += it })
            onNode(hasClickAction()).performClick()
        }

        val fired = received.single() as UIEvent.EventSchemaHolderUIEvent
        assertEquals(listOf<EventSchema>(event), fired.events.toList())
    }
}
