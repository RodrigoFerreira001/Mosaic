package dev.catbit.mosaic.server.test.internal

import dev.catbit.mosaic.client.ui.sdui.foundation.events.MosaicRuntimeObserver
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.server.test.Origin
import dev.catbit.mosaic.server.test.TimelineEntry
import dev.catbit.mosaic.server.test.VirtualClock
import dev.catbit.mosaic.server.test.typeName

internal class TimelineRecorder(
    private val clock: VirtualClock,
    private val activity: ActivityTracker
) : MosaicRuntimeObserver {

    private val entries = mutableListOf<TimelineEntry>()
    private val parentOf = mutableMapOf<String, String>()
    private val lastTileFor = mutableMapOf<Pair<String, EventTrigger>, String>()
    private val running = mutableMapOf<String, Int>()

    fun snapshot(): List<TimelineEntry> = synchronized(this) { entries.toList() }

    val runningEvents: List<String> get() = synchronized(this) { running.filterValues { it > 0 }.keys.toList() }

    private fun add(entry: TimelineEntry) {
        synchronized(this) { entries += entry }
        activity.changed()
    }

    override fun onTileTriggered(screenId: String, tileId: String, trigger: EventTrigger) {
        synchronized(this) { lastTileFor[screenId to trigger] = tileId }
        add(TimelineEntry.TileTriggered(screenId, clock.now, tileId, trigger))
    }

    override fun onEventStarted(screenId: String, event: EventSchema) {
        val origin = synchronized(this) {
            event.events?.forEach { child -> parentOf[child.id] = event.id }
            running[event.id] = (running[event.id] ?: 0) + 1
            parentOf[event.id]?.let { Origin.Event(it) }
                ?: lastTileFor[screenId to event.trigger]?.let { Origin.Tile(it) }
                ?: Origin.Screen
        }
        add(TimelineEntry.EventStarted(screenId, clock.now, event.id, event.typeName(), origin))
    }

    override fun onEventFinished(screenId: String, event: EventSchema) {
        synchronized(this) { running[event.id] = (running[event.id] ?: 1) - 1 }
        add(TimelineEntry.EventFinished(screenId, clock.now, event.id, event.typeName()))
    }

    override fun onTriggerFired(screenId: String, eventId: String, trigger: EventTrigger) {
        add(TimelineEntry.TriggerFired(screenId, clock.now, eventId, trigger))
    }
}
