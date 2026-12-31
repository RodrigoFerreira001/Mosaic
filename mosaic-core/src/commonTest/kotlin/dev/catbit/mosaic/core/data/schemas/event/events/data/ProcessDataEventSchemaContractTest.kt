package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ProcessDataEventSchemaContractTest {

    @Test
    fun processDataEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ProcessDataEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                processWith = "processWith"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "processWith"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun processDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"ProcessData","id":"id","trigger":{"type":"OnClick"},"processWith":"processWith"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                ProcessDataEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    processWith = "processWith"
                ),
                decoded
            )
        }
    }
}
