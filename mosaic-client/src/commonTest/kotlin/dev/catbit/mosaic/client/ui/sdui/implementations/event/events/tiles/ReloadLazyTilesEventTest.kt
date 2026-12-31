package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.tiles

import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.ReloadLazyTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyTilesTileSchema
import kotlin.test.assertFalse
import dev.catbit.mosaic.client.exceptions.TileNotFoundException
import dev.catbit.mosaic.client.test.support.checkbox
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

private val failedLazy = LazyTilesTileSchema(
    id = "lazy", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
    placeholderTiles = persistentListOf(checkbox("placeholder")), failureTiles = persistentListOf(checkbox("failure")),
    isFailureState = true, url = "https://example.test/tiles", method = HttpMethod.GET, body = null, headers = null
)

class ReloadLazyTilesEventTest {

    private fun reload(id: String) = ReloadLazyTilesEventSchema("reload", EventTriggers.onClick(), outcomes().toPersistentList(), id)

    @Test
    fun theTileLeavesItsFailureStateAndOnSuccessFiresWithoutData() = eventTest(listOf(failedLazy)) { harness ->
        whenever { harness.run(reload("lazy")) }

        then {
            val lazy = assertIs<LazyTilesTileSchema>(harness.screen.find("lazy"))
            assertFalse(lazy.isFailureState)
            assertEquals(null, lazy.tiles)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun aTileThatIsNotLazyTilesIgnoresTheSignalAndOnSuccessStillFires() = eventTest(listOf(failedLazy, checkbox("leaf", checked = true))) { harness ->
        whenever { harness.run(reload("leaf")) }

        then {
            assertEquals(checkbox("leaf", checked = true), assertIs<CheckboxTileSchema>(harness.screen.find("leaf")).copy(events = null))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun anUnknownIdFiresOnFailureWithTheError() = eventTest(listOf(failedLazy)) { harness ->
        whenever { harness.run(reload("missing")) }

        then {
            val failure = assertIs<TileNotFoundException>(harness.dataOf("onFailure"))
            assertEquals("No tile with id 'missing' found", failure.message)
            assertTrue(assertIs<LazyTilesTileSchema>(harness.screen.find("lazy")).isFailureState)
        }
    }
}
