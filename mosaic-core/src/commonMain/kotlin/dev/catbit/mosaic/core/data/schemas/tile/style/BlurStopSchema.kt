package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One stop of a progressive blur, like Compose's `BlurStop(fraction, radius)`: the blur radius at a position along
 * the gradient.
 *
 * - [fraction] is the position along the gradient, from `0f` to `1f`. Stops are sorted by it on the client.
 * - [radius] is the blur radius at that position, in dp; a negative value is read as `0`.
 *
 * **DSL helper (mosaic-server):**
 * ```kotlin
 * blurStop(fraction = 0.3f, radius = 0)
 * ```
 */
@Immutable
@Serializable
data class BlurStopSchema(
    @SerialName("fraction") val fraction: Float,
    @SerialName("radius") val radius: Int
)
