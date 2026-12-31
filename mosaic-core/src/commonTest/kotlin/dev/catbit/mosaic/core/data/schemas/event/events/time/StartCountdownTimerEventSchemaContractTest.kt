package dev.catbit.mosaic.core.data.schemas.event.events.time

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class StartCountdownTimerEventSchemaContractTest {

    @Test
    fun startCountdownTimerEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            StartCountdownTimerEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                timerData = StartCountdownTimerEventSchema.TimerData.Milliseconds(
                    initial = 4L,
                    step = 5L
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "timerData"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun startCountdownTimerEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"StartCountdownTimer","id":"id","trigger":{"type":"OnClick"},"timerData":{"type":"Milliseconds","initial":6,"step":7}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                StartCountdownTimerEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    timerData = StartCountdownTimerEventSchema.TimerData.Milliseconds(
                        initial = 6L,
                        step = 7L
                    )
                ),
                decoded
            )
        }
    }

    @Test
    fun timerDataMillisecondsTravelsWithEveryField() = testCase {
        val schema = given {
            StartCountdownTimerEventSchema.TimerData.Milliseconds(
                initial = 8L,
                step = 9L
            )
        }

        val wire = whenever { Contract.roundTrip(StartCountdownTimerEventSchema.TimerData.serializer(), schema) }

        then {
            assertEquals(setOf("type", "initial", "step"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun timerDataSecondsTravelsWithEveryField() = testCase {
        val schema = given {
            StartCountdownTimerEventSchema.TimerData.Seconds(
                initial = 10,
                step = 2
            )
        }

        val wire = whenever { Contract.roundTrip(StartCountdownTimerEventSchema.TimerData.serializer(), schema) }

        then {
            assertEquals(setOf("type", "initial", "step"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
