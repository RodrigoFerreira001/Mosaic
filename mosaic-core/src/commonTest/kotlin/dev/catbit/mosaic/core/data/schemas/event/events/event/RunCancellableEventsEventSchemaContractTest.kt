package dev.catbit.mosaic.core.data.schemas.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class RunCancellableEventsEventSchemaContractTest {

    @Test
    fun runCancellableEventsEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            RunCancellableEventsEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                cancellableEventId = "cancellableEventId",
                tieToScreenLifecycle = true
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "cancellableEventId", "tieToScreenLifecycle"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun runCancellableEventsEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"RunCancellableEvents","id":"id","trigger":{"type":"OnClick"},"cancellableEventId":"cancellableEventId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                RunCancellableEventsEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    cancellableEventId = "cancellableEventId",
                    tieToScreenLifecycle = false
                ),
                decoded
            )
        }
    }
}
