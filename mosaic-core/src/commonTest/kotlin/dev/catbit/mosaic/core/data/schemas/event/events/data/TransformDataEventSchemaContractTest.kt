package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class TransformDataEventSchemaContractTest {

    @Test
    fun transformDataEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TransformDataEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                template = "any-template",
                applyPerItem = true
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "template", "applyPerItem"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun transformDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"TransformData","id":"id","trigger":{"type":"OnClick"},"template":"any-template"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                TransformDataEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    template = "any-template",
                    applyPerItem = false
                ),
                decoded
            )
        }
    }
}
