package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `MenuItemColors`, passed to `MenuDefaults.itemColors`.
 *
 * Each property is the parameter of the same name of those factories. A property left `null` keeps
 * the default Compose picks for that component and variant, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme
 * roles
 * with alpha.
 */
@Immutable
@Serializable
data class MenuItemColorsSchema(
    @SerialName("textColor") val textColor: ColorSchema? = null,
    @SerialName("leadingIconColor") val leadingIconColor: ColorSchema? = null,
    @SerialName("trailingIconColor") val trailingIconColor: ColorSchema? = null,
    @SerialName("disabledTextColor") val disabledTextColor: ColorSchema? = null,
    @SerialName("disabledLeadingIconColor") val disabledLeadingIconColor: ColorSchema? = null,
    @SerialName("disabledTrailingIconColor") val disabledTrailingIconColor: ColorSchema? = null
)
