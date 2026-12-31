package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.events.tiles.CheckIfTileContainsChildrenEventSchema
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

private val nestedTiles = listOf(column("group", checkbox("a"), column("inner", checkbox("deep"))), column("empty"), checkbox("leaf"))

class CheckIfTileContainsChildrenEventTest {

    private fun EventHarness.check(group: String, vararg ids: String): List<Pair<String, Any?>> {
        received.clear()
        run(CheckIfTileContainsChildrenEventSchema("check", EventTriggers.onClick(), outcomes().toPersistentList(), group, ids.toList().toPersistentList()))
        return received.toList()
    }

    @Test
    fun onSuccessFiresWithoutDataWhenEveryIdIsADirectChild() = eventTest(nestedTiles) { harness ->
        val result = whenever { harness.check("group", "inner", "a") }

        then { assertEquals(listOf<Pair<String, Any?>>("onSuccess" to null), result) }
    }

    @Test
    fun childrenThatAreNotListedAreIgnored() = eventTest(nestedTiles) { harness ->
        val result = whenever { harness.check("group", "a") }

        then { assertEquals(listOf<Pair<String, Any?>>("onSuccess" to null), result) }
    }

    @Test
    fun aNestedIdIsNotADirectChild() = eventTest(nestedTiles) { harness ->
        val result = whenever { harness.check("group", "a", "deep") }

        then { assertEquals(listOf<Pair<String, Any?>>("onFailure" to null), result) }
    }

    @Test
    fun oneMissingIdFiresOnFailureWithoutData() = eventTest(nestedTiles) { harness ->
        val result = whenever { harness.check("group", "a", "missing") }

        then { assertEquals(listOf<Pair<String, Any?>>("onFailure" to null), result) }
    }

    @Test
    fun anEmptyListSucceedsOnAnyContainerEvenAnEmptyOne() = eventTest(nestedTiles) { harness ->
        val results = whenever { listOf(harness.check("empty"), harness.check("group")) }

        then { assertEquals(listOf(listOf<Pair<String, Any?>>("onSuccess" to null), listOf<Pair<String, Any?>>("onSuccess" to null)), results) }
    }

    @Test
    fun aLeafTileOrAnUnknownIdFiresOnFailure() = eventTest(nestedTiles) { harness ->
        val results = whenever { listOf(harness.check("leaf"), harness.check("missing")) }

        then { assertEquals(listOf(listOf<Pair<String, Any?>>("onFailure" to null), listOf<Pair<String, Any?>>("onFailure" to null)), results) }
    }
}
