package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class WipeTilesEventSchemaContractTest {

    @Test
    fun wipeTilesEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            WipeTilesEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                groupingTileId = "groupingTileId"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "groupingTileId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun wipeTilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"WipeTiles","id":"id","trigger":{"type":"OnClick"},"groupingTileId":"groupingTileId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                WipeTilesEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    groupingTileId = "groupingTileId"
                ),
                decoded
            )
        }
    }
}
