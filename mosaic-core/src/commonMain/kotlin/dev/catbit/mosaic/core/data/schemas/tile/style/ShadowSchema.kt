package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A shadow under a tile, like `Modifier.shadow(elevation, shape, clip, ambientColor, spotColor)`.
 *
 * - [elevation] is the height of the shadow, in dp or as a Material 3 level, built with `elevation(...)`. It is
 *   applied before the style's clip and background, so those stay inside the shadow's shape.
 * - [shape] is the outline of the shadow, any shape schema. `null` follows the style's `clip` shape when it has one
 *   and is a rectangle otherwise.
 * - [clip] decides whether the content is cut to the shadow's shape. `null` follows `Modifier.shadow`, which cuts
 *   when [elevation] is above zero; `false` draws the shadow without cutting the content.
 * - [ambientColor] and [spotColor] color the two light sources of the shadow; `null` keeps the platform default.
 *
 * **DSL helper (mosaic-server):**
 * ```kotlin
 * style = { shadow(elevation = elevation(8), shape = roundedCornerShape(all = 12), clip = false) }
 * ```
 */
@Immutable
@Serializable
data class ShadowSchema(
    @SerialName("elevation") val elevation: ElevationSchema,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("clip") val clip: Boolean? = null,
    @SerialName("ambientColor") val ambientColor: ColorSchema? = null,
    @SerialName("spotColor") val spotColor: ColorSchema? = null
)
