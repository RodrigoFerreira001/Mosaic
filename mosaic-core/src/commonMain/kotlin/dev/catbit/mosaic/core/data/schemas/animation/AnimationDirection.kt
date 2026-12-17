package dev.catbit.mosaic.core.data.schemas.animation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Which way each iteration of an `AnimatedTransform` runs.
 *
 * - [Normal] — every iteration goes from the `from` values to the `to` values.
 * - [Reverse] — every iteration goes from the `to` values to the `from` values.
 * - [Alternate] — the first iteration is [Normal] and every second one runs backwards, so a pulse
 *   grows and shrinks without a jump back to the start.
 */
@Serializable
enum class AnimationDirection {
    @SerialName("Normal") Normal,
    @SerialName("Reverse") Reverse,
    @SerialName("Alternate") Alternate
}
