package dev.catbit.mosaic.core.data.schemas.color

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Polymorphic color value used throughout Mosaic schemas (backgrounds, borders, icon tint, text color, etc.).
 *
 * **Variants:**
 * - [Hex] — CSS-style hex string. Supports 6-character `#RRGGBB` and 8-character `#AARRGGBB`
 *   formats. The `#` prefix is stripped before parsing; invalid strings, including hex of any other
 *   length such as the CSS short form `#FFF`, resolve silently to `Color.Unspecified` without
 *   throwing.
 * - [Rgba] — Float components each in the `0f..1f` range. Maps directly to `Color(r, g, b, alpha)`.
 * - [Theme] — References a Material 3 color role from `MaterialTheme.colorScheme`. Adapts
 *   automatically to light/dark theme. Prefer this variant for all non-brand-specific UI. An optional
 *   [Theme.alpha] in `0f..1f` is applied to the resolved role (values outside the range are clamped);
 *   when `null` the role is used unchanged and the field is absent from the JSON.
 *
 * **DSL helpers (mosaic-server):**
 * ```kotlin
 * color(themeColorPrimary())                  // Theme variant — preferred
 * color(hex = "#FF5722")                      // Hex variant (6-char)
 * color(themeColorOnSurface(), alpha = 0.38f) // Theme variant with alpha
 * color(r = 1f, g = 0f, b = 0f, alpha = 1f)  // Rgba variant
 * ColorSchema.Hex("#FFAABBCC")                // Direct construction also valid
 * ```
 *
 * **Theme color helpers:** `themeColorPrimary()`, `themeColorOnPrimary()`, `themeColorPrimaryContainer()`,
 * `themeColorOnPrimaryContainer()`, `themeColorSecondary()`, `themeColorOnSecondary()`,
 * `themeColorSecondaryContainer()`, `themeColorOnSecondaryContainer()`, `themeColorTertiary()`,
 * `themeColorOnTertiary()`, `themeColorTertiaryContainer()`, `themeColorOnTertiaryContainer()`,
 * `themeColorError()`, `themeColorOnError()`, `themeColorErrorContainer()`, `themeColorOnErrorContainer()`,
 * `themeColorBackground()`, `themeColorOnBackground()`, `themeColorSurface()`, `themeColorOnSurface()`,
 * `themeColorSurfaceVariant()`, `themeColorOnSurfaceVariant()`, `themeColorOutline()`,
 * `themeColorOutlineVariant()`, `themeColorScrim()`, `themeColorInverseSurface()`,
 * `themeColorInverseOnSurface()`, `themeColorInversePrimary()`, `themeColorSurfaceDim()`,
 * `themeColorSurfaceBright()`, `themeColorSurfaceContainerLowest()`, `themeColorSurfaceContainerLow()`,
 * `themeColorSurfaceContainer()`, `themeColorSurfaceContainerHigh()`, `themeColorSurfaceContainerHighest()`,
 * `themeColorSurfaceTint()`, `themeColorPrimaryFixed()`, `themeColorPrimaryFixedDim()`,
 * `themeColorOnPrimaryFixed()`, `themeColorOnPrimaryFixedVariant()`, `themeColorSecondaryFixed()`,
 * `themeColorSecondaryFixedDim()`, `themeColorOnSecondaryFixed()`, `themeColorOnSecondaryFixedVariant()`,
 * `themeColorTertiaryFixed()`, `themeColorTertiaryFixedDim()`, `themeColorOnTertiaryFixed()`,
 * `themeColorOnTertiaryFixedVariant()`.
 */
@Immutable
@Serializable
sealed interface ColorSchema {

    @Serializable
    @SerialName("hex")
    data class Hex(
        @SerialName("value") val value: String
    ) : ColorSchema

    @Serializable
    @SerialName("rgba")
    data class Rgba(
        @SerialName("r") val r: Float,
        @SerialName("g") val g: Float,
        @SerialName("b") val b: Float,
        @SerialName("alpha") val alpha: Float
    ) : ColorSchema

    @Serializable
    @SerialName("theme")
    data class Theme(
        @SerialName("value") val value: Color,
        @SerialName("alpha") val alpha: Float? = null
    ) : ColorSchema {

        enum class Color {
            PRIMARY,
            ON_PRIMARY,
            PRIMARY_CONTAINER,
            ON_PRIMARY_CONTAINER,
            SECONDARY,
            ON_SECONDARY,
            SECONDARY_CONTAINER,
            ON_SECONDARY_CONTAINER,
            TERTIARY,
            ON_TERTIARY,
            TERTIARY_CONTAINER,
            ON_TERTIARY_CONTAINER,
            ERROR,
            ON_ERROR,
            ERROR_CONTAINER,
            ON_ERROR_CONTAINER,
            BACKGROUND,
            ON_BACKGROUND,
            SURFACE,
            ON_SURFACE,
            SURFACE_VARIANT,
            ON_SURFACE_VARIANT,
            OUTLINE,
            OUTLINE_VARIANT,
            SCRIM,
            INVERSE_SURFACE,
            INVERSE_ON_SURFACE,
            INVERSE_PRIMARY,
            SURFACE_DIM,
            SURFACE_BRIGHT,
            SURFACE_CONTAINER_LOWEST,
            SURFACE_CONTAINER_LOW,
            SURFACE_CONTAINER,
            SURFACE_CONTAINER_HIGH,
            SURFACE_CONTAINER_HIGHEST,
            SURFACE_TINT,
            PRIMARY_FIXED,
            PRIMARY_FIXED_DIM,
            ON_PRIMARY_FIXED,
            ON_PRIMARY_FIXED_VARIANT,
            SECONDARY_FIXED,
            SECONDARY_FIXED_DIM,
            ON_SECONDARY_FIXED,
            ON_SECONDARY_FIXED_VARIANT,
            TERTIARY_FIXED,
            TERTIARY_FIXED_DIM,
            ON_TERTIARY_FIXED,
            ON_TERTIARY_FIXED_VARIANT
        }
    }
}