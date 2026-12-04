package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `RadioButtonColors`, passed to `RadioButtonDefaults.colors`.
 *
 * Each property is the parameter of the same name of those factories. A property left `null` keeps
 * the default Compose picks for that component and variant, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme
 * roles
 * with alpha.
 */
@Immutable
@Serializable
data class RadioButtonColorsSchema(
    @SerialName("selectedColor") val selectedColor: ColorSchema? = null,
    @SerialName("unselectedColor") val unselectedColor: ColorSchema? = null,
    @SerialName("disabledSelectedColor") val disabledSelectedColor: ColorSchema? = null,
    @SerialName("disabledUnselectedColor") val disabledUnselectedColor: ColorSchema? = null
)
