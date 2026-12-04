package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.CheckboxColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema

/**
 * Applies this [CheckboxColorsSchema] over [base], the CheckboxColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base].
 */
@Composable
fun CheckboxColorsSchema?.resolve(base: CheckboxColors): CheckboxColors = this?.let { schema ->
    base.copy(
        checkedCheckmarkColor = schema.checkedCheckmarkColor.toComposeColorOrUnspecified(),
        uncheckedCheckmarkColor = schema.uncheckedCheckmarkColor.toComposeColorOrUnspecified(),
        disabledCheckmarkColor = schema.disabledCheckmarkColor.toComposeColorOrUnspecified(),
        checkedBoxColor = schema.checkedBoxColor.toComposeColorOrUnspecified(),
        uncheckedBoxColor = schema.uncheckedBoxColor.toComposeColorOrUnspecified(),
        disabledCheckedBoxColor = schema.disabledCheckedBoxColor.toComposeColorOrUnspecified(),
        disabledUncheckedBoxColor = schema.disabledUncheckedBoxColor.toComposeColorOrUnspecified(),
        disabledIndeterminateBoxColor = schema.disabledIndeterminateBoxColor.toComposeColorOrUnspecified(),
        checkedBorderColor = schema.checkedBorderColor.toComposeColorOrUnspecified(),
        uncheckedBorderColor = schema.uncheckedBorderColor.toComposeColorOrUnspecified(),
        disabledBorderColor = schema.disabledBorderColor.toComposeColorOrUnspecified(),
        disabledUncheckedBorderColor = schema.disabledUncheckedBorderColor.toComposeColorOrUnspecified(),
        disabledIndeterminateBorderColor = schema.disabledIndeterminateBorderColor.toComposeColorOrUnspecified()
    )
} ?: base
