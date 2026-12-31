package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ReplaceTilesEventSchemaContractTest {

    @Test
    fun replaceTilesEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ReplaceTilesEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                groupingTileId = "groupingTileId",
                tiles = persistentListOf(Contract.tile)
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "groupingTileId", "tiles"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun replaceTilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"ReplaceTiles","id":"id","trigger":{"type":"OnClick"},"groupingTileId":"groupingTileId","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                ReplaceTilesEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    groupingTileId = "groupingTileId",
                    tiles = persistentListOf(Contract.tile)
                ),
                decoded
            )
        }
    }
}
