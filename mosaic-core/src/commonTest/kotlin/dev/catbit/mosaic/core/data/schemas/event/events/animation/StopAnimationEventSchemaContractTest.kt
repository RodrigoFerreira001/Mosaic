package dev.catbit.mosaic.core.data.schemas.event.events.animation

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class StopAnimationEventSchemaContractTest {

    @Test
    fun stopAnimationEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            StopAnimationEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                tileId = "tileId",
                reset = false
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "tileId", "reset"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun stopAnimationEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"StopAnimation","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                StopAnimationEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    tileId = "tileId",
                    reset = true
                ),
                decoded
            )
        }
    }
}
