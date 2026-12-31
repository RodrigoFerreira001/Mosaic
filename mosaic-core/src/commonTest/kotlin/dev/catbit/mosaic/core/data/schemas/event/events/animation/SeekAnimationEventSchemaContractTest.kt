package dev.catbit.mosaic.core.data.schemas.event.events.animation

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class SeekAnimationEventSchemaContractTest {

    @Test
    fun seekAnimationEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            SeekAnimationEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                tileId = "tileId",
                fraction = 0.25f
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "tileId", "fraction"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun seekAnimationEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"SeekAnimation","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId","fraction":0.375}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                SeekAnimationEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    tileId = "tileId",
                    fraction = 0.375f
                ),
                decoded
            )
        }
    }
}
