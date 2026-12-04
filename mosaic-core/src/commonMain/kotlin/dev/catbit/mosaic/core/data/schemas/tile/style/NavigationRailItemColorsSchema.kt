package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `NavigationRailItemColors`, passed to
 * `NavigationRailItemDefaults.colors`.
 *
 * Each property is the parameter of the same name of those factories. A property left `null` keeps
 * the default Compose picks for that component and variant, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme
 * roles
 * with alpha.
 */
@Immutable
@Serializable
data class NavigationRailItemColorsSchema(
    @SerialName("selectedIconColor") val selectedIconColor: ColorSchema? = null,
    @SerialName("selectedTextColor") val selectedTextColor: ColorSchema? = null,
    @SerialName("indicatorColor") val indicatorColor: ColorSchema? = null,
    @SerialName("unselectedIconColor") val unselectedIconColor: ColorSchema? = null,
    @SerialName("unselectedTextColor") val unselectedTextColor: ColorSchema? = null,
    @SerialName("disabledIconColor") val disabledIconColor: ColorSchema? = null,
    @SerialName("disabledTextColor") val disabledTextColor: ColorSchema? = null
)
