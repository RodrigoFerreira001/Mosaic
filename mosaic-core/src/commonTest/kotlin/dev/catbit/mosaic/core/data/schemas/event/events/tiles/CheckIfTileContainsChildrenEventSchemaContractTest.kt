package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class CheckIfTileContainsChildrenEventSchemaContractTest {

    @Test
    fun checkIfTileContainsChildrenEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            CheckIfTileContainsChildrenEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                groupingTileId = "groupingTileId",
                childrenIds = persistentListOf("childrenIds")
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "groupingTileId", "childrenIds"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun checkIfTileContainsChildrenEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"CheckIfTileContainsChildren","id":"id","trigger":{"type":"OnClick"},"groupingTileId":"groupingTileId","childrenIds":["childrenIds"]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                CheckIfTileContainsChildrenEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    groupingTileId = "groupingTileId",
                    childrenIds = persistentListOf("childrenIds")
                ),
                decoded
            )
        }
    }
}
