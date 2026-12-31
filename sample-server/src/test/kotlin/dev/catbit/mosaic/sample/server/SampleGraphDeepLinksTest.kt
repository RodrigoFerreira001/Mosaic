package dev.catbit.mosaic.sample.server

import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.sample.server.endpoints.initial_graph.sampleInitialGraph
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.home.HomeEntries
import dev.catbit.mosaic.server.test.assertRoundTrip
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SampleGraphDeepLinksTest {

    private val graph = sampleInitialGraph()

    private val deepLinks: List<DeepLinkSchema> = graph.entries.flatMap { it.deepLinks }

    private fun link(pattern: String) = deepLinks.single { it.pattern == pattern }

    @Test
    fun `the graph survives the trip to the client`() = testCase {
        val failure = whenever { failureOf { graph.assertRoundTrip(sampleMosaicSerializer()) } }

        then { assertNull(failure) }
    }

    @Test
    fun `every route opens a declared root screen`() = testCase {
        val screens = given { graph.entries.map { it.screenId }.toSet() }

        forEachCase(deepLinks) { deepLink ->
            val unknown = whenever { deepLink.route.filter { it.navigatorId == "root" && it.screenId !in screens } }

            then {
                assertTrue(deepLink.route.isNotEmpty())
                assertEquals(emptyList(), unknown)
            }
        }
    }

    @Test
    fun `patterns are unique`() = testCase {
        val result = whenever { deepLinks.map { it.pattern }.toSet().size }

        then { assertEquals(deepLinks.size, result) }
    }

    @Test
    fun `every home tab link opens home with the tab on the home navigator`() = sampleTest {
        given { start() }

        forEachCase(HomeEntries.entries) { tab ->
            whenever {
                openDeepLink("home/${tab.id}")
                waitForIdle()
            }

            then {
                assertEquals(listOf("home"), backStack)
                assertEquals(tab.id, backStack("home").last(), "${backStack("home")}")
            }
        }
    }

    @Test
    fun `a tile detail link opens the detail above home`() = sampleTest {
        given { start() }

        whenever {
            openDeepLink("tiles/Button")
            waitForIdle()
        }

        then {
            assertEquals(listOf("home", "tileDetails"), backStack)
            assertEquals("Button", requests.toScreen("tileDetails").last().queryParameter("event"))
            tile("button_loading_demo").assertExists()
        }
    }

    @Test
    fun `back from a tile detail link shows the tiles tab`() = sampleTest {
        given {
            start()
            openDeepLink("tiles/Button")
            waitForIdle()
        }

        val went = whenever { back().also { waitForIdle() } }

        then {
            assertTrue(went)
            assertEquals(listOf("tiles"), backStack("home"))
        }
    }

    @Test
    fun `an event detail link opens the detail above home`() = sampleTest {
        given { start() }

        whenever {
            openDeepLink("events/Navigate")
            waitForIdle()
        }

        then {
            assertEquals(listOf("home", "eventDetails"), backStack)
            assertEquals("Navigate", requests.toScreen("eventDetails").last().queryParameter("event"))
        }
    }

    @Test
    fun `back from an event detail link shows the events tab`() = sampleTest {
        given {
            start()
            openDeepLink("events/Navigate")
            waitForIdle()
        }

        val went = whenever { back().also { waitForIdle() } }

        then {
            assertTrue(went)
            assertEquals(listOf("events"), backStack("home"))
        }
    }

    @Test
    fun `the pagination sample opens above home`() = sampleTest(initialDeepLink = "pagination") {
        whenever { start() }

        then { assertEquals(listOf("home", "paginationSample"), backStack) }
    }
}
