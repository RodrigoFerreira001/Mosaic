package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.fab

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.clickablePixels
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.wrapStyle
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
class FloatingActionButtonTileRendererTest : PlatformUiTest() {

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

    private fun pixelsOfEach(vararg tiles: FloatingActionButtonTileSchema, verify: (List<PixelMap>) -> Unit) = runComposeUiTest {
        val show = renderTile(FloatingActionButtonTileRenderer, tiles.first())
        verify(tiles.map { show(it); clickablePixels() })
    }

    private fun PixelMap.contains(color: Color) =
        (0 until width).any { x -> (0 until height).any { y -> at(x, y) == color } }

    private val sizes = FloatingActionButtonTileSchema.Size.entries

    @Test
    fun containerColorAppliesToEverySize() = pixelsOfEach(
        *sizes.map { fab(size = it, containerColor = red) }.toTypedArray()
    ) { captures ->
        sizes.zip(captures).forEach { (size, pixels) ->
            assertEquals(redColor, pixels.at(3, pixels.height / 2), size.name)
        }
    }

    @Test
    fun withoutAContainerColorTheDefaultIsKept() = pixelsOfEach(fab()) { (pixels) ->
        assertEquals(themeColor { primaryContainer }, pixels.at(3, pixels.height / 2))
    }

    @Test
    fun aContainerColorAloneGetsTheContrastingContentColor() = pixelsOfEach(
        fab(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SECONDARY_CONTAINER))
    ) { (pixels) ->
        val onContainer = themeColor { onSecondaryContainer }
        assertNotEquals(Color.White, onContainer)
        assertTrue(pixels.contains(onContainer), "the icon should be drawn in onSecondaryContainer")
    }

    @Test
    fun anExplicitContentColorWins() = pixelsOfEach(
        fab(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SECONDARY_CONTAINER), contentColor = red)
    ) { (pixels) ->
        assertTrue(pixels.contains(redColor), "the icon should be drawn in the explicit color")
        assertFalse(pixels.contains(themeColor { onSecondaryContainer }))
    }

    @Test
    fun shapeAppliesToEverySizeAndEachKeepsItsOwnDefault() = pixelsOfEach(
        *sizes.flatMap { listOf(fab(size = it, containerColor = red, shape = ShapeSchema.Rectangle), fab(size = it, containerColor = red)) }.toTypedArray(),
        fab(size = FloatingActionButtonTileSchema.Size.DEFAULT),
        fab(size = FloatingActionButtonTileSchema.Size.LARGE)
    ) { captures ->
        sizes.zip(captures.chunked(2)).forEach { (size, pair) ->
            val (rectangle, default) = pair
            assertEquals(redColor, rectangle.at(3, 3), size.name)
            assertNotEquals(redColor, default.at(3, 3), size.name)
        }
        val (small, large) = captures.takeLast(2)
        assertTrue(small.width < large.width)
    }

    @Test
    fun anElevationSchemaRendersTheFab() = pixelsOfEach(
        fab(
            containerColor = red,
            elevation = FloatingActionButtonElevationSchema(
                defaultElevation = ElevationSchema.Dp(0),
                hoveredElevation = ElevationSchema.Level(ElevationSchema.Level.Value.LEVEL_5)
            )
        )
    ) { (pixels) ->
        assertEquals(redColor, pixels.at(3, pixels.height / 2))
    }

    @Test
    fun aTapFiresTheOnClickTrigger() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val event = TriggerEventEventSchema("e", EventTriggers.onClick(), null, "target")

        renderTile(FloatingActionButtonTileRenderer, fab(events = listOf(event)), onEvent = { received += it })
        onNode(hasClickAction()).performClick()

        val fired = received.single() as UIEvent.EventSchemaHolderUIEvent
        assertEquals(listOf<EventSchema>(event), fired.events.toList())
    }
}
