package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.events.tiles.AddTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.AddTilesEventSchema.InsertionPosition
import dev.catbit.mosaic.client.exceptions.TileNotFoundException
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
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

class AddTilesEventTest {

    private fun add(group: String, position: InsertionPosition, vararg ids: String) = AddTilesEventSchema(
        "add", EventTriggers.onClick(), outcomes().toPersistentList(), group,
        ids.map { checkbox(it) }.toPersistentList(), position
    )

    @Test
    fun startInsertsBeforeEveryChild() = assertInserted(InsertionPosition.Start, "x", "y", "a", "b", "c")

    @Test
    fun endInsertsAfterEveryChild() = assertInserted(InsertionPosition.End, "a", "b", "c", "x", "y")

    @Test
    fun beforeTileInsertsRightBeforeThatChild() = assertInserted(InsertionPosition.BeforeTile("b"), "a", "x", "y", "b", "c")

    @Test
    fun afterTileInsertsRightAfterThatChild() = assertInserted(InsertionPosition.AfterTile("b"), "a", "b", "x", "y", "c")

    @Test
    fun atIndexInsertsAtThatIndex() = assertInserted(InsertionPosition.AtIndex(1), "a", "x", "y", "b", "c")

    @Test
    fun aBeforeTileThatIsNotAChildInsertsAtTheEnd() = assertInserted(InsertionPosition.BeforeTile("leaf"), "a", "b", "c", "x", "y")

    @Test
    fun anAfterTileThatIsNotAChildInsertsAtTheEnd() = assertInserted(InsertionPosition.AfterTile("missing"), "a", "b", "c", "x", "y")

    @Test
    fun anIndexPastTheEndInsertsAtTheEnd() = assertInserted(InsertionPosition.AtIndex(9), "a", "b", "c", "x", "y")

    @Test
    fun aNegativeIndexInsertsAtTheStart() = assertInserted(InsertionPosition.AtIndex(-1), "x", "y", "a", "b", "c")

    @Test
    fun theAddedTilesAreLiveTilesOfTheScreen() = eventTest(screenTiles) { harness ->
        whenever { harness.run(add("group", InsertionPosition.End, "x")) }

        then {
            assertIs<CheckboxTileSchema>(harness.screen.find("x"))
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun idsAreNotCheckedForUniqueness() = eventTest(screenTiles) { harness ->
        whenever { harness.run(add("group", InsertionPosition.End, "a")) }

        then { assertEquals(listOf("a", "b", "c", "a"), harness.screen.childIds("group")) }
    }

    @Test
    fun aLeafTileAsTheGroupInsertsNothingAndStillSucceeds() = eventTest(screenTiles) { harness ->
        whenever { harness.run(add("leaf", InsertionPosition.End, "x")) }

        then {
            assertEquals(null, harness.screen.find("x"))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun anUnknownGroupFiresOnFailureWithTheErrorAndLogsIt() = eventTest(screenTiles) { harness ->
        whenever { harness.run(add("missing", InsertionPosition.End, "x")) }

        then {
            assertEquals(listOf("onFailure"), harness.ran)
            harness.assertNotFound("missing")
        }
    }

    private fun assertInserted(position: InsertionPosition, vararg expected: String) = eventTest(screenTiles) { harness ->
        whenever { harness.run(add("group", position, "x", "y")) }

        then {
            assertEquals(expected.toList(), harness.screen.childIds("group"))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }
}
