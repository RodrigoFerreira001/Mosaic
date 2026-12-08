package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `NavigationItemColors`, used by the items of `ShortNavigationBar` and
 * `WideNavigationRail`.
 *
 * Each property is the parameter of the same name of `ShortNavigationBarItemDefaults.colors`; one left `null` keeps
 * the Compose default, so setting one color changes only that color. Every color is a [ColorSchema], which accepts
 * hex, RGBA, Material 3 theme roles and theme roles with alpha.
 */
@Immutable
@Serializable
data class NavigationItemColorsSchema(
    @SerialName("selectedIconColor") val selectedIconColor: ColorSchema? = null,
    @SerialName("selectedTextColor") val selectedTextColor: ColorSchema? = null,
    @SerialName("selectedIndicatorColor") val selectedIndicatorColor: ColorSchema? = null,
    @SerialName("unselectedIconColor") val unselectedIconColor: ColorSchema? = null,
    @SerialName("unselectedTextColor") val unselectedTextColor: ColorSchema? = null,
    @SerialName("disabledIconColor") val disabledIconColor: ColorSchema? = null,
    @SerialName("disabledTextColor") val disabledTextColor: ColorSchema? = null
)
