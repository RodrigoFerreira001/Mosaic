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
 * Sets the progress of the animation of the tile identified by [tileId] to [fraction], by
 * broadcasting a seek command on the screen channel, and leaves it paused there. [fraction] is
 * clamped to 0 to 1 and a value that is not a number counts as 0. A running animation is paused by
 * the seek, and no animation trigger fires.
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
@SerialName("SeekAnimation")
data class SeekAnimationEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("tileId") val tileId: String,
    @SerialName("fraction") val fraction: Float
) : EventSchema
