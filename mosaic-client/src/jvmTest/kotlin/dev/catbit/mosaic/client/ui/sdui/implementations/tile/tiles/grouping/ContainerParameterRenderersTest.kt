package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipeUp
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.column.ColumnTileScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.flow_row.FlowRowTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_column.LazyColumnTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_row.LazyRowTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.pager.PagerTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlowRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PagerTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.runBlocking
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ContainerParameterRenderersTest {

    private val red = Color(0xFFFF0000)
    private val green = Color(0xFF00FF00)
    private val blue = Color(0xFF0000FF)
    private val yellow = Color(0xFFFFFF00)

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(BoxTileSchema::class to BoxTileRenderer)

    private data class Bounds(val left: Int, val top: Int, val right: Int, val bottom: Int) {
        val width get() = right - left + 1
        val height get() = bottom - top + 1
    }

    private fun PixelMap.boundsOf(color: Color): Bounds? {
        var left = Int.MAX_VALUE
        var top = Int.MAX_VALUE
        var right = -1
        var bottom = -1
        for (y in 0 until height) for (x in 0 until width) {
            if (at(x, y) == color) {
                left = minOf(left, x)
                top = minOf(top, y)
                right = maxOf(right, x)
                bottom = maxOf(bottom, y)
            }
        }
        return if (right < 0) null else Bounds(left, top, right, bottom)
    }

    private fun hex(color: Color) = "#" + ((color.value shr 32).toInt() and 0xFFFFFF).toString(16).padStart(6, '0')

    private fun style(width: SizeSchema.Behavior.Horizontal, height: SizeSchema.Behavior.Vertical, color: Color? = null) = StyleSchema(
        size = SizeSchema(width = width, height = height),
        background = color?.let { BackgroundSchema.SolidColor(ColorSchema.Hex(hex(it))) }
    )

    private fun swatch(color: Color, width: Int, height: Int) = BoxTileSchema(
        id = "swatch_${hex(color)}_$width$height",
        tiles = persistentListOf(),
        events = null,
        style = style(SizeSchema.Behavior.Horizontal.Fixed(width), SizeSchema.Behavior.Vertical.Fixed(height), color),
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun fixedStyle(width: Int, height: Int) =
        style(SizeSchema.Behavior.Horizontal.Fixed(width), SizeSchema.Behavior.Vertical.Fixed(height))

    private fun lazyColumn(
        children: List<TileSchema>,
        contentPadding: PaddingSchema? = null,
        reverseLayout: Boolean? = null,
        userScrollEnabled: Boolean? = null
    ) = LazyColumnTileSchema(
        id = "lc", tiles = persistentListOf(*children.toTypedArray()), events = null, style = fixedStyle(100, 100),
        searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
        arrangement = ArrangementSchema.Vertical.Top, alignment = AlignmentSchema.Horizontal.Start,
        contentPadding = contentPadding, reverseLayout = reverseLayout, userScrollEnabled = userScrollEnabled
    )

    private fun lazyRow(children: List<TileSchema>, reverseLayout: Boolean? = null) = LazyRowTileSchema(
        id = "lr", tiles = persistentListOf(*children.toTypedArray()), events = null, style = fixedStyle(100, 40),
        searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
        arrangement = ArrangementSchema.Horizontal.Start, alignment = AlignmentSchema.Vertical.Top,
        reverseLayout = reverseLayout
    )

    private fun pager(
        children: List<TileSchema>,
        pageSize: PagerTileSchema.PageSizeSchema = PagerTileSchema.PageSizeSchema.Fill,
        userScrollEnabled: Boolean? = null,
        reverseLayout: Boolean? = null
    ) = PagerTileSchema(
        id = "pager", tiles = persistentListOf(*children.toTypedArray()), events = null, style = fixedStyle(100, 40),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, pageSize = pageSize,
        userScrollEnabled = userScrollEnabled, reverseLayout = reverseLayout
    )

    private fun flowRow(
        children: List<TileSchema>,
        itemVerticalAlignment: AlignmentSchema.Vertical? = null,
        maxLines: Int? = null,
        overflow: FlowRowTileSchema.FlowOverflowSchema? = null,
        height: SizeSchema.Behavior.Vertical = SizeSchema.Behavior.Vertical.Wrap
    ) = FlowRowTileSchema(
        id = "flow", tiles = persistentListOf(*children.toTypedArray()), events = null,
        style = style(SizeSchema.Behavior.Horizontal.Fixed(100), height),
        searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
        itemVerticalAlignment = itemVerticalAlignment, maxLines = maxLines, overflow = overflow
    )

    private fun <T : TileSchema> pixels(renderer: TileRenderer<T>, tile: T, check: PixelMap.() -> Unit) = runComposeUiTest {
        renderTile(renderer, tile, childRenderers = childRenderers, density = 1f)
        onRoot().captureToImage().toPixelMap().check()
    }

    private val fiveItems = listOf(
        swatch(green, 100, 40),
        swatch(blue, 100, 41),
        swatch(blue, 100, 42),
        swatch(blue, 100, 43),
        swatch(red, 100, 40)
    )

    @Test
    fun aLazyListScrollsPastItsLastItemByTheBottomContentPadding() {
        runComposeUiTest {
            renderTile(
                LazyColumnTileRenderer,
                lazyColumn(fiveItems, contentPadding = PaddingSchema(top = 0, end = 0, bottom = 30, start = 0)),
                childRenderers = childRenderers,
                density = 1f
            )
            val listBottom = onNode(hasScrollToIndexAction()).fetchSemanticsNode().boundsInRoot.bottom.toInt()
            onNode(hasScrollToIndexAction()).performScrollToIndex(4)
            waitForIdle()
            val last = assertNotNull(onRoot().captureToImage().toPixelMap().boundsOf(red))

            assertEquals(listBottom - 30, last.bottom + 1)
        }
    }

    @Test
    fun aLazyListWithoutContentPaddingEndsFlushWithItsBottom() {
        runComposeUiTest {
            renderTile(LazyColumnTileRenderer, lazyColumn(fiveItems), childRenderers = childRenderers, density = 1f)
            val listBottom = onNode(hasScrollToIndexAction()).fetchSemanticsNode().boundsInRoot.bottom.toInt()
            onNode(hasScrollToIndexAction()).performScrollToIndex(4)
            waitForIdle()

            assertEquals(listBottom, assertNotNull(onRoot().captureToImage().toPixelMap().boundsOf(red)).bottom + 1)
        }
    }

    @Test
    fun aReversedListShowsItsFirstItemAtTheEnd() {
        val items = listOf(swatch(green, 100, 30), swatch(red, 100, 30))

        pixels(LazyColumnTileRenderer, lazyColumn(items, reverseLayout = true)) {
            assertTrue(assertNotNull(boundsOf(green)).top > assertNotNull(boundsOf(red)).top)
        }
        pixels(LazyColumnTileRenderer, lazyColumn(items)) {
            assertTrue(assertNotNull(boundsOf(green)).top < assertNotNull(boundsOf(red)).top)
        }
        pixels(LazyRowTileRenderer, lazyRow(listOf(swatch(green, 30, 30), swatch(red, 30, 30)), reverseLayout = true)) {
            assertTrue(assertNotNull(boundsOf(green)).left > assertNotNull(boundsOf(red)).left)
        }
    }

    @Test
    fun aLockedListIgnoresADragButStillScrollsProgrammatically() {
        runComposeUiTest {
            val channel = ScreenTilesBroadcastChannel()
            renderTile(LazyColumnTileRenderer, lazyColumn(fiveItems, userScrollEnabled = false), childRenderers = childRenderers, density = 1f, broadcastChannel = channel)
            onRoot().performTouchInput { swipeUp() }
            waitForIdle()

            assertNotNull(onRoot().captureToImage().toPixelMap().boundsOf(green), "the first item stays after a drag")

            runBlocking { channel.broadcast(ColumnTileScreenTilesBroadcastData.ScrollTo(tileId = "lc", smoothly = false, index = 4)) }
            waitForIdle()

            assertNull(onRoot().captureToImage().toPixelMap().boundsOf(green), "the list scrolls on a command")
        }
    }

    @Test
    fun anUnlockedListScrollsOnADrag() {
        runComposeUiTest {
            renderTile(LazyColumnTileRenderer, lazyColumn(fiveItems), childRenderers = childRenderers, density = 1f)
            onNode(hasScrollToIndexAction()).performTouchInput { swipeUp() }
            waitForIdle()

            assertNull(onRoot().captureToImage().toPixelMap().boundsOf(green))
        }
    }

    @Test
    fun aReversedPagerStartsFromTheEndAndALockedOneIgnoresASwipe() {
        val pages = listOf(swatch(green, 40, 40), swatch(red, 40, 40))

        pixels(PagerTileRenderer, pager(pages, PagerTileSchema.PageSizeSchema.Fixed(40), reverseLayout = true)) {
            assertTrue(assertNotNull(boundsOf(green)).left > assertNotNull(boundsOf(red)).left)
        }
        pixels(PagerTileRenderer, pager(pages, PagerTileSchema.PageSizeSchema.Fixed(40))) {
            assertTrue(assertNotNull(boundsOf(green)).left < assertNotNull(boundsOf(red)).left)
        }

        runComposeUiTest {
            renderTile(PagerTileRenderer, pager(pages, userScrollEnabled = false), childRenderers = childRenderers, density = 1f)
            onAllNodes(hasScrollAction()).assertCountEquals(0)
        }
        runComposeUiTest {
            renderTile(PagerTileRenderer, pager(pages), childRenderers = childRenderers, density = 1f)
            onAllNodes(hasScrollAction()).assertCountEquals(1)
        }
    }

    @Test
    fun aFlowRowLimitedToOneLineShowsOnlyTheItemsThatFit() {
        val items = listOf(swatch(red, 40, 20), swatch(green, 40, 20), swatch(blue, 40, 20), swatch(yellow, 40, 20))

        pixels(FlowRowTileRenderer, flowRow(items, maxLines = 1)) {
            assertNotNull(boundsOf(red))
            assertNotNull(boundsOf(green))
            assertNull(boundsOf(blue))
            assertNull(boundsOf(yellow))
        }
        pixels(FlowRowTileRenderer, flowRow(items)) {
            assertNotNull(boundsOf(blue))
            assertNotNull(boundsOf(yellow))
        }
    }

    @Test
    fun theItemAlignmentMovesAShortItemWithinItsLine() {
        val items = listOf(swatch(red, 40, 40), swatch(green, 40, 20))

        pixels(FlowRowTileRenderer, flowRow(items)) {
            assertEquals(assertNotNull(boundsOf(red)).top, assertNotNull(boundsOf(green)).top)
        }
        pixels(FlowRowTileRenderer, flowRow(items, itemVerticalAlignment = AlignmentSchema.Vertical.Bottom)) {
            assertEquals(assertNotNull(boundsOf(red)).bottom, assertNotNull(boundsOf(green)).bottom)
        }
        pixels(FlowRowTileRenderer, flowRow(items, itemVerticalAlignment = AlignmentSchema.Vertical.Center)) {
            assertTrue(assertNotNull(boundsOf(green)).top > assertNotNull(boundsOf(red)).top)
            assertTrue(assertNotNull(boundsOf(green)).bottom < assertNotNull(boundsOf(red)).bottom)
        }
    }

    @Test
    fun theVisibleOverflowDiffersFromTheClipOne() {
        val items = listOf(swatch(red, 40, 20), swatch(green, 40, 20), swatch(blue, 40, 20), swatch(yellow, 40, 20))
        val fixedHeight = SizeSchema.Behavior.Vertical.Fixed(20)

        var clipped: Boolean? = null
        pixels(FlowRowTileRenderer, flowRow(items, maxLines = 1, overflow = FlowRowTileSchema.FlowOverflowSchema.Clip, height = fixedHeight)) {
            clipped = boundsOf(blue) == null
        }
        var visible: Boolean? = null
        pixels(FlowRowTileRenderer, flowRow(items, maxLines = 1, overflow = FlowRowTileSchema.FlowOverflowSchema.Visible, height = fixedHeight)) {
            visible = boundsOf(blue) == null
        }

        assertEquals(true, clipped, "clip hides the items past the limit")
        assertEquals(false, visible, "visible keeps drawing them")
    }
}
