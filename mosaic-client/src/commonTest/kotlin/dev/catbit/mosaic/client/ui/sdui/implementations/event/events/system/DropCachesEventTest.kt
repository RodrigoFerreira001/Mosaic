package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.system

import dev.catbit.mosaic.client.data.data_sources.database.MosaicDatabase
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data.failingStorage
import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.schemas.event.events.system.DropCachesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DropCachesEventTest : PlatformUiTest() {

    private fun drop(screens: Boolean, graph: Boolean, version: Boolean) =
        DropCachesEventSchema("drop", EventTriggers.onClick(), outcomes().toPersistentList(), screens, graph, version)

    private val EventHarness.database get() = screen.koin.get<MosaicDatabase>()

    private suspend fun EventHarness.fill() {
        database.setInitialGraph(GraphResponse(entries = persistentListOf(GraphResponse.Entry("home", persistentListOf(), persistentListOf(), persistentListOf(), persistentListOf())), startEntryId = "home"))
        database.setScreen("home", ScreenResponse(id = "home", tiles = persistentListOf(), navigationDrawerTiles = null, events = null))
        database.setCacheVersion(4)
    }

    private suspend fun EventHarness.kept() = listOf(database.getScreen("home") != null, database.getInitialGraph() != null, database.getCacheVersion() != null)

    @Test
    fun eachFlagDropsOnlyItsOwnCacheAndOnSuccessFiresWithoutData() = eventTest(storage = true) { harness ->
        val table = given {
            mapOf(
                drop(screens = true, graph = false, version = false) to listOf(false, true, true),
                drop(screens = false, graph = true, version = false) to listOf(true, false, true),
                drop(screens = false, graph = false, version = true) to listOf(true, true, false)
            )
        }

        forEachCase(table) { (event, kept) ->
            given { harness.fill() }

            whenever { harness.runToEnd(event) }

            then { assertEquals(kept, harness.kept()) }
        }

        then { assertEquals<List<Pair<String, Any?>>>(List(3) { "onSuccess" to null }, harness.received) }
    }

    @Test
    fun allFlagsDropEverythingAndNoFlagDropsNothing() = eventTest(storage = true) { harness ->
        given {
            harness.fill()
            harness.runToEnd(drop(screens = false, graph = false, version = false))
            assertEquals(listOf(true, true, true), harness.kept())
        }

        whenever { harness.runToEnd(drop(screens = true, graph = true, version = true)) }

        then {
            assertEquals(listOf(false, false, false), harness.kept())
            assertEquals(List(2) { "onSuccess" }, harness.ran)
        }
    }

    @Test
    fun aFailureFiresOnFailureWithTheErrorAndIsLogged() = eventTest(additionalModule = failingStorage) { harness ->
        whenever { harness.runToEnd(drop(screens = true, graph = true, version = true)) }

        then {
            assertEquals("dropCaches", assertIs<UnsupportedOperationException>(harness.dataOf("onFailure")).message)
            harness.screen.logger.errors.single().let { assertTrue(it.startsWith("DropCachesEventRunner"), it) }
        }
    }
}
