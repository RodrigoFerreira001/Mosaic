package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A filter applied to the pixels an image draws, the Compose `ColorFilter`. An image tile with no filter
 * draws the image unchanged.
 *
 * **Variants:**
 * - [Tint] — `ColorFilter.tint(color, blendMode)`: composites [Tint.color] over the image with
 *   [Tint.blendMode]. `null` is [BlendModeSchema.SRC_IN], which paints the opaque pixels of the image in the
 *   color and leaves the transparent ones transparent.
 * - [ColorMatrix] — `ColorFilter.colorMatrix(ColorMatrix(values))`: a 4×5 matrix in row-major order, exactly
 *   twenty values, as Compose reads it (each row maps `[R, G, B, A, 1]` to one output channel; the offset
 *   column is in the 0–255 range). A different count is rejected when the schema is built or decoded.
 * - [Lighting] — `ColorFilter.lighting(multiply, add)`: every pixel color is multiplied by [Lighting.multiply]
 *   and then [Lighting.add] is added, per channel.
 *
 * **DSL helpers (mosaic-server):**
 * ```kotlin
 * tintColorFilter(color(themeColorPrimary()))
 * colorMatrixFilter(listOf(/* 20 values */))
 * lightingColorFilter(multiply = color(hex("#808080")), add = color(hex("#101010")))
 * ```
 */
@Immutable
@Serializable
sealed interface ColorFilterSchema {

    @Serializable
    @SerialName("tint")
    data class Tint(
        @SerialName("color") val color: ColorSchema,
        @SerialName("blendMode") val blendMode: BlendModeSchema? = null
    ) : ColorFilterSchema

    @Serializable
    @SerialName("colorMatrix")
    data class ColorMatrix(
        @SerialName("values") val values: List<Float>
    ) : ColorFilterSchema {
        init {
            require(values.size == VALUE_COUNT) {
                "A color matrix needs exactly $VALUE_COUNT values, got ${values.size}"
            }
        }

        companion object {
            const val VALUE_COUNT = 20
        }
    }

    @Serializable
    @SerialName("lighting")
    data class Lighting(
        @SerialName("multiply") val multiply: ColorSchema,
        @SerialName("add") val add: ColorSchema
    ) : ColorFilterSchema
}
