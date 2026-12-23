package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `WideNavigationRailColors`, passed to
 * `WideNavigationRailDefaults.colors`.
 *
 * Each property is the parameter of the same name of those factories. A property left `null` keeps
 * the default Compose picks for that component and variant, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme
 * roles
 * with alpha.
 *
 * The three `modal` colors are for a modal rail, so the `WideNavigationRail` tile, which is not one, does not use them.
 */
@Immutable
@Serializable
data class WideNavigationRailColorsSchema(
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("modalContainerColor") val modalContainerColor: ColorSchema? = null,
    @SerialName("modalScrimColor") val modalScrimColor: ColorSchema? = null,
    @SerialName("modalContentColor") val modalContentColor: ColorSchema? = null
)
