package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.events.tiles.GetTileChildrenCountEventSchema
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

class GetTileChildrenCountEventTest {

    private fun count(group: String) = GetTileChildrenCountEventSchema("count", EventTriggers.onClick(), outcomes().toPersistentList(), group)

    @Test
    fun onSuccessCarriesTheNumberOfChildren() = eventTest(screenTiles) { harness ->
        whenever { harness.run(count("group")) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to 3), harness.received) }
    }

    @Test
    fun theCountFollowsTheCurrentChildren() = eventTest(screenTiles) { harness ->
        whenever { harness.run(WipeTilesEventSchema("wipe", EventTriggers.onClick(), null, "group"), count("group")) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to 0), harness.received) }
    }

    @Test
    fun aLeafTileFiresOnFailureWithoutData() = eventTest(screenTiles) { harness ->
        whenever { harness.run(count("leaf")) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received) }
    }

    @Test
    fun anUnknownGroupFiresOnFailureWithoutData() = eventTest(screenTiles) { harness ->
        whenever { harness.run(count("missing")) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received) }
    }
}
