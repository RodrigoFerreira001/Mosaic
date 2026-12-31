package dev.catbit.mosaic.core.data.schemas.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.PolymorphicSerializer

class UpdateEventsEventSchemaContractTest {

    @Test
    fun updateEventsEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            UpdateEventsEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                updates = persistentListOf(UpdateEventsEventSchema.Update(
                    eventId = "eventId",
                    data = persistentMapOf("key" to "any-value")
                ))
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "updates"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun updateEventsEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"UpdateEvents","id":"id","trigger":{"type":"OnClick"},"updates":[{"eventId":"eventId","data":{"key":"any-value"}}]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                UpdateEventsEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    updates = persistentListOf(UpdateEventsEventSchema.Update(
                        eventId = "eventId",
                        data = persistentMapOf("key" to "any-value")
                    ))
                ),
                decoded
            )
        }
    }

    @Test
    fun updateTravelsWithEveryField() = testCase {
        val schema = given {
            UpdateEventsEventSchema.Update(
                eventId = "eventId",
                data = persistentMapOf("key" to "any-value")
            )
        }

        val wire = whenever { Contract.roundTrip(UpdateEventsEventSchema.Update.serializer(), schema) }

        then {
            assertEquals(setOf("eventId", "data"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
