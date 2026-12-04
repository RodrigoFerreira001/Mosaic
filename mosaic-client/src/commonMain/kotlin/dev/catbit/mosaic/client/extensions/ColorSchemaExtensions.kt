package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema

/**
 * Converts a [ColorSchema] into its Compose [Color] counterpart — [ColorSchema.Hex] and
 * [ColorSchema.Rgba] resolve directly, while [ColorSchema.Theme] reads the matching role off
 * `MaterialTheme.colorScheme`, which is why this is `@Composable` at all (and, in turn, why it
 * always reflects the app's current theme, including a live `SetTheme` swap). When the theme color
 * carries an `alpha`, it is clamped to `0f..1f` and applied to the resolved role.
 */
@Composable
fun ColorSchema.toComposeColor(): Color = when (this) {
    is ColorSchema.Hex -> value.toColor()
    is ColorSchema.Rgba -> Color(r, g, b, alpha)
    is ColorSchema.Theme -> resolveThemeColor(value).withAlpha(alpha)
}

private fun Color.withAlpha(alpha: Float?) = alpha?.let { copy(alpha = it.coerceIn(0f, 1f)) } ?: this

@Composable
private fun resolveThemeColor(value: ColorSchema.Theme.Color): Color = when (value) {
    ColorSchema.Theme.Color.PRIMARY -> MaterialTheme.colorScheme.primary
    ColorSchema.Theme.Color.ON_PRIMARY -> MaterialTheme.colorScheme.onPrimary
    ColorSchema.Theme.Color.PRIMARY_CONTAINER -> MaterialTheme.colorScheme.primaryContainer
    ColorSchema.Theme.Color.ON_PRIMARY_CONTAINER -> MaterialTheme.colorScheme.onPrimaryContainer
    ColorSchema.Theme.Color.SECONDARY -> MaterialTheme.colorScheme.secondary
    ColorSchema.Theme.Color.ON_SECONDARY -> MaterialTheme.colorScheme.onSecondary
    ColorSchema.Theme.Color.SECONDARY_CONTAINER -> MaterialTheme.colorScheme.secondaryContainer
    ColorSchema.Theme.Color.ON_SECONDARY_CONTAINER -> MaterialTheme.colorScheme.onSecondaryContainer
    ColorSchema.Theme.Color.TERTIARY -> MaterialTheme.colorScheme.tertiary
    ColorSchema.Theme.Color.ON_TERTIARY -> MaterialTheme.colorScheme.onTertiary
    ColorSchema.Theme.Color.TERTIARY_CONTAINER -> MaterialTheme.colorScheme.tertiaryContainer
    ColorSchema.Theme.Color.ON_TERTIARY_CONTAINER -> MaterialTheme.colorScheme.onTertiaryContainer
    ColorSchema.Theme.Color.ERROR -> MaterialTheme.colorScheme.error
    ColorSchema.Theme.Color.ON_ERROR -> MaterialTheme.colorScheme.onError
    ColorSchema.Theme.Color.ERROR_CONTAINER -> MaterialTheme.colorScheme.errorContainer
    ColorSchema.Theme.Color.ON_ERROR_CONTAINER -> MaterialTheme.colorScheme.onErrorContainer
    ColorSchema.Theme.Color.BACKGROUND -> MaterialTheme.colorScheme.background
    ColorSchema.Theme.Color.ON_BACKGROUND -> MaterialTheme.colorScheme.onBackground
    ColorSchema.Theme.Color.SURFACE -> MaterialTheme.colorScheme.surface
    ColorSchema.Theme.Color.ON_SURFACE -> MaterialTheme.colorScheme.onSurface
    ColorSchema.Theme.Color.SURFACE_VARIANT -> MaterialTheme.colorScheme.surfaceVariant
    ColorSchema.Theme.Color.ON_SURFACE_VARIANT -> MaterialTheme.colorScheme.onSurfaceVariant
    ColorSchema.Theme.Color.OUTLINE -> MaterialTheme.colorScheme.outline
    ColorSchema.Theme.Color.OUTLINE_VARIANT -> MaterialTheme.colorScheme.outlineVariant
    ColorSchema.Theme.Color.SCRIM -> MaterialTheme.colorScheme.scrim
    ColorSchema.Theme.Color.INVERSE_SURFACE -> MaterialTheme.colorScheme.inverseSurface
    ColorSchema.Theme.Color.INVERSE_ON_SURFACE -> MaterialTheme.colorScheme.inverseOnSurface
    ColorSchema.Theme.Color.INVERSE_PRIMARY -> MaterialTheme.colorScheme.inversePrimary
    ColorSchema.Theme.Color.SURFACE_DIM -> MaterialTheme.colorScheme.surfaceDim
    ColorSchema.Theme.Color.SURFACE_BRIGHT -> MaterialTheme.colorScheme.surfaceBright
    ColorSchema.Theme.Color.SURFACE_CONTAINER_LOWEST -> MaterialTheme.colorScheme.surfaceContainerLowest
    ColorSchema.Theme.Color.SURFACE_CONTAINER_LOW -> MaterialTheme.colorScheme.surfaceContainerLow
    ColorSchema.Theme.Color.SURFACE_CONTAINER -> MaterialTheme.colorScheme.surfaceContainer
    ColorSchema.Theme.Color.SURFACE_CONTAINER_HIGH -> MaterialTheme.colorScheme.surfaceContainerHigh
    ColorSchema.Theme.Color.SURFACE_CONTAINER_HIGHEST -> MaterialTheme.colorScheme.surfaceContainerHighest
    ColorSchema.Theme.Color.SURFACE_TINT -> MaterialTheme.colorScheme.surfaceTint
    ColorSchema.Theme.Color.PRIMARY_FIXED -> MaterialTheme.colorScheme.primaryFixed
    ColorSchema.Theme.Color.PRIMARY_FIXED_DIM -> MaterialTheme.colorScheme.primaryFixedDim
    ColorSchema.Theme.Color.ON_PRIMARY_FIXED -> MaterialTheme.colorScheme.onPrimaryFixed
    ColorSchema.Theme.Color.ON_PRIMARY_FIXED_VARIANT -> MaterialTheme.colorScheme.onPrimaryFixedVariant
    ColorSchema.Theme.Color.SECONDARY_FIXED -> MaterialTheme.colorScheme.secondaryFixed
    ColorSchema.Theme.Color.SECONDARY_FIXED_DIM -> MaterialTheme.colorScheme.secondaryFixedDim
    ColorSchema.Theme.Color.ON_SECONDARY_FIXED -> MaterialTheme.colorScheme.onSecondaryFixed
    ColorSchema.Theme.Color.ON_SECONDARY_FIXED_VARIANT -> MaterialTheme.colorScheme.onSecondaryFixedVariant
    ColorSchema.Theme.Color.TERTIARY_FIXED -> MaterialTheme.colorScheme.tertiaryFixed
    ColorSchema.Theme.Color.TERTIARY_FIXED_DIM -> MaterialTheme.colorScheme.tertiaryFixedDim
    ColorSchema.Theme.Color.ON_TERTIARY_FIXED -> MaterialTheme.colorScheme.onTertiaryFixed
    ColorSchema.Theme.Color.ON_TERTIARY_FIXED_VARIANT -> MaterialTheme.colorScheme.onTertiaryFixedVariant
}

/** Resolves an optional [ColorSchema] for a Compose `copy(...)` that treats `Color.Unspecified` as "keep the
 * current color" — the contract the Material 3 `*Colors` classes follow. */
@Composable
fun ColorSchema?.toComposeColorOrUnspecified(): Color = this?.toComposeColor() ?: Color.Unspecified
