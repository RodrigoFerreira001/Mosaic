package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.event.events.pull_to_refresh.StopRefreshingEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PullToRefreshTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.toPersistentList

@OptIn(ExperimentalTestApi::class)
class PullToRefreshTileTest : PlatformUiTest() {

    private val onPull = listener("pull", EventTriggers.onPull())

    private fun refresh(base: Base) = PullToRefreshTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, visibility = base.visibility
    )

    /** A tile of 200 around a list, which is what the gesture needs. */
    private fun aroundAList() = refresh(Base(listOf((column(fixedStyle(200, 200), squares(8)) as LazyColumnTileSchema).copy(id = "list")), listOf(onPull), style = fixedStyle(200, 200)))

    private fun TileScreen.pull(distance: Float) {
        node().performTouchInput { swipeDown(startY = 10f, endY = 10f + distance, durationMillis = 400) }
        waitForIdle()
    }

    private fun TileScreen.refreshing() = (harness.screen.find(TILE) as PullToRefreshTileSchema).isRefreshing

    @Test
    fun itIsAContainerThatIsNeverClickable() = tileScreenTest { isAContainer(Gestures.NONE) { refresh(it) } }

    @Test
    fun theContentAlignmentPlacesTheChildrenUnlessOnePlacesItself() = tileScreenTest {
        val own = block("i1", 20, 20, style = fixedStyle(20, 20).copy(align = AlignmentSchema.TwoDimensional.TopEnd))
        mapOf(null to "0,0", AlignmentSchema.TwoDimensional.Center to "40,40", AlignmentSchema.TwoDimensional.BottomEnd to "80,80").forEach { (alignment, expected) ->
            show(refresh(Base(listOf(square("i0", 20), own))).copy(contentAlignment = alignment))
            assertEquals(listOf(expected, "80,0"), starts(2), "$alignment")
        }
    }

    @Test
    fun aPullRefreshesUntilTheServerStopsIt() = tileScreenTest {
        show(aroundAList())
        assertEquals(false, refreshing())
        pull(180f)
        assertEquals<List<Pair<String, Any?>>>(listOf("pull" to null), harness.received)
        assertEquals(true, refreshing(), "it shows that it refreshes without waiting for the server")

        pull(180f)
        assertEquals(listOf("pull"), harness.ran, "a pull while it refreshes")

        run(StopRefreshingEventSchema("stop", EventTriggers.onClick(), null, TILE))
        assertEquals(false, refreshing())
        pull(180f)
        assertEquals(listOf("pull", "pull"), harness.ran, "a pull after it stopped")
    }

    @Test
    fun aPullShorterThanTheThresholdDoesNothing() = tileScreenTest {
        mapOf(
            Pair(null, 40f) to false, Pair(null, 180f) to true, Pair(20, 80f) to true, Pair(190, 180f) to false
        ).forEach { (pull, fires) ->
            val (threshold, distance) = pull
            show(aroundAList().copy(threshold = threshold))
            pull(distance)
            assertEquals(fires, harness.ran == listOf("pull"), "$distance with a threshold of $threshold")
        }
    }

    @Test
    fun aDisabledTileCannotBePulled() = tileScreenTest {
        show(aroundAList().copy(enabled = false))
        pull(180f)
        assertEquals(emptyList(), harness.ran)
        update("enabled" to true)
        pull(180f)
        assertEquals(listOf("pull"), harness.ran)
    }

    @Test
    fun itsOwnIndicatorReplacesTheDefaultOneAtTheTopCenter() = tileScreenTest {
        val child = Base(listOf(square("i0", 20)))
        val idle = looks(refresh(child), afterMillis = 1000)
        val refreshing = looks(refresh(child).copy(isRefreshing = true), afterMillis = 1000)
        assertEquals(false, idle.sameAs(refreshing), "the default one is drawn while it refreshes")
        assertEquals(false, refreshing.sameAs(looks(refresh(child).copy(isRefreshing = true), afterMillis = 1300)), "and spins")

        val own = refresh(child).copy(indicator = square("spinner", 30, "#FF0000"))
        assertTrue(idle.sameAs(looks(own, afterMillis = 1000)), "nothing is drawn while it does not refresh")
        assertEquals(listOf(35, 0, 64, 29), looks(own.copy(isRefreshing = true), afterMillis = 1000).boundsOf(Color.Red))
    }
}
