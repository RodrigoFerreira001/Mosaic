package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class SendDataEventSchemaContractTest {

    @Test
    fun sendDataEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            SendDataEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                dataKey = "dataKey",
                data = "any-data"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "dataKey", "data"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun sendDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"SendData","id":"id","trigger":{"type":"OnClick"},"dataKey":"dataKey"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                SendDataEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    dataKey = "dataKey",
                    data = null
                ),
                decoded
            )
        }
    }
}
