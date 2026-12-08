package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `ToggleButtonColors`, used by `ToggleButton`, `ElevatedToggleButton`, `TonalToggleButton` and `OutlinedToggleButton`.
 *
 * Each property is the parameter of the same name of that class. A property left `null` keeps the default of the
 * chosen button variant, so setting one color changes only that color. Every color is a [ColorSchema], which accepts
 * hex, RGBA, Material 3 theme roles and theme roles with alpha.
 */
@Immutable
@Serializable
data class ToggleButtonColorsSchema(
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("disabledContainerColor") val disabledContainerColor: ColorSchema? = null,
    @SerialName("disabledContentColor") val disabledContentColor: ColorSchema? = null,
    @SerialName("checkedContainerColor") val checkedContainerColor: ColorSchema? = null,
    @SerialName("checkedContentColor") val checkedContentColor: ColorSchema? = null
)
