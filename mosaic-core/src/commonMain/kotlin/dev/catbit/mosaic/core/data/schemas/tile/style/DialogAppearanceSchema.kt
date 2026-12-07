package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Appearance of the dialog a `DisplayDialog` event shows. A property left `null` keeps the current look of the dialog:
 * [shape] the large theme shape, [containerColor] the theme's `surface` color, [contentColor] the color that follows
 * the container color and [tonalElevation] none. The values apply to the dialog's surface.
 */
@Immutable
@Serializable
data class DialogAppearanceSchema(
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("tonalElevation") val tonalElevation: ElevationSchema? = null
)
