package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `SliderColors`, passed to `SliderDefaults.colors`, used by `Slider` and `RangeSlider`.
 *
 * Each property is the parameter of the same name of that factory. A property left `null` keeps the default Compose
 * picks, so setting one color changes only that color. Every color is a [ColorSchema], which accepts hex, RGBA,
 * Material 3 theme roles and theme roles with alpha.
 */
@Immutable
@Serializable
data class SliderColorsSchema(
    @SerialName("thumbColor") val thumbColor: ColorSchema? = null,
    @SerialName("activeTrackColor") val activeTrackColor: ColorSchema? = null,
    @SerialName("activeTickColor") val activeTickColor: ColorSchema? = null,
    @SerialName("inactiveTrackColor") val inactiveTrackColor: ColorSchema? = null,
    @SerialName("inactiveTickColor") val inactiveTickColor: ColorSchema? = null,
    @SerialName("disabledThumbColor") val disabledThumbColor: ColorSchema? = null,
    @SerialName("disabledActiveTrackColor") val disabledActiveTrackColor: ColorSchema? = null,
    @SerialName("disabledActiveTickColor") val disabledActiveTickColor: ColorSchema? = null,
    @SerialName("disabledInactiveTrackColor") val disabledInactiveTrackColor: ColorSchema? = null,
    @SerialName("disabledInactiveTickColor") val disabledInactiveTickColor: ColorSchema? = null
)
