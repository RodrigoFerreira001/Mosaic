package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.events.tiles.RemoveTilesEventSchema
import dev.catbit.mosaic.client.exceptions.TileNotFoundException
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private val screenTiles = listOf(column("group", checkbox("a"), checkbox("b"), checkbox("c")), checkbox("leaf"))

private fun EventHarness.assertNotFound(id: String) {
    val failure = assertIs<TileNotFoundException>(dataOf("onFailure"))
    assertEquals("No tile with id '$id' found", failure.message)
    assertTrue(screen.logger.errors.any { id in it }, "${screen.logger.errors}")
}

class RemoveTilesEventTest {

    private fun remove(group: String, vararg ids: String) =
        RemoveTilesEventSchema("remove", EventTriggers.onClick(), outcomes().toPersistentList(), group, ids.toList().toPersistentList())

    @Test
    fun theListedChildrenAreRemovedAndOnSuccessFiresWithoutData() = eventTest(screenTiles) { harness ->
        whenever { harness.run(remove("group", "a", "c")) }

        then {
            assertEquals(listOf("b"), harness.screen.childIds("group"))
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun idsThatAreNotChildrenAreIgnored() = eventTest(screenTiles) { harness ->
        whenever { harness.run(remove("group", "b", "leaf", "missing")) }

        then {
            assertEquals(listOf("a", "c"), harness.screen.childIds("group"))
            assertTrue(harness.screen.find("leaf") != null)
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun aLeafTileAsTheGroupChangesNothingAndStillSucceeds() = eventTest(screenTiles) { harness ->
        whenever { harness.run(remove("leaf", "a")) }

        then {
            assertEquals(listOf("a", "b", "c"), harness.screen.childIds("group"))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun anUnknownGroupFiresOnFailureWithTheErrorAndLogsIt() = eventTest(screenTiles) { harness ->
        whenever { harness.run(remove("missing", "a")) }

        then {
            assertEquals(listOf("a", "b", "c"), harness.screen.childIds("group"))
            harness.assertNotFound("missing")
        }
    }
}
