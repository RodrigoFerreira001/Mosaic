package dev.catbit.mosaic.core.data.models.screen

import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDisplayEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ScreenModelTest {

    private fun divider(id: String) = HorizontalDividerTileSchema(
        id = id, events = null, style = StyleSchema.default(), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE
    )

    @Test
    fun aResponseBecomesAModelWithItsTilesDrawerAndEvents() = testCase {
        val event = given { TriggerEventEventSchema(id = "e", trigger = OnDisplayEventTrigger, events = null, eventId = "target") }

        val response = given {
            ScreenResponse(
                id = "home",
                tiles = persistentListOf(divider("body")),
                navigationDrawerTiles = persistentListOf(divider("drawer")),
                events = persistentListOf(event),
                ttl = "2026-12-21T10:00:00"
            )
        }

        val model = whenever { ScreenModel.fromScreenResponse(response) }

        then {
            assertEquals(listOf<TileSchema>(divider("body")), model.tiles)
            assertEquals<List<TileSchema>?>(listOf(divider("drawer")), model.navigationDrawerTiles)
            assertEquals<List<EventSchema>?>(listOf(event), model.events)
        }
    }

    @Test
    fun aResponseWithoutDrawerOrEventsKeepsThemNull() = testCase {
        val model = whenever {
            ScreenModel.fromScreenResponse(
                ScreenResponse(id = "home", tiles = persistentListOf(), navigationDrawerTiles = null, events = null)
            )
        }

        then {
            assertEquals(emptyList(), model.tiles)
            assertNull(model.navigationDrawerTiles)
            assertNull(model.events)
        }
    }
}
