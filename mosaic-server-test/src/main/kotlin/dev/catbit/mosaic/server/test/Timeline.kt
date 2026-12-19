package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlin.test.fail

/**
 * What started an event in the [Timeline]: a tile's trigger (the screen's lifecycle triggers, such
 * as `OnDisplay`, are fired by its root tile, `mosaic::root`), a running event, or neither.
 */
sealed interface Origin {
    /**
     * The tile [tileId] started the event: it is one of the tile's own events, matched by the
     * trigger the tile fired. The client reports the tile itself, so two tiles firing the same
     * trigger are told apart.
     */
    data class Tile(val tileId: String) : Origin

    /** The event is a child of the event [eventId], started by one of its triggers. */
    data class Event(val eventId: String) : Origin

    /**
     * Neither of the above: an event run inline that is not a child of the event running it, such
     * as the target a `TriggerEvent` looks up by id.
     */
    data object Screen : Origin
}

/** One thing the client's event machinery did, at a virtual time, on a screen. */
sealed interface TimelineEntry {
    /** The screen whose event machinery reported the entry. */
    val screenId: String

    /** The session's virtual time, in milliseconds, when the entry was recorded. */
    val at: Long

    /**
     * The tile [tileId] fired [triggerName], whether or not one of its events listens to it. Every
     * screen's root tile, `mosaic::root`, fires the screen's lifecycle triggers.
     */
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
