package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.events.tiles.CheckIfTileContainsChildrenEventSchema
import dev.catbit.mosaic.client.exceptions.TileNotFoundException
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private val nestedTiles = listOf(column("group", checkbox("a"), column("inner", checkbox("deep"))), column("empty"), checkbox("leaf"))

class CheckIfTileContainsChildrenEventTest {

    private fun EventHarness.check(group: String, vararg ids: String): List<Pair<String, Any?>> {
        received.clear()
        run(CheckIfTileContainsChildrenEventSchema("check", EventTriggers.onClick(), outcomes().toPersistentList(), group, ids.toList().toPersistentList()))
        return received.toList()
    }

    @Test
    fun onSuccessFiresWithoutDataWhenEveryIdIsADirectChild() = eventTest(nestedTiles) { harness ->
        assertEquals(listOf<Pair<String, Any?>>("onSuccess" to null), harness.check("group", "inner", "a"))
    }

    @Test
    fun childrenThatAreNotListedAreIgnored() = eventTest(nestedTiles) { harness ->
        assertEquals(listOf<Pair<String, Any?>>("onSuccess" to null), harness.check("group", "a"))
    }

    @Test
    fun aNestedIdIsNotADirectChild() = eventTest(nestedTiles) { harness ->
        assertEquals(listOf<Pair<String, Any?>>("onFailure" to null), harness.check("group", "a", "deep"))
    }

    @Test
    fun oneMissingIdFiresOnFailureWithoutData() = eventTest(nestedTiles) { harness ->
        assertEquals(listOf<Pair<String, Any?>>("onFailure" to null), harness.check("group", "a", "missing"))
    }

    @Test
    fun anEmptyListSucceedsOnAnyContainerEvenAnEmptyOne() = eventTest(nestedTiles) { harness ->
        assertEquals(listOf<Pair<String, Any?>>("onSuccess" to null), harness.check("empty"))
        assertEquals(listOf<Pair<String, Any?>>("onSuccess" to null), harness.check("group"))
    }

    @Test
    fun aLeafTileOrAnUnknownIdFiresOnFailure() = eventTest(nestedTiles) { harness ->
        assertEquals(listOf<Pair<String, Any?>>("onFailure" to null), harness.check("leaf"))
        assertEquals(listOf<Pair<String, Any?>>("onFailure" to null), harness.check("missing"))
    }
}
