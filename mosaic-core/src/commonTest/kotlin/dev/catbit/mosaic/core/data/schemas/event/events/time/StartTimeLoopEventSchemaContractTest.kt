package dev.catbit.mosaic.core.data.schemas.event.events.time

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class StartTimeLoopEventSchemaContractTest {

    @Test
    fun startTimeLoopEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            StartTimeLoopEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                timeData = StartTimeLoopEventSchema.TimeData.Milliseconds(
                    delay = 3L
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "timeData"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun startTimeLoopEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"StartTimeLoop","id":"id","trigger":{"type":"OnClick"},"timeData":{"type":"Milliseconds","delay":4}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                StartTimeLoopEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    timeData = StartTimeLoopEventSchema.TimeData.Milliseconds(
                        delay = 4L
                    )
                ),
                decoded
            )
        }
    }

    @Test
    fun timeDataMillisecondsTravelsWithEveryField() = testCase {
        val schema = given {
            StartTimeLoopEventSchema.TimeData.Milliseconds(
                delay = 5L
            )
        }

        val wire = whenever { Contract.roundTrip(StartTimeLoopEventSchema.TimeData.serializer(), schema) }

        then {
            assertEquals(setOf("type", "delay"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun timeDataSecondsTravelsWithEveryField() = testCase {
        val schema = given {
            StartTimeLoopEventSchema.TimeData.Seconds(
                delay = 6
            )
        }

        val wire = whenever { Contract.roundTrip(StartTimeLoopEventSchema.TimeData.serializer(), schema) }

        then {
            assertEquals(setOf("type", "delay"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
