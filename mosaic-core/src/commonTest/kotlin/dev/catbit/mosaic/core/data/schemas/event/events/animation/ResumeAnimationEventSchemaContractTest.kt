package dev.catbit.mosaic.core.data.schemas.event.events.animation

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ResumeAnimationEventSchemaContractTest {

    @Test
    fun resumeAnimationEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ResumeAnimationEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                tileId = "tileId"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "tileId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun resumeAnimationEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"ResumeAnimation","id":"id","trigger":{"type":"OnClick"},"tileId":"tileId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                ResumeAnimationEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    tileId = "tileId"
                ),
                decoded
            )
        }
    }
}
