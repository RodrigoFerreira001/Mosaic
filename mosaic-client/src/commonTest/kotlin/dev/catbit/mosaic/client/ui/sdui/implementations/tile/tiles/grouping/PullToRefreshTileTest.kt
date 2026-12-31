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
import kotlin.test.assertFalse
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
    fun itIsAContainerThatIsNeverClickable() = tileScreenTest {
        isAContainer(Gestures.NONE) { refresh(it) }
    }

    @Test
    fun theContentAlignmentPlacesTheChildrenUnlessOnePlacesItself() = tileScreenTest {
        val own = given { block("i1", 20, 20, style = fixedStyle(20, 20).copy(align = AlignmentSchema.TwoDimensional.TopEnd)) }

        forEachCase(mapOf(null to "0,0", AlignmentSchema.TwoDimensional.Center to "40,40", AlignmentSchema.TwoDimensional.BottomEnd to "80,80")) { (alignment, expected) ->
            whenever { show(refresh(Base(listOf(square("i0", 20), own))).copy(contentAlignment = alignment)) }

            then { assertEquals(listOf(expected, "80,0"), starts(2), "$alignment") }
        }
    }

    @Test
    fun aPullTellsAndRefreshesWithoutWaitingForTheServer() = tileScreenTest {
        given {
            show(aroundAList())
            assertEquals(false, refreshing())
        }

        whenever { pull(180f) }

        then {
            assertEquals<List<Pair<String, Any?>>>(listOf("pull" to null), harness.received)
            assertEquals(true, refreshing(), "it shows that it refreshes without waiting for the server")
        }
    }

    @Test
    fun aPullWhileItRefreshesTellsNothing() = tileScreenTest {
        given {
            show(aroundAList())
            pull(180f)
        }

        whenever { pull(180f) }

        then { assertEquals(listOf("pull"), harness.ran, "a pull while it refreshes") }
    }

    @Test
    fun theServerStopsIt() = tileScreenTest {
        given {
            show(aroundAList())
            pull(180f)
            pull(180f)
        }

        whenever { run(StopRefreshingEventSchema("stop", EventTriggers.onClick(), null, TILE)) }

        then { assertEquals(false, refreshing()) }
    }

    @Test
    fun aPullAfterItStoppedTellsAgain() = tileScreenTest {
        given {
            show(aroundAList())
            pull(180f)
            pull(180f)
            run(StopRefreshingEventSchema("stop", EventTriggers.onClick(), null, TILE))
        }

        whenever { pull(180f) }

        then { assertEquals(listOf("pull", "pull"), harness.ran, "a pull after it stopped") }
    }

    @Test
    fun aPullShorterThanTheThresholdDoesNothing() = tileScreenTest {
        forEachCase(mapOf(
            Pair(null, 40f) to false, Pair(null, 180f) to true, Pair(20, 80f) to true, Pair(190, 180f) to false
        )) { (pull, fires) ->
            val (threshold, distance) = given { pull }

            given { show(aroundAList().copy(threshold = threshold)) }

            whenever { pull(distance) }

            then { assertEquals(fires, harness.ran == listOf("pull"), "$distance with a threshold of $threshold") }
        }
    }

    @Test
    fun aDisabledTileCannotBePulled() = tileScreenTest {
        given {
            show(aroundAList().copy(enabled = false))
            pull(180f)
            assertEquals(emptyList(), harness.ran)
        }

        whenever {
            update("enabled" to true)
            pull(180f)
        }

        then { assertEquals(listOf("pull"), harness.ran) }
    }

    @Test
    fun theDefaultIndicatorSpinsWhileItRefreshes() = tileScreenTest {
        val tile = given { refresh(Base(listOf(square("i0", 20)))) }

        val idle = given { looks(tile, afterMillis = 1000) }

        val (refreshing, later) = whenever { listOf(1000L, 1300L).map { looks(tile.copy(isRefreshing = true), afterMillis = it) } }

        then {
            assertFalse(idle.sameAs(refreshing), "it is drawn while it refreshes")
            assertFalse(refreshing.sameAs(later), "and spins")
        }
    }

    @Test
    fun itsOwnIndicatorReplacesTheDefaultOneAtTheTopCenter() = tileScreenTest {
        val child = given { Base(listOf(square("i0", 20))) }

        val idle = given { looks(refresh(child), afterMillis = 1000) }

        val (still, refreshing) = whenever {
            listOf(false, true).map { looks(refresh(child).copy(indicator = square("spinner", 30, "#FF0000"), isRefreshing = it), afterMillis = 1000) }
        }

        then {
            assertTrue(idle.sameAs(still), "nothing is drawn while it does not refresh")
            assertEquals(listOf(35, 0, 64, 29), refreshing.boundsOf(Color.Red))
        }
    }
}
