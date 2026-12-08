package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.SegmentedButtonColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.SegmentedButtonColorsSchema

/**
 * Applies this [SegmentedButtonColorsSchema] over [base], the SegmentedButtonColors a segment would use by default.
 * A property left `null` keeps the matching color of [base].
 */
@Composable
fun SegmentedButtonColorsSchema?.resolve(base: SegmentedButtonColors): SegmentedButtonColors = this?.let { schema ->
    base.copy(
        activeContainerColor = schema.activeContainerColor.toComposeColorOrUnspecified(),
        activeContentColor = schema.activeContentColor.toComposeColorOrUnspecified(),
        activeBorderColor = schema.activeBorderColor.toComposeColorOrUnspecified(),
        inactiveContainerColor = schema.inactiveContainerColor.toComposeColorOrUnspecified(),
        inactiveContentColor = schema.inactiveContentColor.toComposeColorOrUnspecified(),
        inactiveBorderColor = schema.inactiveBorderColor.toComposeColorOrUnspecified(),
        disabledActiveContainerColor = schema.disabledActiveContainerColor.toComposeColorOrUnspecified(),
        disabledActiveContentColor = schema.disabledActiveContentColor.toComposeColorOrUnspecified(),
        disabledActiveBorderColor = schema.disabledActiveBorderColor.toComposeColorOrUnspecified(),
        disabledInactiveContainerColor = schema.disabledInactiveContainerColor.toComposeColorOrUnspecified(),
        disabledInactiveContentColor = schema.disabledInactiveContentColor.toComposeColorOrUnspecified(),
        disabledInactiveBorderColor = schema.disabledInactiveBorderColor.toComposeColorOrUnspecified()
    )
} ?: base

/**
 * Border color of a segment, picked like Compose does; `SegmentedButtonColors.borderColor` is internal, so the same
 * selection is made here from the public properties.
 */
fun SegmentedButtonColors.borderColorFor(enabled: Boolean, active: Boolean) = when {
    enabled && active -> activeBorderColor
    enabled -> inactiveBorderColor
    active -> disabledActiveBorderColor
    else -> disabledInactiveBorderColor
}
