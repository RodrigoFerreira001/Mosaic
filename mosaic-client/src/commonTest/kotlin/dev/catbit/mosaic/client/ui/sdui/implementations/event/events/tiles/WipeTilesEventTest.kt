package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.events.tiles.WipeTilesEventSchema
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

class WipeTilesEventTest {

    private fun wipe(group: String) = WipeTilesEventSchema("wipe", EventTriggers.onClick(), outcomes().toPersistentList(), group)

    @Test
    fun everyChildIsRemovedAndOnSuccessFiresWithoutData() = eventTest(screenTiles) { harness ->
        whenever { harness.run(wipe("group")) }

        then {
            assertEquals(emptyList(), harness.screen.childIds("group"))
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun anEmptyGroupStaysEmptyAndSucceeds() = eventTest(screenTiles) { harness ->
        whenever { harness.run(wipe("group"), wipe("group")) }

        then {
            assertEquals(emptyList(), harness.screen.childIds("group"))
            assertEquals(listOf("onSuccess", "onSuccess"), harness.ran)
        }
    }

    @Test
    fun aLeafTileAsTheGroupChangesNothingAndStillSucceeds() = eventTest(screenTiles) { harness ->
        whenever { harness.run(wipe("leaf")) }

        then {
            assertTrue(harness.screen.find("leaf") != null)
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun anUnknownGroupFiresOnFailureWithTheErrorAndLogsIt() = eventTest(screenTiles) { harness ->
        whenever { harness.run(wipe("missing")) }

        then {
            assertEquals(listOf("a", "b", "c"), harness.screen.childIds("group"))
            harness.assertNotFound("missing")
        }
    }
}
