package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.events.tiles.ReplaceTilesEventSchema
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

class ReplaceTilesEventTest {

    private fun replace(group: String, vararg ids: String) =
        ReplaceTilesEventSchema("replace", EventTriggers.onClick(), outcomes().toPersistentList(), group, ids.map { checkbox(it) }.toPersistentList())

    @Test
    fun theChildrenBecomeTheGivenTilesAndOnSuccessFiresWithoutData() = eventTest(screenTiles) { harness ->
        whenever { harness.run(replace("group", "y", "x")) }

        then {
            assertEquals(listOf("y", "x"), harness.screen.childIds("group"))
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun anEmptyListEmptiesTheGroup() = eventTest(screenTiles) { harness ->
        whenever { harness.run(replace("group")) }

        then {
            assertEquals(emptyList(), harness.screen.childIds("group"))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun aLeafTileAsTheGroupChangesNothingAndStillSucceeds() = eventTest(screenTiles) { harness ->
        whenever { harness.run(replace("leaf", "x")) }

        then {
            assertEquals(null, harness.screen.find("x"))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun anUnknownGroupFiresOnFailureWithTheErrorAndLogsIt() = eventTest(screenTiles) { harness ->
        whenever { harness.run(replace("missing", "x")) }

        then {
            assertEquals(listOf("a", "b", "c"), harness.screen.childIds("group"))
            harness.assertNotFound("missing")
        }
    }
}
