package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class RemoveTilesEventSchemaContractTest {

    @Test
    fun removeTilesEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            RemoveTilesEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                groupingTileId = "groupingTileId",
                tileIds = persistentListOf("tileIds")
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "groupingTileId", "tileIds"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun removeTilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"RemoveTiles","id":"id","trigger":{"type":"OnClick"},"groupingTileId":"groupingTileId","tileIds":["tileIds"]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                RemoveTilesEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    groupingTileId = "groupingTileId",
                    tileIds = persistentListOf("tileIds")
                ),
                decoded
            )
        }
    }
}
