package dev.catbit.mosaic.core.data.schemas.event.events.system

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class BroadcastToSystemEventSchemaContractTest {

    @Test
    fun broadcastToSystemEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            BroadcastToSystemEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                broadcastId = "broadcastId",
                data = BroadcastToSystemEventSchema.BroadcastData.Incoming
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "broadcastId", "data"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun broadcastToSystemEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"BroadcastToSystem","id":"id","trigger":{"type":"OnClick"},"broadcastId":"broadcastId","data":{"type":"Incoming"}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                BroadcastToSystemEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    broadcastId = "broadcastId",
                    data = BroadcastToSystemEventSchema.BroadcastData.Incoming
                ),
                decoded
            )
        }
    }

    @Test
    fun broadcastDataInlineTravelsWithEveryField() = testCase {
        val schema = given {
            BroadcastToSystemEventSchema.BroadcastData.Inline(
                data = "any-data"
            )
        }

        val wire = whenever { Contract.roundTrip(BroadcastToSystemEventSchema.BroadcastData.serializer(), schema) }

        then {
            assertEquals(setOf("type", "data"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
