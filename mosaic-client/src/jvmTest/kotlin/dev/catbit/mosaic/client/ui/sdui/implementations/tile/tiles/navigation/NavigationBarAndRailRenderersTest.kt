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
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.navigation_bar.NavigationBarTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.navigation_rail.NavigationRailTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.navigation_rail.NavigationRailTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.themeColor
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationBarItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationRailTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import org.koin.dsl.koinApplication
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NavigationBarAndRailRenderersTest {

    private val container = Color(0xFF336699)
    private val red = Color(0xFFFF0000)
    private val green = Color(0xFF00FF00)

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(BoxTileSchema::class to BoxTileRenderer)

    private fun hex(c: Color) = "#" + ((c.value shr 32).toInt() and 0xFFFFFF).toString(16).padStart(6, '0')

    private fun swatch(id: String, color: Color) = BoxTileSchema(
        id = id, tiles = persistentListOf(), events = null,
        style = StyleSchema(
            size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(20), SizeSchema.Behavior.Vertical.Fixed(20)),
            background = BackgroundSchema.SolidColor(ColorSchema.Hex(hex(color)))
        ),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private val fixed = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(300), SizeSchema.Behavior.Vertical.Wrap)
    )

    private val tall = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Fixed(400))
    )

    private fun events(): List<EventSchema> = listOf(
        TriggerEventEventSchema("click_a", EventTriggers.onNavigationBarItemClick("a"), null, "target"),
        TriggerEventEventSchema("click_b", EventTriggers.onNavigationBarItemClick("b"), null, "target")
    )

    private fun item(id: String, label: String, icon: String = "home", enabled: Boolean? = null, badge: String? = null, selectedIcon: String? = null) =
        NavigationBarTileSchema.NavigationBarItem(id, IconSchema(name = icon), label, enabled, badge, selectedIcon?.let { IconSchema(name = it) })

    private fun bar(
        selected: String = "a",
        items: List<NavigationBarTileSchema.NavigationBarItem> = listOf(item("a", "Home"), item("b", "Search", "search")),
        containerColor: ColorSchema? = ColorSchema.Hex("#336699"),
        colors: NavigationBarItemColorsSchema? = null,
        alwaysShowLabel: Boolean? = null
    ) = NavigationBarTileSchema(
        id = "bar", events = persistentListOf(*events().toTypedArray()), style = fixed, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, items = persistentListOf(*items.toTypedArray()),
        selectedItemId = selected, containerColor = containerColor, colors = colors, alwaysShowLabel = alwaysShowLabel
    )

    private fun railItem(id: String, label: String) = NavigationRailTileSchema.NavigationRailItem(id, IconSchema(name = "home"), label)

    private fun rail(header: TileSchema? = null, footer: TileSchema? = null) = NavigationRailTileSchema(
        id = "rail", events = null, style = tall, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, items = persistentListOf(railItem("a", "Home")),
        selectedItemId = "a", header = header, footer = footer
    )

    private fun <T : TileSchema> pixels(renderer: TileRenderer<T>, tile: T): PixelMap {
        var map: PixelMap? = null
        runComposeUiTest {
            renderTile(renderer, tile, childRenderers = childRenderers, density = 1f)
            map = onRoot().captureToImage().toPixelMap()
        }
        return map!!
    }

    private fun PixelMap.has(color: Color): Boolean {
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) return true
        return false
    }

    private fun PixelMap.same(other: PixelMap): Boolean {
        if (width != other.width || height != other.height) return false
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) != other.at(x, y)) return false
        return true
    }

    @Test
    fun theContainerColorOfTheBarIsTheOverriddenOne() {
        assertEquals(container, pixels(NavigationBarTileRenderer, bar()).at(12, 12))
        assertNotEquals(container, pixels(NavigationBarTileRenderer, bar(containerColor = null)).at(12, 12))
    }

    @Test
    fun theSelectedIndicatorTakesTheGivenColorAndOnlyThen() {
        val colors = NavigationBarItemColorsSchema(indicatorColor = ColorSchema.Hex("#FF0000"))

        assertTrue(pixels(NavigationBarTileRenderer, bar(colors = colors)).has(red))
        assertTrue(!pixels(NavigationBarTileRenderer, bar()).has(red))
    }

    @Test
    fun alwaysShowLabelDecidesWhetherAnUnselectedItemShowsItsLabel() {
        val hidden = pixels(NavigationBarTileRenderer, bar(alwaysShowLabel = false))
        val shown = pixels(NavigationBarTileRenderer, bar(alwaysShowLabel = true))
        val default = pixels(NavigationBarTileRenderer, bar())

        assertTrue(!hidden.same(shown))
        assertTrue(shown.same(default))
    }

    @Test
    fun theTextBadgeIsShownAndTheDotBadgeUsesTheErrorColor() {
        val error = themeColor { error }

        runComposeUiTest {
            renderTile(NavigationBarTileRenderer, bar(items = listOf(item("a", "Home", badge = "3"))), childRenderers = childRenderers, density = 1f)
            onNodeWithText("3", useUnmergedTree = true).assertExists()
        }
        assertTrue(pixels(NavigationBarTileRenderer, bar(items = listOf(item("a", "Home", badge = "")))).has(error))
        assertTrue(!pixels(NavigationBarTileRenderer, bar(items = listOf(item("a", "Home")))).has(error))
    }

    @Test
    fun theSelectedIconReplacesTheIconOnlyWhileSelected() {
        val plain = listOf(item("a", "Home"), item("b", "Search", "search"))
        val withSelected = listOf(item("a", "Home", selectedIcon = "star"), item("b", "Search", "search"))

        assertTrue(!pixels(NavigationBarTileRenderer, bar("a", withSelected)).same(pixels(NavigationBarTileRenderer, bar("a", plain))))
        assertTrue(pixels(NavigationBarTileRenderer, bar("b", withSelected)).same(pixels(NavigationBarTileRenderer, bar("b", plain))))
    }

    @Test
    fun aDisabledItemFiresNothingAndAnEnabledOneDoes() {
        val received = mutableListOf<UIEvent>()
        runComposeUiTest {
            renderTile(
                NavigationBarTileRenderer,
                bar(items = listOf(item("a", "Home"), item("b", "Search", "search", enabled = false))),
                onEvent = { received += it }, childRenderers = childRenderers, density = 1f
            )
            onNodeWithText("Search").performClick()
        }
        assertTrue(received.isEmpty(), received.toString())

        runComposeUiTest {
            renderTile(
                NavigationBarTileRenderer,
                bar(items = listOf(item("a", "Home"), item("b", "Search", "search"))),
                onEvent = { received += it }, childRenderers = childRenderers, density = 1f
            )
            onNodeWithText("Search").performClick()
        }
        assertTrue(received.isNotEmpty())
    }

    @Test
    fun theRailShowsItsHeaderAndItsFooterAsDifferentTiles() {
        val both = pixels(NavigationRailTileRenderer, rail(header = swatch("header", red), footer = swatch("footer", green)))
        val footerOnly = pixels(NavigationRailTileRenderer, rail(footer = swatch("footer", green)))
        val headerOnly = pixels(NavigationRailTileRenderer, rail(header = swatch("header", red)))

        assertTrue(both.has(red) && both.has(green))
        assertTrue(footerOnly.has(green) && !footerOnly.has(red))
        assertTrue(headerOnly.has(red) && !headerOnly.has(green))
    }

    @Test
    fun theRailHolderKeepsHeaderAndFooterAsDistinctChildren() {
        val scope = BuilderScope(
            tileHolderBuilderManager = TileHolderBuilderManager(
                mapOf(NavigationRailTileSchema::class to NavigationRailTileHolderBuilder, BoxTileSchema::class to BoxTileHolderBuilder)
            ),
            eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
            serializer = MosaicSerializer(),
            koinScope = koinApplication { }.koin.createScope<Any>("rail-holder-test")
        )

        fun holderOf(tile: NavigationRailTileSchema) = with(scope) { with(NavigationRailTileHolderBuilder) { build(tile) } }

        val both = holderOf(rail(swatch("header", red), swatch("footer", green)))
        assertEquals("header", both.getTileHolder("header")?.id)
        assertEquals("footer", both.getTileHolder("footer")?.id)
        assertEquals("header", both.get().header?.id)
        assertEquals("footer", both.get().footer?.id)

        val footerOnly = holderOf(rail(footer = swatch("footer", green)))
        assertEquals("footer", footerOnly.get().footer?.id)
        assertNull(footerOnly.get().header)
        assertNotNull(footerOnly.getTileHolder("footer"))
    }
}
