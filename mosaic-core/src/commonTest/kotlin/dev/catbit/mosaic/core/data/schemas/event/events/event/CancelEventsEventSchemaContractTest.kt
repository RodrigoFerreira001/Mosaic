package dev.catbit.mosaic.core.data.schemas.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class CancelEventsEventSchemaContractTest {

    @Test
    fun cancelEventsEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            CancelEventsEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                cancellableEventId = "cancellableEventId"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "cancellableEventId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun cancelEventsEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"CancelEvents","id":"id","trigger":{"type":"OnClick"},"cancellableEventId":"cancellableEventId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                CancelEventsEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    cancellableEventId = "cancellableEventId"
                ),
                decoded
            )
        }
    }
}
