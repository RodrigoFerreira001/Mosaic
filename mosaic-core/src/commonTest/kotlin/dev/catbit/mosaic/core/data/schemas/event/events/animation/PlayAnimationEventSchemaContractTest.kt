package dev.catbit.mosaic.core.data.schemas.event.events.animation

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class PlayAnimationEventSchemaContractTest {

    @Test
    fun playAnimationEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            PlayAnimationEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                tileId = "tileId",
                fromStart = false,
                reverse = true,
                speed = 0.125f
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "tileId", "fromStart", "reverse", "speed"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun playAnimationEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"PlayAnimation","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                PlayAnimationEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    tileId = "tileId",
                    fromStart = true,
                    reverse = false,
                    speed = 1.0f
                ),
                decoded
            )
        }
    }
}
