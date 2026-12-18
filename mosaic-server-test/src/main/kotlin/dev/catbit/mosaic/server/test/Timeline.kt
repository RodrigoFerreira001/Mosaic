package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlin.test.fail

/**
 * What originated something in the [Timeline]: a tile interaction, a running event, or the screen
 * itself (lifecycle triggers such as `OnDisplay`, and events started by the framework).
 */
sealed interface Origin {
    /**
     * The event matched the trigger that the tile [tileId] last fired on the same screen. The
     * attribution goes by screen and trigger: when two tiles fire the same trigger, the event is
     * credited to the one that fired it last.
     */
    data class Tile(val tileId: String) : Origin

    /** The event is a child of the event [eventId], started by one of its triggers. */
    data class Event(val eventId: String) : Origin

    /** Neither of the above: no parent event, and no tile on the screen fired the event's trigger. */
    data object Screen : Origin
}

/** One thing the client's event machinery did, at a virtual time, on a screen. */
sealed interface TimelineEntry {
    /** The screen whose event machinery reported the entry. */
    val screenId: String

    /** The session's virtual time, in milliseconds, when the entry was recorded. */
    val at: Long

    /** A tile's interaction fired [triggerName] and matched at least one of its events. */
    data class TileTriggered(override val screenId: String, override val at: Long, val tileId: String, val trigger: EventTrigger) : TimelineEntry {
        /** The trigger's class name without the `EventTrigger` suffix, as in the timeline steps (`OnClick`). */
        val triggerName: String get() = trigger.name()
        override fun toString() = "[$at ms] $screenId: tile '$tileId' fired $triggerName"
    }

    /** The event [eventId] of type [eventType] started, originated by [origin]. */
    data class EventStarted(override val screenId: String, override val at: Long, val eventId: String, val eventType: String, val origin: Origin) : TimelineEntry {
        override fun toString() = "[$at ms] $screenId: $eventType '$eventId' started (from ${origin.describe()})"
    }

    /** The event [eventId] finished. */
    data class EventFinished(override val screenId: String, override val at: Long, val eventId: String, val eventType: String) : TimelineEntry {
        override fun toString() = "[$at ms] $screenId: $eventType '$eventId' finished"
    }

    /** The running event [eventId] fired [triggerName], whether or not a child listens to it. */
    data class TriggerFired(override val screenId: String, override val at: Long, val eventId: String, val trigger: EventTrigger) : TimelineEntry {
        /** The trigger's class name without the `EventTrigger` suffix, as in the timeline steps (`OnClick`). */
        val triggerName: String get() = trigger.name()
        override fun toString() = "[$at ms] $screenId: event '$eventId' fired $triggerName"
    }
}

internal fun EventTrigger.name(): String = this::class.simpleName.orEmpty().removeSuffix("EventTrigger")

internal fun EventSchema.typeName(): String = this::class.simpleName.orEmpty().removeSuffix("EventSchema")

private fun Origin.describe() = when (this) {
    is Origin.Tile -> "tile '$tileId'"
    is Origin.Event -> "event '$eventId'"
    Origin.Screen -> "screen"
}

/**
 * Every tile trigger, event start and finish and event trigger of a session, in the order they
 * happened. Trigger names drop the `EventTrigger` suffix (`OnSuccess`, `OnClick`), event types the
 * `EventSchema` suffix (`SendNetworkRequest`).
 */
class Timeline internal constructor(private val source: () -> List<TimelineEntry>) {

    /** Every entry so far, oldest first. */
    val entries: List<TimelineEntry> get() = source()

    /** Ids of the events that started, in order. */
    val startedEventIds: List<String> get() = entries.filterIsInstance<TimelineEntry.EventStarted>().map { it.eventId }

    /**
     * A compact form of the timeline for assertions: `"tile:<id>:<Trigger>"`,
     * `"start:<eventId>"`, `"trigger:<eventId>:<Trigger>"` and, with [includeFinished],
     * `"end:<eventId>"`.
     */
    fun steps(includeFinished: Boolean = false): List<String> = entries.mapNotNull {
        when (it) {
            is TimelineEntry.TileTriggered -> "tile:${it.tileId}:${it.triggerName}"
            is TimelineEntry.EventStarted -> "start:${it.eventId}"
            is TimelineEntry.TriggerFired -> "trigger:${it.eventId}:${it.triggerName}"
            is TimelineEntry.EventFinished -> if (includeFinished) "end:${it.eventId}" else null
        }
    }

    /** Fails unless [expected] appear in [steps] in this order (other steps may come between them). */
    fun assertInOrder(vararg expected: String) {
        val actual = steps()
        var position = 0
        expected.forEach { step ->
            val found = actual.subList(position, actual.size).indexOf(step)
            if (found < 0) fail("Timeline step '$step' not found in order after position $position.\nTimeline:\n${describe()}")
            position += found + 1
        }
    }

    /** One line per entry, for failure messages. */
    fun describe(): String = entries.joinToString("\n") { "  $it" }.ifEmpty { "  (empty)" }
}
