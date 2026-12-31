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
    fun itFillsTheWindowWithTheTilesOfItsState() = tileScreenTest {
        show(square("i0", 20), square("i1", 40))
        assertEquals(listOf("0,0 20x20", "0,0 40x40"), List(2) { place("i$it") }, "one over the other")
        assertEquals(onAllNodes(isRoot())[0].fetchSemanticsNode().size, node(screen).fetchSemanticsNode().size)

        goTo(content(square("content")))
        assertTrue(isShown("content"))
        assertFalse(isShown("i0"))
        goTo(State.Failure)
        assertTrue(isShown("failed"))
        assertFalse(isShown("content"))
        goTo(State.Initial)
        assertTrue(isShown("i0"))
    }

    @Test
    fun eachStateIsDisplayedStartedAndResumedAndThePreviousOnePausedAndStopped() = tileScreenTest {
        show(square("loading"))
        goTo(content(square("content"), events = lifecycleListeners))
        assertEquals<Set<Pair<String, Any?>>>(setOf("display" to null, "start" to null, "resume" to null), harness.received.toSet())
        assertEquals(3, harness.ran.size)
        assertTrue(harness.ran.indexOf("start") < harness.ran.indexOf("resume"), "${harness.ran}")

        harness.received.clear()
        goTo(State.Failure)
        assertEquals(setOf("pause", "stop"), harness.ran.toSet())
        assertEquals(2, harness.ran.size)

        harness.received.clear()
        goTo(content(square("content"), events = lifecycleListeners))
        assertEquals(setOf("display", "start", "resume"), harness.ran.toSet(), "displayed again")
    }

    @Test
    fun theLifecycleOfTheAppIsTold() = tileScreenTest {
        val app = AppLifecycle()
        lifecycle = app
        runOnIdle { app.moveTo(Lifecycle.State.RESUMED) }
        show(square("loading"))
        goTo(content(square("content"), events = lifecycleListeners))
        fun told(state: Lifecycle.State): List<String> {
            harness.received.clear()
            runOnIdle { app.moveTo(state) }
            waitForIdle()
            return harness.ran
        }

        assertEquals(listOf("pause"), told(Lifecycle.State.STARTED))
        assertEquals(listOf("resume"), told(Lifecycle.State.RESUMED))
        assertEquals(listOf("pause", "stop"), told(Lifecycle.State.CREATED))
        assertEquals(listOf("start", "resume"), told(Lifecycle.State.RESUMED))
    }

    @Test
    fun itHearsTheSystemBroadcasts() = tileScreenTest {
        show(square("loading"))
        goTo(content(square("content"), events = listOf(listener("cart", EventTriggers.onSystemBroadcast("cart")))))

        fun broadcast(id: String) = BroadcastToSystemEventSchema("broadcast", EventTriggers.onClick(), null, id, BroadcastToSystemEventSchema.BroadcastData.Inline(id.length))
        run(broadcast("cart"), broadcast("other"))

        assertEquals(listOf<Pair<String, Any?>>("cart" to 4), harness.received)
    }

    @Test
    fun theEventsOpenAndCloseItsDrawer() = tileScreenTest {
        showWithDrawer()
        assertFalse(isDrawerOpen(), "it starts closed")

        run(openDrawer)
        assertTrue(isDrawerOpen())
        run(openDrawer)
        assertTrue(isDrawerOpen())
        node("inside").performTouchInput { click() }
        waitForIdle()
        assertEquals(listOf("tapped"), harness.ran)

        update("style" to mapOf("size" to mapOf("width" to mapOf("type" to "fixed", "value" to 120), "height" to mapOf("type" to "fixed", "value" to 50))), id = "inside")
        assertEquals(120, node("inside").fetchSemanticsNode().size.width)

        run(closeDrawer)
        assertFalse(isDrawerOpen())
    }

    @Test
    fun theUserOpensAndClosesItsDrawer() = tileScreenTest {
        showWithDrawer()

        swipeFrom(2f, 300f)
        assertTrue(isDrawerOpen(), "a swipe from the side")
        swipeFrom(250f, 2f)
        assertFalse(isDrawerOpen(), "a swipe back")

        run(openDrawer)
        node(screen).performTouchInput { click(Offset(width - 5f, height / 2f)) }
        waitForIdle()
        assertFalse(isDrawerOpen(), "a tap outside")
    }

    @Test
    fun aScreenWithNoDrawerHasNoneToOpen() = tileScreenTest {
        show(square("loading"))
        goTo(content(square("content")))
        val before = pixels(screen)
        run(openDrawer)
        swipeFrom(2f, 300f)
        assertTrue(before.sameAs(pixels(screen)))

        showWithDrawer()
        assertFalse(isDrawerOpen(), "a drawer that comes later does not open by what was asked before")
    }

    @Test
    fun itsDrawerCanLeaveAndComeBackClosed() = tileScreenTest {
        showWithDrawer()
        run(openDrawer)
        goTo(content(square("content")))
        assertFalse(isShown("inside"))
        goTo(content(square("content"), drawer = listOf(block("inside", 200, 50))))
        assertFalse(isDrawerOpen())
    }
}
