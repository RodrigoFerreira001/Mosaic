package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.ButtonColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonColorsSchema

/**
 * Applies this [ButtonColorsSchema] over [base], the ButtonColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base].
 */
@Composable
fun ButtonColorsSchema?.resolve(base: ButtonColors): ButtonColors = this?.let { schema ->
    base.copy(
        containerColor = schema.containerColor.toComposeColorOrUnspecified(),
        contentColor = schema.contentColor.toComposeColorOrUnspecified(),
        disabledContainerColor = schema.disabledContainerColor.toComposeColorOrUnspecified(),
        disabledContentColor = schema.disabledContentColor.toComposeColorOrUnspecified()
    )
} ?: base
