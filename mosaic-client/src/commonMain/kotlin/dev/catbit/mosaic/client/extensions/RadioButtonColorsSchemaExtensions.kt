package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.RadioButtonColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.RadioButtonColorsSchema

/**
 * Applies this [RadioButtonColorsSchema] over [base], the RadioButtonColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base].
 */
@Composable
fun RadioButtonColorsSchema?.resolve(base: RadioButtonColors): RadioButtonColors = this?.let { schema ->
    base.copy(
        selectedColor = schema.selectedColor.toComposeColorOrUnspecified(),
        unselectedColor = schema.unselectedColor.toComposeColorOrUnspecified(),
        disabledSelectedColor = schema.disabledSelectedColor.toComposeColorOrUnspecified(),
        disabledUnselectedColor = schema.disabledUnselectedColor.toComposeColorOrUnspecified()
    )
} ?: base
