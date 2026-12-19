package dev.catbit.mosaic.sample.server

import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
import dev.catbit.mosaic.sample.core.triggers.SampleTriggerRegistry
import dev.catbit.mosaic.sample.server.endpoints.initial_graph.sampleInitialGraph
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.events.eventCatalogEntries
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.testingPages
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tiles.tileCatalogEntries
import dev.catbit.mosaic.server.test.SchemaNode
import dev.catbit.mosaic.server.test.TestRequest
import dev.catbit.mosaic.server.test.assertValid
import dev.catbit.mosaic.server.test.ktorServer
import io.ktor.server.application.Application
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.fail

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

    @Test
    fun `every screen of the showroom round-trips, has unique ids and only listens to triggers its parents fire`() {
        val problems = mutableListOf<String>()
        ktorServer(Application::module).use { server ->
            runBlocking {
                pages().forEach { (screenId, query) ->
                    val label = "/screens/$screenId" + query.entries.joinToString("") { "?${it.key}=${it.value.first()}" }
                    val response = server.handle(TestRequest("GET", "/screens/$screenId", query, emptyMap(), null))
                    if (response.status != 200) {
                        problems += "$label answered ${response.status}"
                        return@forEach
                    }
                    val screen = serializer.json.decodeFromString(ScreenResponse.serializer(), response.body.decodeToString())
                    runCatching { screen.assertValid(serializer, registry) { it.isFailureNeverFiredDemo() } }
                        .onFailure { problems += "$label\n${it.message}" }
                }
            }
        }
        if (problems.isNotEmpty()) fail("${problems.size} showroom screens have problems:\n\n" + problems.joinToString("\n\n"))
    }
}
