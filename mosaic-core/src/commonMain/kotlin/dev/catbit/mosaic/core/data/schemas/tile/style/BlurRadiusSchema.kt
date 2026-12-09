package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * How strong a blur is across the tile, like Compose's `BlurRadiusSpec`. All lengths are `Int` in **dp**, like every
 * other dimension in Mosaic, and resolve against the tile's size and density when it is drawn.
 *
 * **Variants:**
 * - [Uniform] → `BlurRadiusSpec.uniform`, or `Modifier.blur(radiusX, radiusY)` when [Uniform.radiusY] is set: the same
 *   radius everywhere.
 * - [VerticalGradient] → `BlurRadiusSpec.verticalGradient`: radius varies from the top (`0f`) to the bottom (`1f`).
 * - [HorizontalGradient] → `BlurRadiusSpec.horizontalGradient`: radius varies from the start (`0f`) to the end (`1f`).
 * - [LinearGradient] → `BlurRadiusSpec.linearGradient`: radius varies along the line from [LinearGradient.start] to
 *   [LinearGradient.end].
 * - [RadialGradient] → `BlurRadiusSpec.radialGradient`: radius varies outward from [RadialGradient.center] to
 *   [RadialGradient.fallOffRadius].
 *
 * **Stops:** every gradient takes 2 to 16 [BlurStopSchema]. With a count outside that range, or a [Uniform] radius of
 * `0` or less, the client draws the tile without blur instead of failing. A negative stop radius is read as `0`.
 *
 * **`null` means "from the tile's size":** the server does not know the size, so unset geometry is resolved when the
 * tile is drawn: [LinearGradient.end] is the bottom-end corner, [RadialGradient.center] is the center of the tile and
 * [RadialGradient.fallOffRadius] is half of the larger side.
 *
 * **Platform support:** a [Uniform] blur needs Android 12 (API 31) and the gradients need Android 13 (API 33); below
 * that the content is drawn without blur. Other targets are not limited by the Android version. A gradient radius is
 * capped at 150px once resolved; a uniform radius is not capped. A custom shader mask (`BlurRadiusSpec.shader`) is not
 * serializable and has no schema.
 *
 * **DSL helpers (mosaic-server):**
 * ```kotlin
 * uniformBlur(radius = 8)
 * uniformBlur(radius = 12, radiusY = 2)
 * verticalBlurGradient(startRadius = 0, endRadius = 16)
 * verticalBlurGradient(listOf(blurStop(0f, 20), blurStop(0.3f, 0), blurStop(0.7f, 0), blurStop(1f, 20)))
 * horizontalBlurGradient(startRadius = 16, endRadius = 0)
 * linearBlurGradient(startRadius = 0, endRadius = 16, start = offset(0, 0), end = offset(120, 120))
 * radialBlurGradient(startRadius = 0, endRadius = 16, center = offset(60, 60), fallOffRadius = 80)
 * ```
 */
@Immutable
@Serializable
sealed interface BlurRadiusSchema {

    @Immutable
    @Serializable
    @SerialName("uniform")
    data class Uniform(
        @SerialName("radius") val radius: Int,
        @SerialName("radiusY") val radiusY: Int? = null
    ) : BlurRadiusSchema

    @Immutable
    @Serializable
    @SerialName("vertical_gradient")
    data class VerticalGradient(
        @SerialName("stops") val stops: List<BlurStopSchema>
    ) : BlurRadiusSchema

    @Immutable
    @Serializable
    @SerialName("horizontal_gradient")
    data class HorizontalGradient(
        @SerialName("stops") val stops: List<BlurStopSchema>
    ) : BlurRadiusSchema

    @Immutable
    @Serializable
    @SerialName("linear_gradient")
    data class LinearGradient(
        @SerialName("stops") val stops: List<BlurStopSchema>,
        @SerialName("start") val start: OffsetSchema = OffsetSchema.Zero,
        @SerialName("end") val end: OffsetSchema? = null
    ) : BlurRadiusSchema

    @Immutable
    @Serializable
    @SerialName("radial_gradient")
    data class RadialGradient(
        @SerialName("stops") val stops: List<BlurStopSchema>,
        @SerialName("center") val center: OffsetSchema? = null,
        @SerialName("fallOffRadius") val fallOffRadius: Int? = null
    ) : BlurRadiusSchema
}
