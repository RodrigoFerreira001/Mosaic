package dev.catbit.mosaic.client.extensions

import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.TextSelectionColorsSchema

/**
 * Applies this [TextSelectionColorsSchema] over [base], the `TextSelectionColors` the text field would
 * use by default. A property left `null` keeps the matching color of [base].
 */
@Composable
fun TextSelectionColorsSchema?.resolve(base: TextSelectionColors): TextSelectionColors = this?.let { schema ->
    TextSelectionColors(
        handleColor = schema.handleColor?.toComposeColor() ?: base.handleColor,
        backgroundColor = schema.backgroundColor?.toComposeColor() ?: base.backgroundColor
    )
} ?: base
