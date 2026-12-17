package dev.catbit.mosaic.server.builder.event.builders.animation

import dev.catbit.mosaic.core.data.schemas.event.events.animation.PlayAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilder
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope

internal class PlayAnimationEventBuilder(
    private val id: String,
    private val trigger: EventTrigger,
    private val events: EventSchemaBuilderScope.() -> Unit = {},
    private val tileId: String,
    private val fromStart: Boolean,
    private val reverse: Boolean,
    private val speed: Float
) : EventSchemaBuilder<PlayAnimationEventSchema>() {

    override fun build() = PlayAnimationEventSchema(
        id = id,
        trigger = trigger,
        events = EventSchemaBuilderScope().apply(events).build(),
        tileId = tileId,
        fromStart = fromStart,
        reverse = reverse,
        speed = speed
    )
}

/**
 * Starts the animation of the tile identified by [tileId]: an `AnimatedTransform` runs, an
 * `AnimatedVisibility` shows its children (or hides them when [reverse] is true), an
 * `AnimatedContent` ignores it.
 * Does not consume `incomingData`. Dispatches `onSuccess` (no data) always, right after the command is
 * broadcast — the broadcast is fire-and-forget, so this fires even when no tile carries [tileId] or
 * the tile is not animated.
 *
 * @param id Unique identifier of this event. Defaults to a random id.
 * @param trigger Trigger that fires this event, built via `EventTriggers`.
 * @param events Child events chained after this one, wired to its trigger (`onSuccess`).
 * @param tileId Id of the animated tile to command.
 * @param fromStart Whether to restart from the beginning (fires `onAnimationStart`). When false a paused or stopped animation continues from its progress and a running one is left alone. Defaults to true.
 * @param reverse Whether to run from the `to` values toward the `from` values. Defaults to false.
 * @param speed Multiplier of the duration and delay of a tween; no effect on a spring; zero or less counts as 1. Defaults to 1.
 */
fun EventSchemaBuilderScope.PlayAnimation(
    id: String = randomId(),
    trigger: EventTrigger,
    events: EventSchemaBuilderScope.() -> Unit = {},
    tileId: String,
    fromStart: Boolean = true,
    reverse: Boolean = false,
    speed: Float = 1f
) {
    addBuilder(
        PlayAnimationEventBuilder(
            id = id,
            trigger = trigger,
            events = events,
            tileId = tileId,
            fromStart = fromStart,
            reverse = reverse,
            speed = speed
        )
    )
}
