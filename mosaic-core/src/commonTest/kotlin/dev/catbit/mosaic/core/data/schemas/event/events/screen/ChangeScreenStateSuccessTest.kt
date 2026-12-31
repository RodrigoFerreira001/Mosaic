package dev.catbit.mosaic.core.data.schemas.event.events.screen

import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNull

class ChangeScreenStateSuccessTest {

    private val serializer = ChangeScreenStateEventSchema.State.serializer()

    private val divider = """{"type":"HorizontalDivider","id":"d","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE"}"""

    @Test
    fun aSuccessCarriesTheTilesDrawerAndEventsOfTheNewScreen() = testCase {
        val state = whenever {
            Contract.json.decodeFromString(
                serializer,
                """{"type":"Success","data":{"tiles":[$divider],"navigationDrawerTiles":[$divider],"events":[{"type":"TriggerEvent","id":"e","trigger":{"type":"OnClick"},"eventId":"x"}]}}"""
            )
        }

        then {
            val data = assertIs<ChangeScreenStateEventSchema.State.Success>(state).data!!
            assertIs<HorizontalDividerTileSchema>(data.tiles.single())
            assertIs<HorizontalDividerTileSchema>(data.navigationDrawerTiles!!.single())
            assertIs<TriggerEventEventSchema>(data.events!!.single())
        }
    }

    @Test
    fun aSuccessMayLeaveItsDataToTheIncomingData() = testCase {
        val state = whenever { Contract.json.decodeFromString(serializer, """{"type":"Success"}""") }

        then { assertNull(assertIs<ChangeScreenStateEventSchema.State.Success>(state).data) }
    }
}
