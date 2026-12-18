package dev.catbit.mosaic.sample.server

import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.sample.server.endpoints.initial_graph.sampleInitialGraph
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.home.HomeEntries
import dev.catbit.mosaic.server.test.assertRoundTrip
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SampleGraphDeepLinksTest {

    private val graph = sampleInitialGraph()

    private val deepLinks: List<DeepLinkSchema> = graph.entries.flatMap { it.deepLinks }

    private fun link(pattern: String) = deepLinks.single { it.pattern == pattern }

    @Test
    fun `the graph survives the trip to the client`() = graph.assertRoundTrip(sampleMosaicSerializer())

    @Test
    fun `every route opens a declared root screen`() {
        val screens = graph.entries.map { it.screenId }.toSet()

        deepLinks.forEach { deepLink ->
            assertTrue(deepLink.route.isNotEmpty(), deepLink.pattern)
            deepLink.route.filter { it.navigatorId == "root" }.forEach { step ->
                assertTrue(step.screenId in screens, "${deepLink.pattern} opens unknown ${step.screenId}")
            }
        }
    }

    @Test
    fun `patterns are unique`() {
        assertEquals(deepLinks.size, deepLinks.map { it.pattern }.toSet().size)
    }

    @Test
    fun `every home tab link opens home with the tab on the home navigator`() = sampleTest {
        start()
        HomeEntries.entries.forEach { tab ->
            openDeepLink("home/${tab.id}")
            waitForIdle()
            assertEquals(listOf("home"), backStack, tab.id)
            assertEquals(tab.id, backStack("home").last(), "home/${tab.id} -> ${backStack("home")}")
        }
    }

    @Test
    fun `a tile detail link opens home on the tiles tab with the detail on top, the tab shown on back`() = sampleTest {
        start()
        openDeepLink("tiles/Button")
        waitForIdle()
        assertEquals(listOf("home", "tileDetails"), backStack)
        assertEquals("Button", requests.toScreen("tileDetails").last().queryParameter("event"))
        tile("button_loading_demo").assertExists()
        assertTrue(back())
        waitForIdle()
        assertEquals(listOf("tiles"), backStack("home"))
    }

    @Test
    fun `an event detail link opens home on the events tab with the detail on top, the tab shown on back`() = sampleTest {
        start()
        openDeepLink("events/Navigate")
        waitForIdle()
        assertEquals(listOf("home", "eventDetails"), backStack)
        assertEquals("Navigate", requests.toScreen("eventDetails").last().queryParameter("event"))
        assertTrue(back())
        waitForIdle()
        assertEquals(listOf("events"), backStack("home"))
    }

    @Test
    fun `the pagination sample opens above home`() = sampleTest(initialDeepLink = "pagination") {
        start()
        assertEquals(listOf("home", "paginationSample"), backStack)
    }
}
