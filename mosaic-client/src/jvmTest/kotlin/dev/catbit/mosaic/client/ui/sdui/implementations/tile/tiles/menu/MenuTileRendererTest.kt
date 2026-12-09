package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.menu

import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.menu.MenuTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.menu.MenuTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MenuTileRendererTest {

    private val container = Color(0xFF336699)
    private val red = Color(0xFFFF0000)

    private fun menu(
        offsetX: Int? = null,
        offsetY: Int? = null,
        dismissOnClickOutside: Boolean? = null,
        shape: ShapeSchema? = null,
        containerColor: ColorSchema? = ColorSchema.Hex("#336699"),
        colors: MenuItemColorsSchema? = null,
        contentPadding: PaddingSchema? = null,
        bEnabled: Boolean? = null
    ) = MenuTileSchema(
        id = "menu",
        events = persistentListOf(
            TriggerEventEventSchema("a", EventTriggers.onMenuItemClick("a"), null, "target"),
            TriggerEventEventSchema("b", EventTriggers.onMenuItemClick("b"), null, "target")
        ),
        style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        tiles = persistentListOf(), expanded = true,
        items = persistentListOf(
            MenuTileSchema.MenuItem("a", "Alpha"),
            MenuTileSchema.MenuItem("b", "Beta", enabled = bEnabled)
        ),
        offsetX = offsetX, offsetY = offsetY, dismissOnClickOutside = dismissOnClickOutside,
        shape = shape, containerColor = containerColor, colors = colors, contentPadding = contentPadding
    )

    private fun fired(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }

    private fun ComposeUiTest.popup(): SemanticsNodeInteraction = onNode(isPopup())

    private fun PixelMap.has(color: Color): Boolean {
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) return true
        return false
    }

    private fun itemBounds(tile: MenuTileSchema): Rect {
        var bounds: Rect? = null
        runComposeUiTest {
            renderTile(MenuTileRenderer, tile, density = 1f)
            bounds = onNodeWithText("Alpha", useUnmergedTree = true).fetchSemanticsNode().boundsInWindow
        }
        return bounds!!
    }

    @Test
    fun theDropdownTakesTheOverriddenContainerColor() {
        runComposeUiTest {
            renderTile(MenuTileRenderer, menu(), density = 1f)
            assertTrue(popup().captureToImage().toPixelMap().has(container))
        }
        runComposeUiTest {
            renderTile(MenuTileRenderer, menu(containerColor = null), density = 1f)
            assertTrue(!popup().captureToImage().toPixelMap().has(container))
        }
    }

    @Test
    fun theOffsetMovesTheDropdownFromItsAnchor() {
        val plain = itemBounds(menu())
        val moved = itemBounds(menu(offsetX = 24, offsetY = 100))

        assertEquals(24f, moved.left - plain.left, 1f, "x: plain $plain moved $moved")
        assertTrue(moved.top - plain.top >= 50f, "y: plain $plain moved $moved")
    }

    @Test
    fun theContentPaddingMovesTheItemContent() {
        val plain = itemBounds(menu())
        val padded = itemBounds(menu(contentPadding = PaddingSchema(top = 0, end = 0, bottom = 0, start = 40)))

        assertTrue(padded.left > plain.left + 20, "padded ${padded.left} vs ${plain.left}")
    }

    @Test
    fun aDisabledItemFiresNothingAndAnEnabledOneDoes() {
        val received = mutableListOf<UIEvent>()
        runComposeUiTest {
            renderTile(MenuTileRenderer, menu(bEnabled = false), onEvent = { received += it }, density = 1f)
            onNodeWithText("Beta").performClick()
        }
        assertTrue(fired(received).isEmpty(), received.toString())

        runComposeUiTest {
            renderTile(MenuTileRenderer, menu(), onEvent = { received += it }, density = 1f)
            onNodeWithText("Beta").performClick()
        }
        assertEquals(listOf("b"), fired(received).map { it.id })
    }

    @Test
    fun theItemTextColorFollowsTheItemColors() {
        runComposeUiTest {
            renderTile(
                MenuTileRenderer,
                menu(colors = MenuItemColorsSchema(textColor = ColorSchema.Hex("#FF0000"))),
                density = 1f
            )
            assertNotNull(popup().captureToImage().toPixelMap().takeIf { it.has(red) })
        }
    }

    @Test
    fun theShapeDecidesWhetherTheCornerPixelIsFilled() {
        fun corner(shape: ShapeSchema?): Color {
            var color = Color.Unspecified
            runComposeUiTest {
                renderTile(MenuTileRenderer, menu(shape = shape), density = 1f)
                val map = popup().captureToImage().toPixelMap()
                var left = Int.MAX_VALUE; var top = Int.MAX_VALUE
                for (y in 0 until map.height) for (x in 0 until map.width) if (map.at(x, y) == container) {
                    left = minOf(left, x); top = minOf(top, y)
                }
                color = map.at(left, top)
            }
            return color
        }

        assertEquals(container, corner(ShapeSchema.Rectangle))
    }

    @Test
    fun aTapOutsideDismissesTheMenuUnlessItIsTurnedOff() {
        fun dismissals(dismissOnClickOutside: Boolean?): Int {
            val received = mutableListOf<UIEvent>()
            runComposeUiTest {
                renderTile(MenuTileRenderer, menu(dismissOnClickOutside = dismissOnClickOutside), onEvent = { received += it }, density = 1f)
                onAllNodes(isRoot())[0].performTouchInput { click(Offset(2f, 2f)) }
                waitForIdle()
            }
            return received.count { it.toString().contains("OnToggleMenu") }
        }

        assertTrue(dismissals(null) > 0, "dismissed by default")
        assertEquals(0, dismissals(false))
    }
}
