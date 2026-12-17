package dev.catbit.mosaic.core.data.schemas.event.events.animation

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSuccessEventTrigger
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Starts the animation of the tile identified by [tileId], by broadcasting a play command on the
 * screen channel. On an `AnimatedTransform` it runs the animation; on an `AnimatedVisibility` it
 * shows the children, or hides them when [reverse] is `true`; an `AnimatedContent` ignores it.
 *
 * With [fromStart] `true` the animation restarts from its beginning, in every state (idle,
 * running, paused or finished), and fires `OnAnimationStart`. With [fromStart] `false` a paused
 * or stopped animation continues from its current progress, an idle one starts, and a running one is
 * left alone, with no new `OnAnimationStart`. [reverse] runs the animation from the `to` values
 * toward the `from` values. [speed] scales the duration and delay of a tween spec and has no
 * effect on a spring spec; a [speed] of zero or less counts as 1.
 *
 * **incomingData consumed:** not used.
 *
 * **Triggers fired:**
 * - `OnSuccessEventTrigger` — always, right after the command was broadcast. The broadcast is
 *   fire-and-forget, so this fires even when no tile carries [tileId] or the tile is not
 *   animated. No data is passed downstream.
 */
@Immutable
@Triggers([OnSuccessEventTrigger::class])
@Serializable
@SerialName("PlayAnimation")
data class PlayAnimationEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("tileId") val tileId: String,
    @SerialName("fromStart") val fromStart: Boolean = true,
    @SerialName("reverse") val reverse: Boolean = false,
    @SerialName("speed") val speed: Float = 1f
) : EventSchema
