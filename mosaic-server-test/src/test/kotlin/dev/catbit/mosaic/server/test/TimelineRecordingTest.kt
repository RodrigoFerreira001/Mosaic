package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSuccessEventTrigger
import dev.catbit.mosaic.server.test.internal.ActivityTracker
import dev.catbit.mosaic.server.test.internal.TimelineRecorder
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class TimelineRecordingTest {

    private val clock = VirtualClock()
    private val activity = ActivityTracker()
    private val recorder = TimelineRecorder(clock, activity)
    private val timeline = Timeline(recorder::snapshot)

    private fun event(id: String, vararg children: EventSchema) = TriggerEventEventSchema(
        id = id,
        trigger = OnClickEventTrigger,
        events = if (children.isEmpty()) null else persistentListOf(*children),
        eventId = "target"
    )

    @Test
    fun `an event started by a parent, by a tile or by neither records that origin`() {
        val child = event("child")
        val parent = event("parent", child)

        recorder.onEventStarted("home", parent, originTileId = "button")
        recorder.onEventStarted("home", child, originTileId = "button")
        recorder.onEventStarted("home", event("lookup"), originTileId = null)

        assertEquals(
            listOf(Origin.Tile("button"), Origin.Event("parent"), Origin.Screen),
            timeline.entries.filterIsInstance<TimelineEntry.EventStarted>().map { it.origin }
        )
        assertEquals(listOf("parent", "child", "lookup"), timeline.startedEventIds)
    }

    @Test
    fun `an event is running from its start until as many finishes, and a finish without a start leaves nothing running`() {
        val event = event("save")

        recorder.onEventStarted("home", event, null)
        recorder.onEventStarted("home", event, null)
        recorder.onEventFinished("home", event)
        val afterOneFinish = recorder.runningEvents
        recorder.onEventFinished("home", event)
        recorder.onEventFinished("home", event("never_started"))

        assertEquals(listOf("save"), afterOneFinish)
        assertEquals(emptyList(), recorder.runningEvents)
    }

    @Test
    fun `every entry is stamped with the virtual time and marks the session as changed`() {
        val before = activity.current

        recorder.onTileTriggered("home", "button", OnClickEventTrigger)
        clock.advanceBy(250)
        recorder.onTriggerFired("home", "save", OnSuccessEventTrigger)

        assertEquals(listOf(0L, 250L), timeline.entries.map { it.at })
        assertEquals(before + 2, activity.current)
    }

    @Test
    fun `steps leave the finishes out unless asked and describe writes one line per entry`() {
        val child = event("child")
        val parent = event("parent", child)
        recorder.onTileTriggered("home", "button", OnClickEventTrigger)
        recorder.onEventStarted("home", parent, "button")
        recorder.onEventStarted("home", child, null)
        recorder.onEventStarted("home", event("lookup"), null)
        recorder.onTriggerFired("home", "parent", OnSuccessEventTrigger)
        recorder.onEventFinished("home", parent)

        assertEquals(
            listOf("tile:button:OnClick", "start:parent", "start:child", "start:lookup", "trigger:parent:OnSuccess"),
            timeline.steps()
        )
        assertEquals("end:parent", timeline.steps(includeFinished = true).last())
        assertEquals(
            """
              [0 ms] home: tile 'button' fired OnClick
              [0 ms] home: TriggerEvent 'parent' started (from tile 'button')
              [0 ms] home: TriggerEvent 'child' started (from event 'parent')
              [0 ms] home: TriggerEvent 'lookup' started (from screen)
              [0 ms] home: event 'parent' fired OnSuccess
              [0 ms] home: TriggerEvent 'parent' finished
            """.trimIndent().prependIndent("  "),
            timeline.describe()
        )
    }

    @Test
    fun `an empty timeline describes itself as empty and fails any expected step`() {
        assertEquals("  (empty)", timeline.describe())

        val error = assertFailsWith<AssertionError> { timeline.assertInOrder("start:save") }

        assertEquals("Timeline step 'start:save' not found in order after position 0.\nTimeline:\n  (empty)", error.message)
    }

    @Test
    fun `steps must appear in the given order with others allowed between them`() {
        recorder.onTileTriggered("home", "a", OnClickEventTrigger)
        recorder.onTileTriggered("home", "b", OnClickEventTrigger)
        recorder.onTileTriggered("home", "c", OnClickEventTrigger)

        timeline.assertInOrder("tile:a:OnClick", "tile:c:OnClick")
        val error = assertFailsWith<AssertionError> { timeline.assertInOrder("tile:c:OnClick", "tile:a:OnClick") }
        assertTrue(error.message!!.startsWith("Timeline step 'tile:a:OnClick' not found in order after position 3."), error.message)
    }

    @Test
    fun `a trigger or an event of a class without a name is written with an empty name`() {
        val anonymousTrigger = object : EventTrigger {}
        val anonymousEvent = object : EventSchema {
            override val id = "anonymous"
            override val trigger: EventTrigger = OnClickEventTrigger
            override val events: ImmutableList<EventSchema>? = null
        }

        recorder.onTileTriggered("home", "button", anonymousTrigger)
        recorder.onEventStarted("home", anonymousEvent, null)

        assertEquals(listOf("tile:button:", "start:anonymous"), timeline.steps())
        assertEquals("", (timeline.entries.last() as TimelineEntry.EventStarted).eventType)
    }
}
