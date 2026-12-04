package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.ChipColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipColorsSchema

/**
 * Applies this [ChipColorsSchema] over [base], the ChipColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base].
 */
@Composable
fun ChipColorsSchema?.resolve(base: ChipColors): ChipColors = this?.let { schema ->
    base.copy(
        containerColor = schema.containerColor.toComposeColorOrUnspecified(),
        labelColor = schema.labelColor.toComposeColorOrUnspecified(),
        leadingIconContentColor = schema.leadingIconContentColor.toComposeColorOrUnspecified(),
        trailingIconContentColor = schema.trailingIconContentColor.toComposeColorOrUnspecified(),
        disabledContainerColor = schema.disabledContainerColor.toComposeColorOrUnspecified(),
        disabledLabelColor = schema.disabledLabelColor.toComposeColorOrUnspecified(),
        disabledLeadingIconContentColor = schema.disabledLeadingIconContentColor.toComposeColorOrUnspecified(),
        disabledTrailingIconContentColor = schema.disabledTrailingIconContentColor.toComposeColorOrUnspecified()
    )
} ?: base
