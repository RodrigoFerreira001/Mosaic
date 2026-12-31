package dev.catbit.mosaic.sample.server

import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
import dev.catbit.mosaic.sample.core.triggers.SampleTriggerRegistry
import dev.catbit.mosaic.sample.server.endpoints.initial_graph.sampleInitialGraph
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.events.eventCatalogEntries
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.testingPages
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tiles.tileCatalogEntries
import dev.catbit.mosaic.server.test.MosaicTestServer
import dev.catbit.mosaic.server.test.SchemaNode
import dev.catbit.mosaic.server.test.TestRequest
import dev.catbit.mosaic.server.test.assertValid
import dev.catbit.mosaic.server.test.ktorServer
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import io.ktor.server.application.Application
import kotlin.test.Test
import kotlin.test.assertTrue

private val FAILURE_NEVER_FIRED_DEMOS = setOf("DisplayNavigationDrawer", "DismissNavigationDrawer", "DismissSnackbar")

private fun SchemaNode.isFailureNeverFiredDemo() =
    trigger == "OnFailure" && parent?.type in FAILURE_NEVER_FIRED_DEMOS

private val DETAIL_SCREENS = setOf("tileDetails", "tileDetailsAlt", "eventDetails", "eventDetailsAlt")

class SampleScreensValidTest {

    private val serializer = sampleMosaicSerializer()
    private val registry = BuiltInTriggerRegistry + SampleTriggerRegistry

    private fun pages(): List<Pair<String, Map<String, List<String>>>> =
        sampleInitialGraph().entries.map { it.screenId }.distinct()
            .filter { it !in DETAIL_SCREENS }
            .map { it to emptyMap<String, List<String>>() } +
            tileCatalogEntries.map { "tileDetails" to mapOf("event" to listOf(it.name)) } +
            eventCatalogEntries.map { "eventDetails" to mapOf("event" to listOf(it.name)) } +
            listOf("testing" to emptyMap<String, List<String>>()) +
            testingPages.map { "docPage" to mapOf("page" to listOf(it.id)) }

    /** What is wrong with the screen, or `null`. */
    private suspend fun MosaicTestServer.problemOf(screenId: String, query: Map<String, List<String>>): String? {
        val response = handle(TestRequest("GET", "/screens/$screenId", query, emptyMap(), null))
        if (response.status != 200) return "answered ${response.status}"
        val screen = serializer.json.decodeFromString(ScreenResponse.serializer(), response.body.decodeToString())
        return failureOf { screen.assertValid(serializer, registry) { it.isFailureNeverFiredDemo() } }?.message
    }

    @Test
    fun `every screen of the showroom round-trips, has unique ids and only listens to triggers its parents fire`() = coroutineTestCase {
        val problems = whenever {
            ktorServer(Application::module).use { server ->
                pages().mapNotNull { (screenId, query) ->
                    val label = "/screens/$screenId" + query.entries.joinToString("") { "?${it.key}=${it.value.first()}" }
                    server.problemOf(screenId, query)?.let { "$label\n$it" }
                }
            }
        }

        then { assertTrue(problems.isEmpty(), "${problems.size} showroom screens have problems:\n\n" + problems.joinToString("\n\n")) }
    }
}
