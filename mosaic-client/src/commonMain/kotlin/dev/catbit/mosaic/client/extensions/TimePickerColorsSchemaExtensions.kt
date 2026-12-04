package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePickerColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.TimePickerColorsSchema

/**
 * Applies this [TimePickerColorsSchema] over [base], the TimePickerColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerColorsSchema?.resolve(base: TimePickerColors): TimePickerColors = this?.let { schema ->
    base.copy(
        clockDialColor = schema.clockDialColor.toComposeColorOrUnspecified(),
        clockDialSelectedContentColor = schema.clockDialSelectedContentColor.toComposeColorOrUnspecified(),
        clockDialUnselectedContentColor = schema.clockDialUnselectedContentColor.toComposeColorOrUnspecified(),
        selectorColor = schema.selectorColor.toComposeColorOrUnspecified(),
        containerColor = schema.containerColor.toComposeColorOrUnspecified(),
        periodSelectorBorderColor = schema.periodSelectorBorderColor.toComposeColorOrUnspecified(),
        periodSelectorSelectedContainerColor = schema.periodSelectorSelectedContainerColor.toComposeColorOrUnspecified(),
        periodSelectorUnselectedContainerColor = schema.periodSelectorUnselectedContainerColor.toComposeColorOrUnspecified(),
        periodSelectorSelectedContentColor = schema.periodSelectorSelectedContentColor.toComposeColorOrUnspecified(),
        periodSelectorUnselectedContentColor = schema.periodSelectorUnselectedContentColor.toComposeColorOrUnspecified(),
        timeSelectorSelectedContainerColor = schema.timeSelectorSelectedContainerColor.toComposeColorOrUnspecified(),
        timeSelectorUnselectedContainerColor = schema.timeSelectorUnselectedContainerColor.toComposeColorOrUnspecified(),
        timeSelectorSelectedContentColor = schema.timeSelectorSelectedContentColor.toComposeColorOrUnspecified(),
        timeSelectorUnselectedContentColor = schema.timeSelectorUnselectedContentColor.toComposeColorOrUnspecified()
    )
} ?: base
