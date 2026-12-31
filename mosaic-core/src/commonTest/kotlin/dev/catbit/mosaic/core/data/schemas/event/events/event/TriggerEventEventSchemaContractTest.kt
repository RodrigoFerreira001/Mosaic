package dev.catbit.mosaic.core.data.schemas.event.events.event

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class TriggerEventEventSchemaContractTest {

    @Test
    fun triggerEventEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TriggerEventEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                eventId = "eventId"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "eventId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun triggerEventEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"TriggerEvent","id":"id","trigger":{"type":"OnClick"},"eventId":"eventId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                TriggerEventEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    eventId = "eventId"
                ),
                decoded
            )
        }
    }
}
