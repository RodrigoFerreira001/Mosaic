package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `NavigationDrawerItemColors`, used by `NavigationDrawerItem`.
 *
 * Each property is the parameter of the same name of `NavigationDrawerItemDefaults.colors`; one left `null` keeps the
 * Compose default, so setting one color changes only that color. Every color is a [ColorSchema], which accepts hex,
 * RGBA, Material 3 theme roles and theme roles with alpha.
 */
@Immutable
@Serializable
data class NavigationDrawerItemColorsSchema(
    @SerialName("selectedContainerColor") val selectedContainerColor: ColorSchema? = null,
    @SerialName("unselectedContainerColor") val unselectedContainerColor: ColorSchema? = null,
    @SerialName("selectedIconColor") val selectedIconColor: ColorSchema? = null,
    @SerialName("unselectedIconColor") val unselectedIconColor: ColorSchema? = null,
    @SerialName("selectedTextColor") val selectedTextColor: ColorSchema? = null,
    @SerialName("unselectedTextColor") val unselectedTextColor: ColorSchema? = null,
    @SerialName("selectedBadgeColor") val selectedBadgeColor: ColorSchema? = null,
    @SerialName("unselectedBadgeColor") val unselectedBadgeColor: ColorSchema? = null
)
