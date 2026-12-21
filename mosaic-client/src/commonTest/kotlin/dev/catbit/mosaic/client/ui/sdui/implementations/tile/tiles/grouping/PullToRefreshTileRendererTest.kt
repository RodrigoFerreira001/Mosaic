package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import dev.catbit.mosaic.client.test.support.tileTest
import dev.catbit.mosaic.client.test.support.TileSwitcher
import kotlinx.coroutines.test.TestResult
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.swipeDown
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_column.LazyColumnTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.pull_to_refresh.PullToRefreshTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PullToRefreshTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class PullToRefreshTileRendererTest : PlatformUiTest() {

    private val red = Color(0xFFFF0000)

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(
        BoxTileSchema::class to BoxTileRenderer,
        LazyColumnTileSchema::class to LazyColumnTileRenderer
    )

    private fun fixed(width: Int, height: Int, color: ColorSchema? = null) = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(width), SizeSchema.Behavior.Vertical.Fixed(height)),
        background = color?.let { BackgroundSchema.SolidColor(it) }
    )

    private fun swatch(id: String) = BoxTileSchema(
        id = id, tiles = persistentListOf(), events = null, style = fixed(30, 30, ColorSchema.Hex("#FF0000")),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private val onPull: List<EventSchema> =
        listOf(TriggerEventEventSchema("pull", EventTriggers.onPull(), null, "target"))

    private fun tile(
        children: List<TileSchema> = emptyList(),
        isRefreshing: Boolean = false,
        enabled: Boolean? = null,
        threshold: Int? = null,
        contentAlignment: AlignmentSchema.TwoDimensional? = null,
        indicator: TileSchema? = null
    ) = PullToRefreshTileSchema(
        id = "ptr", tiles = persistentListOf(*children.toTypedArray()), events = persistentListOf(*onPull.toTypedArray()),
        style = fixed(200, 200), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        isRefreshing = isRefreshing, enabled = enabled, threshold = threshold,
        contentAlignment = contentAlignment, indicator = indicator
    )

    private fun fired(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }

    private fun scrollable() = LazyColumnTileSchema(
        id = "list", tiles = persistentListOf(swatch("a"), swatch("b"), swatch("c"), swatch("d"), swatch("e"), swatch("f")),
        events = null, style = fixed(200, 200), searchableTerms = null, filterChildrenByTerm = null,
        visibility = TileSchema.Visibility.VISIBLE, arrangement = ArrangementSchema.Vertical.Top,
        alignment = AlignmentSchema.Horizontal.Start
    )

    private fun pullTest(block: suspend TileSwitcher<PullToRefreshTileSchema>.(received: MutableList<UIEvent>) -> Unit): TestResult {
        val received = mutableListOf<UIEvent>()
        return tileTest(PullToRefreshTileRenderer, onEvent = { received += it }, childRenderers = childRenderers, density = 1f) {
            block(received)
        }
    }

    private suspend fun TileSwitcher<PullToRefreshTileSchema>.pullFires(
        tile: PullToRefreshTileSchema,
        distance: Float,
        received: MutableList<UIEvent>
    ): Boolean {
        received.clear()
        show(tile)
        onRoot().performTouchInput { swipeDown(startY = 10f, endY = 10f + distance, durationMillis = 400) }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
        return fired(received).isNotEmpty()
    }

    private suspend fun TileSwitcher<PullToRefreshTileSchema>.pixels(tile: PullToRefreshTileSchema) = withTile(tile) {
        mainClock.advanceTimeBy(1_000)
        onRoot().captureToImage().toPixelMap()
    }

    private fun PixelMap.redBounds(): IntArray? {
        var left = Int.MAX_VALUE; var top = Int.MAX_VALUE; var right = -1; var bottom = -1
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == red) {
            left = minOf(left, x); top = minOf(top, y); right = maxOf(right, x); bottom = maxOf(bottom, y)
        }
        return if (right < 0) null else intArrayOf(left, top, right, bottom)
    }

    @Test
    fun anEnabledTileFiresOnPullAndADisabledOneDoesNot() = pullTest { received ->
        assertTrue(pullFires(tile(children = listOf(scrollable())), 300f, received))
        assertTrue(!pullFires(tile(children = listOf(scrollable()), enabled = false), 300f, received))
    }

    @Test
    fun theThresholdChangesTheDistanceNeededToStartARefresh() = pullTest { received ->
        assertTrue(pullFires(tile(children = listOf(scrollable()), threshold = 20), 80f, received), "a short threshold fires on a short pull")
        assertTrue(!pullFires(tile(children = listOf(scrollable()), threshold = 190), 80f, received), "a long threshold does not")
    }

    @Test
    fun theIndicatorTileIsDrawnAtTheTopCenterWhileRefreshing() = pullTest {
        with(pixels(tile(isRefreshing = true, indicator = swatch("spinner")))) {
            val bounds = assertNotNull(redBounds())
            val centerX = (bounds[0] + bounds[2]) / 2
            assertTrue(kotlin.math.abs(centerX - width / 2) <= 2, "centered at $centerX of $width")
            assertTrue(bounds[1] < height / 4, "near the top: ${bounds[1]}")
        }
    }

    @Test
    fun theIndicatorTileIsNotDrawnWhenNotRefreshingAndTheDefaultIsNotRed() = pullTest {
        with(pixels(tile(isRefreshing = false, indicator = swatch("spinner")))) { assertNull(redBounds()) }
        with(pixels(tile(isRefreshing = true))) { assertNull(redBounds()) }
    }

    @Test
    fun theContentAlignmentMovesAChild() = pullTest {
        with(pixels(tile(children = listOf(swatch("child"))))) {
            val b = assertNotNull(redBounds())
            assertTrue(b[0] < width / 4 && b[1] < height / 4, "top start: ${b.toList()}")
        }
        with(pixels(tile(children = listOf(swatch("child")), contentAlignment = AlignmentSchema.TwoDimensional.BottomEnd))) {
            val b = assertNotNull(redBounds())
            assertTrue(b[2] > width * 3 / 4 && b[3] > height * 3 / 4, "bottom end: ${b.toList()}")
        }
    }
}
