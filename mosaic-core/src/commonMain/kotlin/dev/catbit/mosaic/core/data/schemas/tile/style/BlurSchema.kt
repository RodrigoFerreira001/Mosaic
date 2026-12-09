package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A blur over the content of a tile, like `Modifier.blur`. It softens what the tile draws itself: its background,
 * border, text, images and children. It is a surface (layer) blur; it does not blur what is drawn behind the tile.
 *
 * - [radius] is how strong the blur is across the tile (see [BlurRadiusSchema]): uniform, directional or a gradient
 *   (progressive blur).
 * - [edgeTreatment] decides what happens at the edges (see [BlurEdgeTreatmentSchema]). `null` is the Compose default,
 *   the tile's rectangle.
 *
 * The blur is applied with the style's alpha, rotate, scale and translate, around the tile's box and after its margin
 * and size, so the shadow, clip, background, border and content that follow in the order are all blurred. Its opacity
 * is the style's `alpha`.
 *
 * **DSL helper (mosaic-server):**
 * ```kotlin
 * style = { blur(radius = uniformBlur(radius = 8), edgeTreatment = shapeBlurEdge(roundedCornerShape(all = 12))) }
 * style = { blur(radius = 8) }
 * ```
 */
@Immutable
@Serializable
data class BlurSchema(
    @SerialName("radius") val radius: BlurRadiusSchema,
    @SerialName("edgeTreatment") val edgeTreatment: BlurEdgeTreatmentSchema? = null
)
