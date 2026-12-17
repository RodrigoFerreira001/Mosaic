package dev.catbit.mosaic.core.data.schemas.animation

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One set of values an `AnimatedTransform` interpolates between (its `from`, `to` and every
 * keyframe). Every property is optional; a property left `null` takes its neutral value for that
 * side of the animation (alpha 1, rotation 0, scale 1, translation 0), so a property absent from
 * every set is never touched.
 *
 * @property alpha opacity, 0 to 1.
 * @property rotationX rotation around the horizontal axis, in degrees.
 * @property rotationY rotation around the vertical axis, in degrees.
 * @property rotationZ rotation in the plane of the screen, in degrees.
 * @property scaleX horizontal scale factor.
 * @property scaleY vertical scale factor.
 * @property translationX horizontal shift, in dp.
 * @property translationY vertical shift, in dp.
 */
@Immutable
@Serializable
data class AnimatedValuesSchema(
    @SerialName("alpha") val alpha: Float? = null,
    @SerialName("rotationX") val rotationX: Float? = null,
    @SerialName("rotationY") val rotationY: Float? = null,
    @SerialName("rotationZ") val rotationZ: Float? = null,
    @SerialName("scaleX") val scaleX: Float? = null,
    @SerialName("scaleY") val scaleY: Float? = null,
    @SerialName("translationX") val translationX: Float? = null,
    @SerialName("translationY") val translationY: Float? = null
)
