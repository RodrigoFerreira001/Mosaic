package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.IconButtonColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.IconButtonColorsSchema

/**
 * Applies this [IconButtonColorsSchema] over [base], the IconButtonColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base].
 */
@Composable
fun IconButtonColorsSchema?.resolve(base: IconButtonColors): IconButtonColors = this?.let { schema ->
    base.copy(
        containerColor = schema.containerColor.toComposeColorOrUnspecified(),
        contentColor = schema.contentColor.toComposeColorOrUnspecified(),
        disabledContainerColor = schema.disabledContainerColor.toComposeColorOrUnspecified(),
        disabledContentColor = schema.disabledContentColor.toComposeColorOrUnspecified()
    )
} ?: base
