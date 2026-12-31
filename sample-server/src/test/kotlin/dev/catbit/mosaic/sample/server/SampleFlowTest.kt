package dev.catbit.mosaic.sample.server

import dev.catbit.mosaic.server.test.DeviceProfile
import dev.catbit.mosaic.server.test.NetworkProfile
import dev.catbit.mosaic.server.test.TimelineEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SampleFlowTest {

    private fun dev.catbit.mosaic.server.test.MosaicTestSession.fired(trigger: String) =
        timeline.entries.filterIsInstance<TimelineEntry.TriggerFired>().count { it.triggerName == trigger }

    private fun dev.catbit.mosaic.server.test.MosaicTestSession.openTheButtonDetail() {
        start()
        assertEquals("home", currentScreen)
        openDeepLink("home/tiles")
        waitForIdle()
        tile("tile_card_Button").scrollTo().click()
        waitForIdle()
    }

    @Test
    fun `a card of the tiles tab opens the detail of its tile`() = sampleTest {
        whenever { openTheButtonDetail() }

        then {
            assertEquals("tileDetails", currentScreen)
            assertEquals("Button", requests.toScreen("tileDetails").last().queryParameter("event"))
        }
    }

    @Test
    fun `a demo of a tile detail runs its event`() = sampleTest {
        given { openTheButtonDetail() }

        whenever {
            tile("button_loading_demo").scrollTo().click()
            advanceTimeBy(5_000)
        }

        then {
            assertEquals(1, fired("OnTimeFinish"))
            timeline.assertInOrder("tile:button_loading_demo:OnClick")
        }
    }

    @Test
    fun `back from a tile detail returns to the tiles tab`() = sampleTest {
        given { openTheButtonDetail() }

        val went = whenever { back().also { waitForIdle() } }

        then {
            assertTrue(went)
            assertEquals("home", currentScreen)
            tile("tile_card_Button").assertExists()
        }
    }

    @Test
    fun `the same flow on 3G takes simulated seconds and still completes`() = sampleTest(network = NetworkProfile.threeG) {
        whenever { openTheButtonDetail() }

        then {
            assertEquals("tileDetails", currentScreen)
            assertTrue(clock.now > 2_000, "3G simulated only ${clock.now} ms")
        }
    }

    @Test
    fun `offline the app shows its failure screen`() = sampleTest(network = NetworkProfile.offline) {
        whenever { start() }

        then {
            assertTrue(requests.all.isNotEmpty() && requests.all.all { it.failure != null }, requests.describe())
            assertEquals(null, currentScreen)
        }
    }

    @Test
    fun `the failure screen recovers once the network is back`() = sampleTest(network = NetworkProfile.offline) {
        given {
            start()
            network = NetworkProfile.wifi
        }

        whenever {
            clickText("Try again")
            waitForIdle()
        }

        then { assertEquals("home", currentScreen) }
    }

    @Test
    fun `the navigation rail of the custom AdaptiveNavigation tile switches the home tab`() = sampleTest(device = DeviceProfile.desktop()) {
        given {
            start()
            tile("home_adaptive_navigation").assertVisible()
        }

        whenever {
            item("home_adaptive_navigation", "events").click()
            waitForIdle()
        }

        then {
            assertEquals("events", backStack("home").last())
            timeline.assertInOrder("tile:home_adaptive_navigation:OnAdaptiveNavigationItemClick")
        }
    }
}
