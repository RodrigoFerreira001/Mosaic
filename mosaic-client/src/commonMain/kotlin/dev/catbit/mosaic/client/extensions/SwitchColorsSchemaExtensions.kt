package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.SwitchColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.SwitchColorsSchema

/**
 * Applies this [SwitchColorsSchema] over [base], the SwitchColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base].
 */
@Composable
fun SwitchColorsSchema?.resolve(base: SwitchColors): SwitchColors = this?.let { schema ->
    base.copy(
        checkedThumbColor = schema.checkedThumbColor.toComposeColorOrUnspecified(),
        checkedTrackColor = schema.checkedTrackColor.toComposeColorOrUnspecified(),
        checkedBorderColor = schema.checkedBorderColor.toComposeColorOrUnspecified(),
        checkedIconColor = schema.checkedIconColor.toComposeColorOrUnspecified(),
        uncheckedThumbColor = schema.uncheckedThumbColor.toComposeColorOrUnspecified(),
        uncheckedTrackColor = schema.uncheckedTrackColor.toComposeColorOrUnspecified(),
        uncheckedBorderColor = schema.uncheckedBorderColor.toComposeColorOrUnspecified(),
        uncheckedIconColor = schema.uncheckedIconColor.toComposeColorOrUnspecified(),
        disabledCheckedThumbColor = schema.disabledCheckedThumbColor.toComposeColorOrUnspecified(),
        disabledCheckedTrackColor = schema.disabledCheckedTrackColor.toComposeColorOrUnspecified(),
        disabledCheckedBorderColor = schema.disabledCheckedBorderColor.toComposeColorOrUnspecified(),
        disabledCheckedIconColor = schema.disabledCheckedIconColor.toComposeColorOrUnspecified(),
        disabledUncheckedThumbColor = schema.disabledUncheckedThumbColor.toComposeColorOrUnspecified(),
        disabledUncheckedTrackColor = schema.disabledUncheckedTrackColor.toComposeColorOrUnspecified(),
        disabledUncheckedBorderColor = schema.disabledUncheckedBorderColor.toComposeColorOrUnspecified(),
        disabledUncheckedIconColor = schema.disabledUncheckedIconColor.toComposeColorOrUnspecified()
    )
} ?: base
