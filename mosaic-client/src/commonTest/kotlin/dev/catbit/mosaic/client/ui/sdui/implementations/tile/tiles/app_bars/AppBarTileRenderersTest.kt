package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars

import dev.catbit.mosaic.client.test.support.anyTileRenderer
import dev.catbit.mosaic.client.test.support.tileTest
import dev.catbit.mosaic.client.test.support.TileSwitcher
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.bottom_app_bar.BottomAppBarTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.top_app_bar.TopAppBarTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.top_app_bar.TopAppBarTileRenderer
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TopAppBarColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.BottomAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import org.koin.dsl.koinApplication
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AppBarTileRenderersTest : PlatformUiTest() {

    private val container = Color(0xFF336699)
    private val red = Color(0xFFFF0000)
    private val green = Color(0xFF00FF00)

    private val everyInsets = listOf<WindowInsetsSchema>(
        WindowInsetsSchema.SystemBars, WindowInsetsSchema.CaptionBar, WindowInsetsSchema.StatusBar,
        WindowInsetsSchema.NavigationBar, WindowInsetsSchema.Ime, WindowInsetsSchema.DisplayCutout,
        WindowInsetsSchema.Waterfall
    )

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(BoxTileSchema::class to BoxTileRenderer)

    private fun swatch(id: String, color: Color) = BoxTileSchema(
        id = id, tiles = persistentListOf(), events = null,
        style = StyleSchema(
            size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(20), SizeSchema.Behavior.Vertical.Fixed(20)),
            background = BackgroundSchema.SolidColor(ColorSchema.Hex(hex(color)))
        ),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun hex(c: Color) = "#" + ((c.value shr 32).toInt() and 0xFFFFFF).toString(16).padStart(6, '0')

    private val barStyle = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(300), SizeSchema.Behavior.Vertical.Wrap)
    )

    private val containerColors = TopAppBarColorsSchema(containerColor = ColorSchema.Hex("#336699"))

    private fun top(
        style: TopAppBarTileSchema.TopAppBarStyle = TopAppBarTileSchema.TopAppBarStyle.DEFAULT,
        colors: TopAppBarColorsSchema? = containerColors,
        containerInsets: WindowInsetsSchema? = null,
        expandedHeight: Int? = null,
        collapsedHeight: Int? = null,
        contentPadding: PaddingSchema? = null,
        subtitle: TileSchema? = null,
        titleHorizontalAlignment: AlignmentSchema.Horizontal? = null
    ) = TopAppBarTileSchema(
        id = "top", events = null, style = barStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, title = swatch("title", red), barStyle = style,
        colors = colors, containerInsets = containerInsets, expandedHeight = expandedHeight,
        collapsedHeight = collapsedHeight, contentPadding = contentPadding, subtitle = subtitle,
        titleHorizontalAlignment = titleHorizontalAlignment
    )

    private fun bottom(
        containerColor: ColorSchema? = ColorSchema.Hex("#336699"),
        contentPadding: PaddingSchema? = null,
        containerInsets: WindowInsetsSchema? = null
    ) = BottomAppBarTileSchema(
        id = "bottom", events = null, style = barStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, actions = persistentListOf(swatch("action", red)),
        containerColor = containerColor, contentPadding = contentPadding, containerInsets = containerInsets
    )

    private suspend fun TileSwitcher<TileSchema>.pixels(tile: TileSchema) = withTile(tile) { onRoot().captureToImage().toPixelMap() }

    private fun barTest(block: suspend TileSwitcher<TileSchema>.() -> Unit) =
        tileTest(anyTileRenderer, childRenderers = barRenderers, density = 1f, block = block)

    private val barRenderers = childRenderers + mapOf(
        TopAppBarTileSchema::class to TopAppBarTileRenderer,
        BottomAppBarTileSchema::class to BottomAppBarTileRenderer
    )

    private fun PixelMap.bounds(color: Color): IntArray? {
        var left = Int.MAX_VALUE; var top = Int.MAX_VALUE; var right = -1; var bottom = -1
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) {
            left = minOf(left, x); top = minOf(top, y); right = maxOf(right, x); bottom = maxOf(bottom, y)
        }
        return if (right < 0) null else intArrayOf(left, top, right, bottom)
    }

    private fun PixelMap.barHeight() = assertNotNull(bounds(container)).let { it[3] - it[1] + 1 }

    @Test
    fun theContainerColorOfEveryTopBarStyleIsTheOverriddenOne() = barTest {
        TopAppBarTileSchema.TopAppBarStyle.entries.forEach { style ->
            with(pixels(top(style))) { assertEquals(container, at(12, 12), style.name) }
        }
        with(pixels(top(colors = null))) { assertTrue(at(12, 12) != container) }
    }

    @Test
    fun theExpandedHeightSetsTheHeightOfEveryStyle() = barTest {
        TopAppBarTileSchema.TopAppBarStyle.entries.forEach { style ->
            with(pixels(top(style, expandedHeight = 200))) { assertEquals(200, barHeight(), style.name) }
        }
    }

    @Test
    fun theCollapsedHeightIsIgnoredByTheSmallBars() = barTest {
        var plain = 0
        with(pixels(top(TopAppBarTileSchema.TopAppBarStyle.DEFAULT))) { plain = barHeight() }

        with(pixels(top(TopAppBarTileSchema.TopAppBarStyle.DEFAULT, collapsedHeight = 20))) {
            assertEquals(plain, barHeight())
        }
    }

    @Test
    fun theContentPaddingMovesTheTitleOfTheSmallBarsOnly() = barTest {
        var plain = 0
        with(pixels(top())) { plain = assertNotNull(bounds(red))[0] }
        val padding = PaddingSchema(top = 0, end = 0, bottom = 0, start = 60)

        with(pixels(top(contentPadding = padding))) {
            assertTrue(assertNotNull(bounds(red))[0] >= plain + 50, "padded title starts at ${bounds(red)?.get(0)}, plain at $plain")
        }
        with(pixels(top(TopAppBarTileSchema.TopAppBarStyle.MEDIUM))) { plain = assertNotNull(bounds(red))[0] }
        with(pixels(top(TopAppBarTileSchema.TopAppBarStyle.MEDIUM, contentPadding = padding))) {
            assertEquals(plain, assertNotNull(bounds(red))[0])
        }
    }

    @Test
    fun theSubtitleIsDrawnUnderTheTitle() = barTest {
        with(pixels(top(subtitle = swatch("subtitle", green), expandedHeight = 100))) {
            assertTrue(assertNotNull(bounds(green))[1] > assertNotNull(bounds(red))[1])
        }
    }

    @Test
    fun theTitleHorizontalAlignmentMovesTheTitle() = barTest {
        var start = 0
        with(pixels(top(titleHorizontalAlignment = AlignmentSchema.Horizontal.Start))) { start = assertNotNull(bounds(red))[0] }
        with(pixels(top(titleHorizontalAlignment = AlignmentSchema.Horizontal.Center))) {
            assertTrue(assertNotNull(bounds(red))[0] > start + 40)
        }
    }

    @Test
    fun theContainerInsetsAreAcceptedAndKeepTheBarWhenThereIsNoSystemArea() = barTest {
        var plain = 0
        with(pixels(top())) { plain = barHeight() }

        everyInsets.forEach { insets ->
            with(pixels(top(containerInsets = insets))) { assertEquals(plain, barHeight(), insets.toString()) }
        }
    }

    @Test
    fun theBottomBarTakesItsContainerColorAndPadding() = barTest {
        with(pixels(bottom())) { assertEquals(container, at(12, 12)) }
        with(pixels(bottom(containerColor = null))) { assertTrue(at(12, 12) != container) }

        var plain = 0
        with(pixels(bottom())) { plain = assertNotNull(bounds(red))[0] }
        with(pixels(bottom(contentPadding = PaddingSchema(top = 0, end = 0, bottom = 0, start = 60)))) {
            assertTrue(assertNotNull(bounds(red))[0] >= plain + 40)
        }
        everyInsets.forEach { insets ->
            with(pixels(bottom(containerInsets = insets))) { assertNotNull(bounds(container)) }
        }
    }

    @Test
    fun theHolderKeepsAndReturnsTheSubtitle() {
        val scope = BuilderScope(
            tileHolderBuilderManager = TileHolderBuilderManager(
                mapOf(TopAppBarTileSchema::class to TopAppBarTileHolderBuilder, BoxTileSchema::class to BoxTileHolderBuilder)
            ),
            eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
            serializer = MosaicSerializer(),
            koinScope = koinApplication { }.koin.createScope<Any>("app-bar-holder-test")
        )

        val holder = with(scope) { with(TopAppBarTileHolderBuilder) { build(top(subtitle = swatch("subtitle", green))) } }

        assertEquals("subtitle", holder.get().subtitle?.id)
        assertEquals("subtitle", holder.getTileHolder("subtitle")?.id)
        assertNull(with(scope) { with(TopAppBarTileHolderBuilder) { build(top()) } }.get().subtitle)
    }
}
