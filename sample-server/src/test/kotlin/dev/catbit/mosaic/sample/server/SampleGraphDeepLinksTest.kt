package dev.catbit.mosaic.sample.server

import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.sample.server.endpoints.initial_graph.sampleInitialGraph
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.home.HomeEntries
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SampleGraphDeepLinksTest {

    private val graph = sampleInitialGraph()

    private val deepLinks: List<DeepLinkSchema> = graph.entries.flatMap { it.deepLinks }

    private fun link(pattern: String) = deepLinks.single { it.pattern == pattern }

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
    fun `every home tab has a link that opens home then the tab`() {
        HomeEntries.entries.forEach { tab ->
            val route = link("home/${tab.id}").route

            assertEquals(listOf("root" to "home", "home" to tab.id), route.map { it.navigatorId to it.screenId })
        }
    }

    @Test
    fun `tile and event details open home on their catalog tab with the detail as target`() {
        assertEquals(
            listOf("root" to "home", "home" to "tiles", "root" to "tileDetails"),
            link("tiles/{event}").route.map { it.navigatorId to it.screenId }
        )
        assertEquals(
            listOf("root" to "home", "home" to "events", "root" to "eventDetails"),
            link("events/{event}").route.map { it.navigatorId to it.screenId }
        )
    }

    @Test
    fun `the pagination sample opens above home`() {
        assertEquals(listOf("home", "paginationSample"), link("pagination").route.map { it.screenId })
    }
}
