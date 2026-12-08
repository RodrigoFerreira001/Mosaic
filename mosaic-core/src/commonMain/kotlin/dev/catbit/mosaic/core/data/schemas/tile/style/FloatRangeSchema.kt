package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A closed interval of numbers, Compose's `ClosedFloatingPointRange<Float>`: [start] to [end], both included.
 *
 * It is the `valueRange` of `Slider` and `RangeSlider` and the `value` of `RangeSlider`. A range whose [start] is not
 * below its [end] is not a usable `valueRange`: the slider then falls back to `0` to `1`.
 */
@Immutable
@Serializable
data class FloatRangeSchema(
    @SerialName("start") val start: Float,
    @SerialName("end") val end: Float
)
