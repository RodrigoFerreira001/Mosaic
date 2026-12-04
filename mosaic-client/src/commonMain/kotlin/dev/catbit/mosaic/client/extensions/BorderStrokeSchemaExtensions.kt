package dev.catbit.mosaic.client.extensions

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema

/**
 * Converts a [BorderStrokeSchema] into the Compose [BorderStroke] a Material 3 component takes as its `border`
 * parameter. It is `@Composable` because the color may be a theme role; a negative thickness resolves as `0`.
 */
@Composable
fun BorderStrokeSchema.toBorderStroke(): BorderStroke = BorderStroke(
    width = thickness.coerceAtLeast(0).dp,
    color = color.toComposeColor()
)
