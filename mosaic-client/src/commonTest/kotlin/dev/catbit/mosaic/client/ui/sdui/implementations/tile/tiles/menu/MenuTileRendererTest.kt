package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.menu

import dev.catbit.mosaic.client.test.support.tapOutsidePopup
import androidx.compose.ui.unit.toSize
import dev.catbit.mosaic.client.test.support.tileTest
import dev.catbit.mosaic.client.test.support.TileSwitcher
import kotlinx.coroutines.test.TestResult
import dev.catbit.mosaic.client.test.PlatformUiTest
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
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.menu.MenuTileEvents
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.wrapStyle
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
class MenuTileRendererTest : PlatformUiTest() {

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

    private suspend fun TileSwitcher<MenuTileSchema>.itemBounds(tile: MenuTileSchema) =
        withTile(tile) {
            val node = onNodeWithText("Alpha", useUnmergedTree = true).fetchSemanticsNode()
            Rect(node.positionOnScreen, node.size.toSize())
        }

    private fun menuTest(onEvent: (UIEvent) -> Unit = {}, block: suspend TileSwitcher<MenuTileSchema>.() -> Unit) =
        tileTest(MenuTileRenderer, onEvent = onEvent, density = 1f, block = block)

    @Test
    fun theDropdownTakesTheOverriddenContainerColor() = menuTest {
        show(menu())
        assertTrue(popup().captureToImage().toPixelMap().has(container))

        show(menu(containerColor = null))
        assertTrue(!popup().captureToImage().toPixelMap().has(container))
    }

    @Test
    fun theOffsetMovesTheDropdownFromItsAnchor() = menuTest {
        val plain = itemBounds(menu())
        val moved = itemBounds(menu(offsetX = 24, offsetY = 100))

        assertEquals(24f, moved.left - plain.left, 1f, "x: plain $plain moved $moved")
        assertTrue(moved.top - plain.top >= 50f, "y: plain $plain moved $moved")
    }

    @Test
    fun theContentPaddingMovesTheItemContent() = menuTest {
        val plain = itemBounds(menu())
        val padded = itemBounds(menu(contentPadding = PaddingSchema(top = 0, end = 0, bottom = 0, start = 40)))

        assertTrue(padded.left > plain.left + 20, "padded ${padded.left} vs ${plain.left}")
    }

    @Test
    fun aDisabledItemFiresNothingAndAnEnabledOneDoes(): TestResult {
        val received = mutableListOf<UIEvent>()

        return menuTest(onEvent = { received += it }) {
            show(menu(bEnabled = false))
            onNodeWithText("Beta").performClick()
            waitForIdle()
            assertTrue(fired(received).isEmpty(), received.toString())

            show(menu())
            onNodeWithText("Beta").performClick()
            waitForIdle()
            assertEquals(listOf("b"), fired(received).map { it.id })
        }
    }

    @Test
    fun theItemTextColorFollowsTheItemColors() = runComposeUiTest {
        renderTile(
            MenuTileRenderer,
            menu(colors = MenuItemColorsSchema(textColor = ColorSchema.Hex("#FF0000"))),
            density = 1f
        )
        assertNotNull(popup().captureToImage().toPixelMap().takeIf { it.has(red) })
        waitForIdle()
    }

    @Test
    fun theShapeDecidesWhetherTheCornerPixelIsFilled() = menuTest {
        show(menu(shape = ShapeSchema.Rectangle))
        val map = popup().captureToImage().toPixelMap()
        val filled = (0 until map.height).flatMap { y -> (0 until map.width).filter { x -> map.at(x, y) == container }.map { x -> x to y } }

        assertEquals(container, map.at(filled.minOf { it.first }, filled.minOf { it.second }))
    }

    @Test
    fun aTapOutsideDismissesTheMenuUnlessItIsTurnedOff(): TestResult {
        val received = mutableListOf<UIEvent>()

        return menuTest(onEvent = { received += it }) {
            suspend fun dismissals(dismissOnClickOutside: Boolean?): Int {
                received.clear()
                show(menu(dismissOnClickOutside = dismissOnClickOutside))
                tapOutsidePopup(Offset(2f, 2f))
                waitForIdle()
                return received.count { it.toString().contains("OnToggleMenu") }
            }

            assertTrue(dismissals(null) > 0, "dismissed by default")
            assertEquals(0, dismissals(false))
        }
    }
}
