package dev.catbit.mosaic.server.builder.event.builders.animation

import dev.catbit.mosaic.core.data.schemas.event.events.animation.StopAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilder
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope

internal class StopAnimationEventBuilder(
    private val id: String,
    private val trigger: EventTrigger,
    private val events: EventSchemaBuilderScope.() -> Unit = {},
    private val tileId: String,
    private val reset: Boolean
) : EventSchemaBuilder<StopAnimationEventSchema>() {

    override fun build() = StopAnimationEventSchema(
        id = id,
        trigger = trigger,
        events = EventSchemaBuilderScope().apply(events).build(),
        tileId = tileId,
        reset = reset
    )
}

/**
 * Ends the running or paused animation of the tile identified by [tileId] and fires
 * `onAnimationCancel` on it. Stopping an idle or finished animation has no effect and fires no trigger.
 * Does not consume `incomingData`. Dispatches `onSuccess` (no data) always, right after the command is
 * broadcast — the broadcast is fire-and-forget, so this fires even when no tile carries [tileId] or
 * the tile is not animated.
 *
 * @param id Unique identifier of this event. Defaults to a random id.
 * @param trigger Trigger that fires this event, built via `EventTriggers`.
 * @param events Child events chained after this one, wired to its trigger (`onSuccess`).
 * @param tileId Id of the animated tile to command.
 * @param reset Whether the tile returns to its `from` values (true) or stays at the progress reached (false). Defaults to true.
 */
fun EventSchemaBuilderScope.StopAnimation(
    id: String = randomId(),
    trigger: EventTrigger,
    events: EventSchemaBuilderScope.() -> Unit = {},
    tileId: String,
    reset: Boolean = true
) {
    addBuilder(
        StopAnimationEventBuilder(
            id = id,
            trigger = trigger,
            events = events,
            tileId = tileId,
            reset = reset
        )
    )
}
