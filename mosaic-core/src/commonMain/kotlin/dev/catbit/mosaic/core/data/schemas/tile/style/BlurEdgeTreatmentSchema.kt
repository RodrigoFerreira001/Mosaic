package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * What a blur does at the edges of the tile, like Compose's `BlurredEdgeTreatment`. A blurred result extends past the
 * original bounds by the blur radius, and this decides how the pixels outside are sampled and whether the result is
 * cut.
 *
 * **Variants:**
 * - [Rectangle] → `BlurredEdgeTreatment.Rectangle`, the default: cuts the result to the tile's rectangle and repeats
 *   the closest edge pixels.
 * - [Unbounded] → `BlurredEdgeTreatment.Unbounded`: does not cut; the outside reads as transparent, so the edges look
 *   fuzzy and bleed past the bounds.
 * - [Shape] → `BlurredEdgeTreatment(shape)`: cuts the result to [Shape.shape], any shape schema, and repeats the
 *   closest edge pixels.
 *
 * **DSL helpers (mosaic-server):**
 * ```kotlin
 * rectangleBlurEdge()
 * unboundedBlurEdge()
 * shapeBlurEdge(roundedCornerShape(all = 12))
 * ```
 */
@Immutable
@Serializable
sealed interface BlurEdgeTreatmentSchema {

    @Immutable
    @Serializable
    @SerialName("rectangle")
    data object Rectangle : BlurEdgeTreatmentSchema

    @Immutable
    @Serializable
    @SerialName("unbounded")
    data object Unbounded : BlurEdgeTreatmentSchema

    @Immutable
    @Serializable
    @SerialName("shape")
    data class Shape(
        @SerialName("shape") val shape: ShapeSchema
    ) : BlurEdgeTreatmentSchema
}
