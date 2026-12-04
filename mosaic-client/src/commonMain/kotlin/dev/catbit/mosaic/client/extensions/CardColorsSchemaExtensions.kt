package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.CardColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.CardColorsSchema

/**
 * Applies this [CardColorsSchema] over [base], the CardColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base].
 */
@Composable
fun CardColorsSchema?.resolve(base: CardColors): CardColors = this?.let { schema ->
    base.copy(
        containerColor = schema.containerColor.toComposeColorOrUnspecified(),
        contentColor = schema.contentColor.toComposeColorOrUnspecified(),
        disabledContainerColor = schema.disabledContainerColor.toComposeColorOrUnspecified(),
        disabledContentColor = schema.disabledContentColor.toComposeColorOrUnspecified()
    )
} ?: base
