package dev.catbit.mosaic.core.data.schemas.event.events.file

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class SaveFileEventSchemaContractTest {

    @Test
    fun saveFileEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            SaveFileEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                fileName = "fileName",
                overrideIfExists = true
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "fileName", "overrideIfExists"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun saveFileEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"SaveFile","id":"id","trigger":{"type":"OnClick"},"fileName":"fileName","overrideIfExists":true}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                SaveFileEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    fileName = "fileName",
                    overrideIfExists = true
                ),
                decoded
            )
        }
    }
}
