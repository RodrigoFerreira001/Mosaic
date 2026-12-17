package dev.catbit.mosaic.server.builder.event.builders.animation

import dev.catbit.mosaic.core.data.schemas.event.events.animation.ResumeAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilder
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope

internal class ResumeAnimationEventBuilder(
    private val id: String,
    private val trigger: EventTrigger,
    private val events: EventSchemaBuilderScope.() -> Unit = {},
    private val tileId: String,
) : EventSchemaBuilder<ResumeAnimationEventSchema>() {

    override fun build() = ResumeAnimationEventSchema(
        id = id,
        trigger = trigger,
        events = EventSchemaBuilderScope().apply(events).build(),
        tileId = tileId,
    )
}

/**
 * Continues the paused animation of the tile identified by [tileId] from its current progress,
 * without firing `onAnimationStart`. Resuming an animation that is not paused has no effect.
 * Does not consume `incomingData`. Dispatches `onSuccess` (no data) always, right after the command is
 * broadcast — the broadcast is fire-and-forget, so this fires even when no tile carries [tileId] or
 * the tile is not animated.
 *
 * @param id Unique identifier of this event. Defaults to a random id.
 * @param trigger Trigger that fires this event, built via `EventTriggers`.
 * @param events Child events chained after this one, wired to its trigger (`onSuccess`).
 * @param tileId Id of the animated tile to command.
 */
fun EventSchemaBuilderScope.ResumeAnimation(
    id: String = randomId(),
    trigger: EventTrigger,
    events: EventSchemaBuilderScope.() -> Unit = {},
    tileId: String,
) {
    addBuilder(
        ResumeAnimationEventBuilder(
            id = id,
            trigger = trigger,
            events = events,
            tileId = tileId,
        )
    )
}
