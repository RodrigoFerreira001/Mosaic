package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `SwitchColors`, passed to `SwitchDefaults.colors`.
 *
 * Each property is the parameter of the same name of those factories. A property left `null` keeps
 * the default Compose picks for that component and variant, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme
 * roles
 * with alpha.
 */
@Immutable
@Serializable
data class SwitchColorsSchema(
    @SerialName("checkedThumbColor") val checkedThumbColor: ColorSchema? = null,
    @SerialName("checkedTrackColor") val checkedTrackColor: ColorSchema? = null,
    @SerialName("checkedBorderColor") val checkedBorderColor: ColorSchema? = null,
    @SerialName("checkedIconColor") val checkedIconColor: ColorSchema? = null,
    @SerialName("uncheckedThumbColor") val uncheckedThumbColor: ColorSchema? = null,
    @SerialName("uncheckedTrackColor") val uncheckedTrackColor: ColorSchema? = null,
    @SerialName("uncheckedBorderColor") val uncheckedBorderColor: ColorSchema? = null,
    @SerialName("uncheckedIconColor") val uncheckedIconColor: ColorSchema? = null,
    @SerialName("disabledCheckedThumbColor") val disabledCheckedThumbColor: ColorSchema? = null,
    @SerialName("disabledCheckedTrackColor") val disabledCheckedTrackColor: ColorSchema? = null,
    @SerialName("disabledCheckedBorderColor") val disabledCheckedBorderColor: ColorSchema? = null,
    @SerialName("disabledCheckedIconColor") val disabledCheckedIconColor: ColorSchema? = null,
    @SerialName("disabledUncheckedThumbColor") val disabledUncheckedThumbColor: ColorSchema? = null,
    @SerialName("disabledUncheckedTrackColor") val disabledUncheckedTrackColor: ColorSchema? = null,
    @SerialName("disabledUncheckedBorderColor") val disabledUncheckedBorderColor: ColorSchema? = null,
    @SerialName("disabledUncheckedIconColor") val disabledUncheckedIconColor: ColorSchema? = null
)
