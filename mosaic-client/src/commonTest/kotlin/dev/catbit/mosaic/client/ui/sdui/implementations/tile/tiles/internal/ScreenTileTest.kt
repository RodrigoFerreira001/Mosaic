package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import dev.catbit.mosaic.core.data.models.screen.ScreenModel
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.ScreenBehaviorsHolder.State
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.block
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.isShown
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.place
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.square
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.navigation_drawer.DismissNavigationDrawerEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.navigation_drawer.DisplayNavigationDrawerEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.system.BroadcastToSystemEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.collections.immutable.toPersistentList

@OptIn(ExperimentalTestApi::class)
class ScreenTileTest : PlatformUiTest() {

    private val screen = "mosaic::root"

    private val lifecycleListeners = listOf(
        listener("display", EventTriggers.onDisplay()), listener("start", EventTriggers.onScreenStart()), listener("stop", EventTriggers.onScreenStop()),
        listener("resume", EventTriggers.onResume()), listener("pause", EventTriggers.onPause())
    )

    private val openDrawer = DisplayNavigationDrawerEventSchema("open", EventTriggers.onClick(), null)
    private val closeDrawer = DismissNavigationDrawerEventSchema("close", EventTriggers.onClick(), null)

    private class AppLifecycle : LifecycleOwner {
        override val lifecycle = LifecycleRegistry(this)
        fun moveTo(state: Lifecycle.State) {
            lifecycle.currentState = state
        }
    }

    private fun TileScreen.goTo(state: State) {
        runOnIdle { harness.screen.holder.setState(state) }
        waitForIdle()
    }

    private fun content(vararg tiles: TileSchema, drawer: List<TileSchema>? = null, events: List<EventSchema>? = null) =
        State.Success(ScreenModel(tiles = tiles.toList().toPersistentList(), navigationDrawerTiles = drawer?.toPersistentList(), events = events?.toPersistentList()))

    private suspend fun TileScreen.showWithDrawer() {
        show(square("loading"))
        goTo(content(square("content"), drawer = listOf(block("inside", 200, 50, "#FF0000", events = listOf(listener("tapped", EventTriggers.onClick()))))))
    }

    private fun TileScreen.isDrawerOpen() = with(node("inside").fetchSemanticsNode()) { layoutInfo.isPlaced && positionInRoot.x >= 0f }

    private fun TileScreen.swipeFrom(from: Float, to: Float) {
        node(screen).performTouchInput { swipe(Offset(from, height / 2f), Offset(to, height / 2f), durationMillis = 200) }
        waitForIdle()
    }

    @Test
    fun itFillsTheWindowWithItsTilesOneOverTheOther() = tileScreenTest {
        whenever { show(square("i0", 20), square("i1", 40)) }

        then {
            assertEquals(listOf("0,0 20x20", "0,0 40x40"), List(2) { place("i$it") }, "one over the other")
            assertEquals(onAllNodes(isRoot())[0].fetchSemanticsNode().size, node(screen).fetchSemanticsNode().size)
        }
    }

    @Test
    fun aDisplayedScreenShowsOnlyItsContent() = tileScreenTest {
        given { show(square("i0", 20), square("i1", 40)) }

        whenever { goTo(content(square("content"))) }

        then {
            assertTrue(isShown("content"))
            assertFalse(isShown("i0"))
        }
    }

    @Test
    fun aFailedScreenShowsOnlyItsFailureTiles() = tileScreenTest {
        given {
            show(square("i0", 20), square("i1", 40))
            goTo(content(square("content")))
        }

        whenever { goTo(State.Failure) }

        then {
            assertTrue(isShown("failed"))
            assertFalse(isShown("content"))
        }
    }

    @Test
    fun goingBackToTheInitialStateShowsItsTiles() = tileScreenTest {
        given {
            show(square("i0", 20), square("i1", 40))
            goTo(content(square("content")))
            goTo(State.Failure)
        }

        whenever { goTo(State.Initial) }

        then { assertTrue(isShown("i0")) }
    }

    @Test
    fun aNewStateIsDisplayedStartedAndResumed() = tileScreenTest {
        given { show(square("loading")) }

        whenever { goTo(content(square("content"), events = lifecycleListeners)) }

        then {
            assertEquals<Set<Pair<String, Any?>>>(setOf("display" to null, "start" to null, "resume" to null), harness.received.toSet())
            assertEquals(3, harness.ran.size)
            assertTrue(harness.ran.indexOf("start") < harness.ran.indexOf("resume"), "${harness.ran}")
        }
    }

    @Test
    fun theStateItLeavesIsPausedAndStopped() = tileScreenTest {
        given {
            show(square("loading"))
            goTo(content(square("content"), events = lifecycleListeners))
            harness.received.clear()
        }

        whenever {
            goTo(State.Failure)
        }

        then {
            assertEquals(setOf("pause", "stop"), harness.ran.toSet())
            assertEquals(2, harness.ran.size)
        }
    }

    @Test
    fun aStateItComesBackToIsDisplayedAgain() = tileScreenTest {
        given {
            show(square("loading"))
            goTo(content(square("content"), events = lifecycleListeners))
            harness.received.clear()
            goTo(State.Failure)
            harness.received.clear()
        }

        whenever {
            goTo(content(square("content"), events = lifecycleListeners))
        }

        then { assertEquals(setOf("display", "start", "resume"), harness.ran.toSet(), "displayed again") }
    }

    @Test
    fun theLifecycleOfTheAppIsTold() = tileScreenTest {
        val app = given { AppLifecycle() }

        fun TileScreen.told(state: Lifecycle.State): List<String> {
            harness.received.clear()
            runOnIdle { app.moveTo(state) }
            waitForIdle()
            return harness.ran
        }

        given {
            lifecycle = app
            runOnIdle { app.moveTo(Lifecycle.State.RESUMED) }
            show(square("loading"))
        }

        whenever { goTo(content(square("content"), events = lifecycleListeners)) }

        then {
            assertEquals(listOf("pause"), told(Lifecycle.State.STARTED))
            assertEquals(listOf("resume"), told(Lifecycle.State.RESUMED))
            assertEquals(listOf("pause", "stop"), told(Lifecycle.State.CREATED))
            assertEquals(listOf("start", "resume"), told(Lifecycle.State.RESUMED))
        }
    }

    @Test
    fun itHearsTheSystemBroadcasts() = tileScreenTest {
        fun TileScreen.broadcast(id: String) = BroadcastToSystemEventSchema("broadcast", EventTriggers.onClick(), null, id, BroadcastToSystemEventSchema.BroadcastData.Inline(id.length))

        given { show(square("loading")) }

        whenever {
            goTo(content(square("content"), events = listOf(listener("cart", EventTriggers.onSystemBroadcast("cart")))))
            run(broadcast("cart"), broadcast("other"))
        }

        then { assertEquals(listOf<Pair<String, Any?>>("cart" to 4), harness.received) }
    }

    @Test
    fun itsDrawerStartsClosed() = tileScreenTest {
        whenever { showWithDrawer() }

        then { assertFalse(isDrawerOpen(), "at first") }
    }

    @Test
    fun anEventOpensItsDrawer() = tileScreenTest {
        given { showWithDrawer() }

        whenever { run(openDrawer) }

        then { assertTrue(isDrawerOpen(), "opened") }
    }

    @Test
    fun openingItsOpenDrawerKeepsItOpen() = tileScreenTest {
        given {
            showWithDrawer()
            run(openDrawer)
        }

        whenever { run(openDrawer) }

        then { assertTrue(isDrawerOpen(), "opened again") }
    }

    @Test
    fun anEventClosesItsDrawer() = tileScreenTest {
        given {
            showWithDrawer()
            run(openDrawer)
        }

        whenever { run(closeDrawer) }

        then { assertFalse(isDrawerOpen(), "closed") }
    }

    @Test
    fun theTilesOfItsDrawerRunTheirEventsAndTakeUpdates() = tileScreenTest {
        given {
            showWithDrawer()
            run(openDrawer)
            node("inside").performTouchInput { click() }
            waitForIdle()
            assertEquals(listOf("tapped"), harness.ran)
        }

        whenever {
            update("style" to mapOf("size" to mapOf("width" to mapOf("type" to "fixed", "value" to 120), "height" to mapOf("type" to "fixed", "value" to 50))), id = "inside")
        }

        then { assertEquals(120, node("inside").fetchSemanticsNode().size.width) }
    }

    @Test
    fun aSwipeFromTheSideOpensItsDrawer() = tileScreenTest {
        given { showWithDrawer() }

        whenever { swipeFrom(2f, 300f) }

        then { assertTrue(isDrawerOpen(), "a swipe from the side") }
    }

    @Test
    fun aSwipeBackClosesItsDrawer() = tileScreenTest {
        given {
            showWithDrawer()
            swipeFrom(2f, 300f)
        }

        whenever { swipeFrom(250f, 2f) }

        then { assertFalse(isDrawerOpen(), "a swipe back") }
    }

    @Test
    fun aTapOutsideClosesItsDrawer() = tileScreenTest {
        given {
            showWithDrawer()
            run(openDrawer)
        }

        whenever {
            node(screen).performTouchInput { click(Offset(width - 5f, height / 2f)) }
            waitForIdle()
        }

        then { assertFalse(isDrawerOpen(), "a tap outside") }
    }

    @Test
    fun aScreenWithNoDrawerHasNoneToOpen() = tileScreenTest {
        given {
            show(square("loading"))
            goTo(content(square("content")))
        }

        val before = given { pixels(screen) }

        given {
            run(openDrawer)
            swipeFrom(2f, 300f)
            assertTrue(before.sameAs(pixels(screen)))
        }

        whenever { showWithDrawer() }

        then { assertFalse(isDrawerOpen(), "a drawer that comes later does not open by what was asked before") }
    }

    @Test
    fun itsDrawerCanLeaveAndComeBackClosed() = tileScreenTest {
        given {
            showWithDrawer()
            run(openDrawer)
            goTo(content(square("content")))
            assertFalse(isShown("inside"))
        }

        whenever { goTo(content(square("content"), drawer = listOf(block("inside", 200, 50)))) }

        then { assertFalse(isDrawerOpen()) }
    }
}
