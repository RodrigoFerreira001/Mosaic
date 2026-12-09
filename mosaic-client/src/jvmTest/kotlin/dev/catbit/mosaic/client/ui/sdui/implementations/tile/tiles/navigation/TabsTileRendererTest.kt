package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.tabs.TabsTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.themeColor
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabDividerSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabIndicatorSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.TabsTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TabsTileRendererTest {

    private val container = Color(0xFF336699)
    private val red = Color(0xFFFF0000)
    private val green = Color(0xFF00FF00)

    private val fixed = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(320), SizeSchema.Behavior.Vertical.Wrap)
    )

    private fun tab(id: String, label: String? = id, icon: String? = null, enabled: Boolean? = null) =
        TabsTileSchema.TabItem(id, label, icon?.let { IconSchema(name = it) }, null, enabled)

    private fun tabs(
        items: List<TabsTileSchema.TabItem> = listOf(tab("A"), tab("B")),
        type: TabsTileSchema.Type = TabsTileSchema.Type.PRIMARY,
        scrollable: Boolean = false,
        containerColor: ColorSchema? = ColorSchema.Hex("#336699"),
        selectedContentColor: ColorSchema? = null,
        unselectedContentColor: ColorSchema? = null,
        indicator: TabIndicatorSchema? = null,
        divider: TabDividerSchema? = null,
        iconPosition: TabsTileSchema.IconPosition? = null,
        edgePadding: Int? = null
    ) = TabsTileSchema(
        id = "tabs",
        events = persistentListOf(
            TriggerEventEventSchema("click_a", EventTriggers.onTabItemClick("A"), null, "target"),
            TriggerEventEventSchema("click_b", EventTriggers.onTabItemClick("B"), null, "target")
        ),
        style = fixed, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        selectedTabId = "A", tabItems = persistentListOf(*items.toTypedArray()), tabType = type, scrollable = scrollable,
        containerColor = containerColor, selectedContentColor = selectedContentColor,
        unselectedContentColor = unselectedContentColor, indicator = indicator, divider = divider,
        iconPosition = iconPosition, edgePadding = edgePadding
    )

    private fun pixels(tile: TabsTileSchema): PixelMap {
        var map: PixelMap? = null
        runComposeUiTest {
            renderTile(TabsTileRenderer, tile, density = 1f)
            mainClock.advanceTimeBy(1_000)
            map = onRoot().captureToImage().toPixelMap()
        }
        return map!!
    }

    private fun PixelMap.bounds(color: Color): IntArray? {
        var left = Int.MAX_VALUE; var top = Int.MAX_VALUE; var right = -1; var bottom = -1
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) {
            left = minOf(left, x); top = minOf(top, y); right = maxOf(right, x); bottom = maxOf(bottom, y)
        }
        return if (right < 0) null else intArrayOf(left, top, right, bottom)
    }

    private fun PixelMap.rowHeight() = assertNotNull(bounds(container)).let { it[3] - it[1] + 1 }

    @Test
    fun theContainerColorOfEveryRowKindIsTheOverriddenOne() {
        listOf(TabsTileSchema.Type.PRIMARY, TabsTileSchema.Type.SECONDARY).forEach { type ->
            listOf(false, true).forEach { scrollable ->
                assertEquals(container, pixels(tabs(type = type, scrollable = scrollable)).at(12, 12), "$type scrollable=$scrollable")
            }
        }
        assertNotEquals(container, pixels(tabs(containerColor = null)).at(12, 12))
    }

    @Test
    fun theIndicatorTakesTheGivenColorAndHeight() {
        listOf(TabsTileSchema.Type.PRIMARY, TabsTileSchema.Type.SECONDARY).forEach { type ->
            val b = assertNotNull(pixels(tabs(type = type, indicator = TabIndicatorSchema(color = ColorSchema.Hex("#FF0000"), height = 7))).bounds(red), type.name)

            assertEquals(7, b[3] - b[1] + 1, type.name)
        }
    }

    @Test
    fun theDividerCanBeHiddenAndRecolored() {
        val outline = themeColor { outlineVariant }

        assertNotNull(pixels(tabs()).bounds(outline))
        assertEquals(null, pixels(tabs(divider = TabDividerSchema(visible = false))).bounds(outline))
        val b = assertNotNull(pixels(tabs(divider = TabDividerSchema(color = ColorSchema.Hex("#00FF00"), thickness = 4))).bounds(green))
        assertEquals(4, b[3] - b[1] + 1)
    }

    @Test
    fun iconPositionStartPutsTheIconAndTheLabelOnOneLine() {
        val items = listOf(tab("A", icon = "home"), tab("B", icon = "search"))

        val top = pixels(tabs(items, iconPosition = TabsTileSchema.IconPosition.TOP)).rowHeight()
        val start = pixels(tabs(items, iconPosition = TabsTileSchema.IconPosition.START)).rowHeight()
        val default = pixels(tabs(items)).rowHeight()

        assertTrue(start < top, "start $start, top $top")
        assertEquals(top, default)
    }

    @Test
    fun theSelectedAndUnselectedContentColorsPaintTheirOwnTabs() {
        val map = pixels(
            tabs(
                selectedContentColor = ColorSchema.Hex("#FF0000"),
                unselectedContentColor = ColorSchema.Hex("#00FF00")
            )
        )

        val selectedTab = assertNotNull(map.bounds(red))
        val unselectedTab = assertNotNull(map.bounds(green))
        assertTrue(selectedTab[0] < unselectedTab[0], "selected tab is the first one")
    }

    @Test
    fun aDisabledTabFiresNothingAndAnEnabledOneDoes() {
        val received = mutableListOf<UIEvent>()
        runComposeUiTest {
            renderTile(TabsTileRenderer, tabs(listOf(tab("A"), tab("B", enabled = false))), onEvent = { received += it }, density = 1f)
            onNodeWithText("B").performClick()
        }
        assertTrue(received.isEmpty(), received.toString())

        runComposeUiTest {
            renderTile(TabsTileRenderer, tabs(), onEvent = { received += it }, density = 1f)
            onNodeWithText("B").performClick()
        }
        assertTrue(received.isNotEmpty())
    }

    @Test
    fun theEdgePaddingMovesTheFirstTabOfAScrollableRow() {
        fun firstTabLeft(padding: Int?) = assertNotNull(
            pixels(tabs(scrollable = true, edgePadding = padding, indicator = TabIndicatorSchema(color = ColorSchema.Hex("#FF0000")))).bounds(red)
        )[0]

        assertTrue(firstTabLeft(100) > firstTabLeft(0) + 50)
    }
}
