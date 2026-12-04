package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Discriminated union of Compose shapes used for [ClipSchema] and [BorderSchema.radius].
 *
 * **Variants:**
 * - [Circle] → `CircleShape` (fully circular, useful for avatar tiles or FABs).
 * - [Rectangle] → `RectangleShape` (sharp corners, default when no clip is set).
 * - [RoundedCornerRectangle] → `RoundedCornerShape` with per-corner dp radii via [RadiusSchema].
 * - [CutCornerRectangle] → `CutCornerShape` with per-corner dp sizes via [RadiusSchema].
 * - [RoundedCornerPercentRectangle] → `RoundedCornerShape` with per-corner sizes as a percent of the
 *   shorter side via [CornerPercentSchema].
 * - [CutCornerPercentRectangle] → `CutCornerShape` with per-corner percent sizes via [CornerPercentSchema].
 * - [Theme] → a shape token read from `MaterialTheme.shapes` when rendered, so a host that customizes
 *   its theme shapes changes every tile that references the token. The tokens `LARGE_INCREASED`,
 *   `EXTRA_LARGE_INCREASED` and `EXTRA_EXTRA_LARGE` belong to Material 3 Expressive and are experimental.
 *
 * Out-of-range values never fail rendering: a negative dp size resolves as `0` and a percent outside
 * `0..100` is clamped. A client older than the version that introduced a variant fails to decode a
 * screen that uses it.
 *
 * **DSL helpers (mosaic-server):**
 * ```kotlin
 * circleShape()
 * rectangleShape()
 * roundedCornerShape(8)                                                  // uniform Int shorthand
 * roundedCornerShape(topStart = 8, topEnd = 8, bottomStart = 0, bottomEnd = 0)
 * roundedCornerShape(radius = radius(topStart = 8, topEnd = 8, bottomStart = 0, bottomEnd = 0))
 * cutCornerShape(8)
 * cutCornerShape(topStart = 8, topEnd = 8, bottomStart = 0, bottomEnd = 0)
 * roundedCornerPercentShape(50)                                          // pill
 * cutCornerPercentShape(topStart = 25, topEnd = 25, bottomStart = 0, bottomEnd = 0)
 * themeShape(themeShapeMedium())
 * ```
 */
@Serializable
@Immutable
sealed interface ShapeSchema {

    @Serializable
    @SerialName("circle")
    data object Circle : ShapeSchema

    @Serializable
    @SerialName("rectangle")
    data object Rectangle : ShapeSchema

    @Serializable
    @SerialName("rounded_corner_rectangle")
    data class RoundedCornerRectangle(
        @SerialName("radius") val radius: RadiusSchema
    ) : ShapeSchema

    @Serializable
    @SerialName("cut_corner_rectangle")
    data class CutCornerRectangle(
        @SerialName("radius") val radius: RadiusSchema
    ) : ShapeSchema

    @Serializable
    @SerialName("rounded_corner_percent_rectangle")
    data class RoundedCornerPercentRectangle(
        @SerialName("percent") val percent: CornerPercentSchema
    ) : ShapeSchema

    @Serializable
    @SerialName("cut_corner_percent_rectangle")
    data class CutCornerPercentRectangle(
        @SerialName("percent") val percent: CornerPercentSchema
    ) : ShapeSchema

    @Serializable
    @SerialName("theme")
    data class Theme(
        @SerialName("value") val value: Shape
    ) : ShapeSchema {

        enum class Shape {
            EXTRA_SMALL,
            SMALL,
            MEDIUM,
            LARGE,
            LARGE_INCREASED,
            EXTRA_LARGE,
            EXTRA_LARGE_INCREASED,
            EXTRA_EXTRA_LARGE
        }
    }
}