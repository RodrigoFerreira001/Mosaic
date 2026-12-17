package dev.catbit.mosaic.server.builder.event.builders.animation

import dev.catbit.mosaic.core.data.schemas.event.events.animation.SeekAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilder
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope

internal class SeekAnimationEventBuilder(
    private val id: String,
    private val trigger: EventTrigger,
    private val events: EventSchemaBuilderScope.() -> Unit = {},
    private val tileId: String,
    private val fraction: Float
) : EventSchemaBuilder<SeekAnimationEventSchema>() {

    override fun build() = SeekAnimationEventSchema(
        id = id,
        trigger = trigger,
        events = EventSchemaBuilderScope().apply(events).build(),
        tileId = tileId,
        fraction = fraction
    )
}

/**
 * Sets the progress of the animation of the tile identified by [tileId] and leaves it paused there.
 * A running animation is paused by the seek; no animation trigger fires.
 * Does not consume `incomingData`. Dispatches `onSuccess` (no data) always, right after the command is
 * broadcast — the broadcast is fire-and-forget, so this fires even when no tile carries [tileId] or
 * the tile is not animated.
 *
 * @param id Unique identifier of this event. Defaults to a random id.
 * @param trigger Trigger that fires this event, built via `EventTriggers`.
 * @param events Child events chained after this one, wired to its trigger (`onSuccess`).
 * @param tileId Id of the animated tile to command.
 * @param fraction Progress of one iteration, clamped to 0 to 1; a value that is not a number counts as 0.
 */
fun EventSchemaBuilderScope.SeekAnimation(
    id: String = randomId(),
    trigger: EventTrigger,
    events: EventSchemaBuilderScope.() -> Unit = {},
    tileId: String,
    fraction: Float
) {
    addBuilder(
        SeekAnimationEventBuilder(
            id = id,
            trigger = trigger,
            events = events,
            tileId = tileId,
            fraction = fraction
        )
    )
}
