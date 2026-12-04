package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.SelectableChipColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.InputChipColorsSchema

/**
 * Applies this [InputChipColorsSchema] over [base], the SelectableChipColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base].
 */
@Composable
fun InputChipColorsSchema?.resolve(base: SelectableChipColors): SelectableChipColors = this?.let { schema ->
    base.copy(
        containerColor = schema.containerColor.toComposeColorOrUnspecified(),
        labelColor = schema.labelColor.toComposeColorOrUnspecified(),
        leadingIconColor = schema.leadingIconColor.toComposeColorOrUnspecified(),
        trailingIconColor = schema.trailingIconColor.toComposeColorOrUnspecified(),
        disabledContainerColor = schema.disabledContainerColor.toComposeColorOrUnspecified(),
        disabledLabelColor = schema.disabledLabelColor.toComposeColorOrUnspecified(),
        disabledLeadingIconColor = schema.disabledLeadingIconColor.toComposeColorOrUnspecified(),
        disabledTrailingIconColor = schema.disabledTrailingIconColor.toComposeColorOrUnspecified(),
        selectedContainerColor = schema.selectedContainerColor.toComposeColorOrUnspecified(),
        disabledSelectedContainerColor = schema.disabledSelectedContainerColor.toComposeColorOrUnspecified(),
        selectedLabelColor = schema.selectedLabelColor.toComposeColorOrUnspecified(),
        selectedLeadingIconColor = schema.selectedLeadingIconColor.toComposeColorOrUnspecified(),
        selectedTrailingIconColor = schema.selectedTrailingIconColor.toComposeColorOrUnspecified()
    )
} ?: base
