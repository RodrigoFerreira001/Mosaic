package dev.catbit.mosaic.core.data.schemas.event.events.file

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class GetFileEventSchemaContractTest {

    @Test
    fun getFileEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            GetFileEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                fileName = "fileName",
                outputType = FileOutputType.Base64
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "fileName", "outputType"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun getFileEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"GetFile","id":"id","trigger":{"type":"OnClick"},"fileName":"fileName"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                GetFileEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    fileName = "fileName",
                    outputType = FileOutputType.ArrayOfBytes
                ),
                decoded
            )
        }
    }
}
