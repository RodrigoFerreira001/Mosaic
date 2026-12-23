package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `CheckboxColors`, passed to `CheckboxDefaults.colors`.
 *
 * Each property is the parameter of the same name of those factories. A property left `null` keeps
 * the default Compose picks for that component and variant, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme
 * roles with alpha.
 *
 * Material draws the mark in [checkedCheckmarkColor] in every state that has one, disabled ones included, so
 * [uncheckedCheckmarkColor] and [disabledCheckmarkColor] paint nothing.
 */
@Immutable
@Serializable
data class CheckboxColorsSchema(
    @SerialName("checkedCheckmarkColor") val checkedCheckmarkColor: ColorSchema? = null,
    @SerialName("uncheckedCheckmarkColor") val uncheckedCheckmarkColor: ColorSchema? = null,
    @SerialName("disabledCheckmarkColor") val disabledCheckmarkColor: ColorSchema? = null,
    @SerialName("checkedBoxColor") val checkedBoxColor: ColorSchema? = null,
    @SerialName("uncheckedBoxColor") val uncheckedBoxColor: ColorSchema? = null,
    @SerialName("disabledCheckedBoxColor") val disabledCheckedBoxColor: ColorSchema? = null,
    @SerialName("disabledUncheckedBoxColor") val disabledUncheckedBoxColor: ColorSchema? = null,
    @SerialName("disabledIndeterminateBoxColor") val disabledIndeterminateBoxColor: ColorSchema? = null,
    @SerialName("checkedBorderColor") val checkedBorderColor: ColorSchema? = null,
    @SerialName("uncheckedBorderColor") val uncheckedBorderColor: ColorSchema? = null,
    @SerialName("disabledBorderColor") val disabledBorderColor: ColorSchema? = null,
    @SerialName("disabledUncheckedBorderColor") val disabledUncheckedBorderColor: ColorSchema? = null,
    @SerialName("disabledIndeterminateBorderColor") val disabledIndeterminateBorderColor: ColorSchema? = null
)
