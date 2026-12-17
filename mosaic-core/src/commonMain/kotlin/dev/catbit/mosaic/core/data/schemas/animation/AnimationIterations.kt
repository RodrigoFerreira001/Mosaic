package dev.catbit.mosaic.core.data.schemas.animation

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * How many times an `AnimatedTransform` runs one iteration of its animation.
 *
 * - [Finite] — a fixed [Finite.count]. A count of zero or less is treated as one iteration.
 * - [Infinite] — runs until a stop event, a pause event or until the tile leaves the screen; it
 *   never fires `OnAnimationEnd`.
 */
@Immutable
@Serializable
sealed interface AnimationIterations {

    /** Runs [count] iterations (at least one). */
    @Serializable
    @SerialName("finite")
    data class Finite(
        @SerialName("count") val count: Int = 1
    ) : AnimationIterations

    /** Runs without end. */
    @Serializable
    @SerialName("infinite")
    data object Infinite : AnimationIterations
}
