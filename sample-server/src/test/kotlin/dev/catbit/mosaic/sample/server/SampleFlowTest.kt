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

    private fun dev.catbit.mosaic.server.test.MosaicTestSession.homeToDetailToEventAndBack() {
        start()
        assertEquals("home", currentScreen)
        openDeepLink("home/tiles")
        waitForIdle()
        tile("tile_card_Button").scrollTo().click()
        waitForIdle()
        assertEquals("tileDetails", currentScreen)
        assertEquals("Button", requests.toScreen("tileDetails").last().queryParameter("event"))

        tile("button_loading_demo").scrollTo().click()
        waitUntil("the loading demo's countdown to finish") { fired("OnTimeFinish") == 1 }
        timeline.assertInOrder("tile:button_loading_demo:OnClick")

        assertTrue(back())
        waitForIdle()
        assertEquals("home", currentScreen)
        tile("tile_card_Button").assertExists()
    }

    @Test
    fun `home, a tile detail, its demo event and back on wifi`() = sampleTest { homeToDetailToEventAndBack() }

    @Test
    fun `the same flow on 3G takes simulated seconds and still completes`() = sampleTest(network = NetworkProfile.threeG) {
        homeToDetailToEventAndBack()
        assertTrue(clock.now > 2_000, "3G simulated only ${clock.now} ms")
    }

    @Test
    fun `offline the app shows its failure screen and recovers once the network is back`() = sampleTest(network = NetworkProfile.offline) {
        start()
        assertTrue(requests.all.isNotEmpty() && requests.all.all { it.failure != null }, requests.describe())
        assertEquals(null, currentScreen)
        network = NetworkProfile.wifi
        clickText("Try again")
        waitForIdle()
        assertEquals("home", currentScreen)
    }

    @Test
    fun `the navigation rail of the custom AdaptiveNavigation tile switches the home tab`() = sampleTest(device = DeviceProfile.desktop()) {
        start()
        tile("home_adaptive_navigation").assertVisible()

        item("home_adaptive_navigation", "events").click()
        waitForIdle()

        assertEquals("events", backStack("home").last())
        timeline.assertInOrder("tile:home_adaptive_navigation:OnAdaptiveNavigationItemClick")
    }
}
