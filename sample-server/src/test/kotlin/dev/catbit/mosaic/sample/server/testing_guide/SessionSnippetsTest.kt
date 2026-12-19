package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.IDLE_TIMEOUT_OUTPUT
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.milliseconds
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NestedNavigationGraph
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.test.MosaicTestOptions
import dev.catbit.mosaic.server.test.NetworkProfile
import dev.catbit.mosaic.server.test.lambdaServer
import dev.catbit.mosaic.server.test.mosaicTest
import kotlinx.coroutines.awaitCancellation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionSnippetsTest {

    // region session/start
    @Test
    fun `start loads the first screen and settles`() = mosaicTest(checkoutServer()) {
        assertNull(currentScreen)

        start()

        assertEquals("cart", currentScreen)
        assertEquals(listOf("cart"), backStack)
        assertEquals(listOf("/version", "/initialGraph", "/screens/cart"), requests.all.map { it.path })
    }
    // endregion

    // region session/virtual-time
    @Test
    fun `on 3G the order is pending until virtual time passes`() =
        mosaicTest(checkoutServer(), network = NetworkProfile.threeG) {
            start()
            tile("checkout").click()

            advanceTimeBy(100)
            assertTrue(requests.to("/orders").single().pending)

            waitForIdle()
            val order = requests.to("/orders").single()
            assertEquals(false, order.pending)
            assertTrue(order.finishedAt!! - order.sentAt >= 400)
            assertEquals("done", currentScreen)
        }
    // endregion

    // region session/navigation
    private fun shopServer() = lambdaServer {
        graph {
            Graph(startEntryId = "home") {
                entry("home")
                entry("product", deepLinks = {
                    deepLink("https://shop.example.com/product/{id}") {
                        step("home")
                        step("product")
                    }
                })
            }
        }
        screen("home") {
            Screen(id = "home") {
                Column(id = "home_root") {
                    NestedNavigationGraph(id = "tabs", navigatorId = "tabs", startEntryId = "feed", entries = {
                        entry("feed")
                        entry("saved")
                    })
                }
            }
        }
        screen("feed") {
            Screen(id = "feed") {
                Button(
                    id = "open_saved",
                    text = "Saved",
                    events = { Navigate(trigger = EventTriggers.onClick(), destination = "saved", navigatorId = "tabs") }
                )
            }
        }
        screen("saved") { Screen(id = "saved") { SimpleText(id = "saved_title", text = "Saved") } }
        screen("product") { Screen(id = "product") { SimpleText(id = "product_title", text = "Product") } }
    }

    @Test
    fun `back pops the innermost navigator first, then the root`() = mosaicTest(shopServer()) {
        start()
        tile("open_saved").click()
        waitForIdle()
        assertEquals(listOf("home"), backStack)
        assertEquals(listOf("feed", "saved"), backStack("tabs"))

        assertTrue(back())
        waitForIdle()
        assertEquals(listOf("feed"), backStack("tabs"))

        openDeepLink("https://shop.example.com/product/7")
        waitForIdle()
        assertEquals(listOf("home", "product"), backStack)
        assertEquals("7", requests.toScreen("product").last().queryParameter("id"))

        assertTrue(back())
        waitForIdle()
        assertFalse(back())
        assertEquals("home", currentScreen)
    }

    @Test
    fun `the app can start on a deep link`() = mosaicTest(
        shopServer(),
        options = MosaicTestOptions(initialDeepLink = "https://shop.example.com/product/9")
    ) {
        start()
        assertEquals(listOf("home", "product"), backStack)
    }
    // endregion

    // region session/countdown
    private fun timerServer() = lambdaServer {
        graph { Graph(startEntryId = "quiz") { entry("quiz") } }
        screen("quiz") {
            Screen(id = "quiz") {
                Button(
                    id = "start_quiz",
                    text = "Start",
                    events = {
                        StartCountdownTimer(
                            id = "quiz_timer",
                            trigger = EventTriggers.onClick(),
                            timerData = milliseconds(initial = 300, step = 100)
                        )
                    }
                )
            }
        }
    }

    @Test
    fun `a countdown moves only when the test moves time`() = mosaicTest(timerServer()) {
        start()
        tile("start_quiz").click()
        waitForIdle()
        fun ticks() = timeline.steps().count { it == "trigger:quiz_timer:OnTimeTick" }
        assertEquals(1, ticks())

        advanceTimeBy(150)
        assertEquals(2, ticks())
        assertFalse("trigger:quiz_timer:OnTimeFinish" in timeline.steps())

        advanceTimeBy(150)
        assertEquals(3, ticks())
        assertTrue("trigger:quiz_timer:OnTimeFinish" in timeline.steps())
    }
    // endregion

    private fun stuckServer() = lambdaServer {
        graph { Graph(startEntryId = "home") { entry("home") } }
        screen("home") {
            Screen(id = "home") {
                Button(
                    id = "sync",
                    text = "Sync",
                    events = {
                        SendNetworkRequest(id = "sync", trigger = EventTriggers.onClick(), url = "https://api.example.com/sync", method = httpGet())
                    }
                )
            }
        }
        route("GET", "/sync") { awaitCancellation() }
    }

    @Test
    fun `an event that never ends fails waitForIdle, naming it`() {
        val error = assertFailsWith<AssertionError> {
            mosaicTest(stuckServer(), options = MosaicTestOptions(idleTimeoutMillis = 5_000)) {
                start()
                tile("sync").click()
                waitForIdle()
            }
        }
        assertEquals(IDLE_TIMEOUT_OUTPUT, error.message)
    }
}
