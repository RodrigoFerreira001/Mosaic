package dev.catbit.mosaic.server.builder.event

import dev.catbit.mosaic.core.data.schemas.event.events.event.RunCancellableEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.time.StartCountdownTimerEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.event.RunCancellableEvents
import dev.catbit.mosaic.server.builder.event.builders.time.milliseconds
import dev.catbit.mosaic.server.builder.event.builders.time.seconds
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RunCancellableEventsBuilderTest {

    private fun build(block: EventSchemaBuilderScope.() -> Unit) = EventSchemaBuilderScope().apply(block).build().single()

    @Test
    fun `the job is not tied to the screen unless asked`() {
        val event = build { RunCancellableEvents(trigger = EventTriggers.onClick(), cancellableEventId = "job") } as RunCancellableEventsEventSchema

        assertFalse(event.tieToScreenLifecycle)
    }

    @Test
    fun `tieToScreenLifecycle reaches the schema`() {
        val event = build {
            RunCancellableEvents(trigger = EventTriggers.onClick(), cancellableEventId = "job", tieToScreenLifecycle = true)
        } as RunCancellableEventsEventSchema

        assertTrue(event.tieToScreenLifecycle)
        assertEquals("job", event.cancellableEventId)
    }

    @Test
    fun `a countdown step of zero is rejected when the screen is built`() {
        assertFailsWith<IllegalArgumentException> { seconds(initial = 5, step = 0) }
        assertFailsWith<IllegalArgumentException> { milliseconds(initial = 500, step = 0) }
    }

    @Test
    fun `a negative step or one not below initial is rejected`() {
        assertFailsWith<IllegalArgumentException> { seconds(initial = 5, step = -1) }
        assertFailsWith<IllegalArgumentException> { seconds(initial = 5, step = 5) }
    }

    @Test
    fun `a step of one is the smallest accepted`() {
        assertEquals(StartCountdownTimerEventSchema.TimerData.Seconds(5, 1), seconds(initial = 5, step = 1))
        assertEquals(StartCountdownTimerEventSchema.TimerData.Milliseconds(500, 1), milliseconds(initial = 500, step = 1))
    }
}
