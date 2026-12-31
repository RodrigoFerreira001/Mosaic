package dev.catbit.mosaic.core.data.schemas.event.events.file

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ListFilesEventSchemaContractTest {

    @Test
    fun listFilesEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ListFilesEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                directory = "directory"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "directory"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun listFilesEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"ListFiles","id":"id","trigger":{"type":"OnClick"},"directory":"directory"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                ListFilesEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    directory = "directory"
                ),
                decoded
            )
        }
    }
}
