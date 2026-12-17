package dev.catbit.mosaic.core.data.schemas.animation

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * An intermediate point of an `AnimatedTransform`: when the animation progress reaches
 * [fraction], the animated properties equal [values]. Keyframes are applied in ascending
 * [fraction] order whatever order they were declared in, and a [fraction] outside the open range
 * 0 to 1 is ignored (0 and 1 are the `from` and `to` sets).
 *
 * @property fraction progress of one iteration, strictly between 0 and 1.
 * @property values the values reached at [fraction]; a property left `null` there is not
 * constrained by this keyframe and is interpolated between its neighbours.
 */
@Immutable
@Serializable
data class AnimationKeyframeSchema(
    @SerialName("fraction") val fraction: Float,
    @SerialName("values") val values: AnimatedValuesSchema
)
