package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.pull_to_refresh

import dev.catbit.mosaic.core.data.schemas.event.events.pull_to_refresh.StopRefreshingEventSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PullToRefreshTileSchema
import dev.catbit.mosaic.client.exceptions.TileNotFoundException
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

private fun refresh(isRefreshing: Boolean) = PullToRefreshTileSchema(
    id = "refresh", tiles = persistentListOf(checkbox("content")), events = null, style = wrapStyle,
    searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, isRefreshing = isRefreshing
)

class StopRefreshingEventTest {

    private fun stop(id: String) = StopRefreshingEventSchema("stop", EventTriggers.onClick(), outcomes().toPersistentList(), id)

    private val dev.catbit.mosaic.client.test.support.EventHarness.refreshing
        get() = assertIs<PullToRefreshTileSchema>(screen.find("refresh")).isRefreshing

    @Test
    fun aRefreshingTileStopsAndOnSuccessFiresWithoutData() = eventTest(listOf(refresh(true))) { harness ->
        whenever { harness.run(stop("refresh")) }

        then {
            assertFalse(harness.refreshing)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun aTileThatIsNotRefreshingStaysSoAndOnSuccessStillFires() = eventTest(listOf(refresh(false))) { harness ->
        whenever { harness.run(stop("refresh"), stop("refresh")) }

        then {
            assertFalse(harness.refreshing)
            assertEquals(List(2) { "onSuccess" }, harness.ran)
        }
    }

    @Test
    fun aTileOfAnotherTypeIgnoresTheSignalAndOnSuccessStillFires() = eventTest(listOf(refresh(true), checkbox("leaf", checked = true))) { harness ->
        whenever { harness.run(stop("leaf")) }

        then {
            assertEquals(checkbox("leaf", checked = true), assertIs<CheckboxTileSchema>(harness.screen.find("leaf")).copy(events = null))
            assertTrue(harness.refreshing)
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun anUnknownIdFiresOnFailureWithTheError() = eventTest(listOf(refresh(true))) { harness ->
        whenever { harness.run(stop("missing")) }

        then {
            assertEquals("No tile with id 'missing' found", assertIs<TileNotFoundException>(harness.dataOf("onFailure")).message)
            assertEquals(listOf("onFailure"), harness.ran)
            assertTrue(harness.refreshing)
        }
    }
}
