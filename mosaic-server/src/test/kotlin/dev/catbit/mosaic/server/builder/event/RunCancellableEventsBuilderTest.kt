package dev.catbit.mosaic.server.builder.event

import dev.catbit.mosaic.core.data.schemas.event.events.event.RunCancellableEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.time.StartCountdownTimerEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.event.RunCancellableEvents
import dev.catbit.mosaic.server.builder.event.builders.time.milliseconds
import dev.catbit.mosaic.server.builder.event.builders.time.seconds
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class RunCancellableEventsBuilderTest {

    private fun build(block: EventSchemaBuilderScope.() -> Unit) = EventSchemaBuilderScope().apply(block).build().single()

    @Test
    fun `the job is not tied to the screen unless asked`() = testCase {
        val event = whenever {
            build { RunCancellableEvents(trigger = EventTriggers.onClick(), cancellableEventId = "job") } as RunCancellableEventsEventSchema
        }

        then { assertFalse(event.tieToScreenLifecycle) }
    }

    @Test
    fun `tieToScreenLifecycle reaches the schema`() = testCase {
        val event = whenever {
            build {
                RunCancellableEvents(trigger = EventTriggers.onClick(), cancellableEventId = "job", tieToScreenLifecycle = true)
            } as RunCancellableEventsEventSchema
        }

        then {
            assertTrue(event.tieToScreenLifecycle)
            assertEquals("job", event.cancellableEventId)
        }
    }

    @Test
    fun `a countdown step of zero is rejected when the screen is built`() = testCase {
        val failures = whenever {
            listOf(
                failureOf { seconds(initial = 5, step = 0) },
                failureOf { milliseconds(initial = 500, step = 0) }
            )
        }

        then { failures.forEach { assertIs<IllegalArgumentException>(it) } }
    }

    @Test
    fun `a negative step or one not below initial is rejected`() = testCase {
        val failures = whenever {
            listOf(
                failureOf { seconds(initial = 5, step = -1) },
                failureOf { seconds(initial = 5, step = 5) }
            )
        }

        then { failures.forEach { assertIs<IllegalArgumentException>(it) } }
    }

    @Test
    fun `a step of one is the smallest accepted`() = testCase {
        val results = whenever { listOf(seconds(initial = 5, step = 1), milliseconds(initial = 500, step = 1)) }

        then {
            assertEquals(
                listOf(
                    StartCountdownTimerEventSchema.TimerData.Seconds(5, 1),
                    StartCountdownTimerEventSchema.TimerData.Milliseconds(500, 1)
                ),
                results
            )
        }
    }
}
