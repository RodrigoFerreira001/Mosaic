package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `TopAppBarColors`, passed to `TopAppBarDefaults.topAppBarColors`,
 * `centerAlignedTopAppBarColors`, `mediumTopAppBarColors` and `largeTopAppBarColors`, chosen by the
 * bar style.
 *
 * Each property is the parameter of the same name of those factories. A property left `null` keeps
 * the default Compose picks for that component and variant, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme
 * roles
 * with alpha.
 */
@Immutable
@Serializable
data class TopAppBarColorsSchema(
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("scrolledContainerColor") val scrolledContainerColor: ColorSchema? = null,
    @SerialName("navigationIconContentColor") val navigationIconContentColor: ColorSchema? = null,
    @SerialName("titleContentColor") val titleContentColor: ColorSchema? = null,
    @SerialName("actionIconContentColor") val actionIconContentColor: ColorSchema? = null,
    @SerialName("subtitleContentColor") val subtitleContentColor: ColorSchema? = null
)
