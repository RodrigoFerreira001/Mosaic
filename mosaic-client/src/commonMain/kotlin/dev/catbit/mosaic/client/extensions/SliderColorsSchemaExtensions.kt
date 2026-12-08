package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.SliderColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.SliderColorsSchema

/**
 * Applies this [SliderColorsSchema] over [base], the SliderColors the component would use by default. A property left
 * `null` keeps the matching color of [base].
 */
@Composable
fun SliderColorsSchema?.resolve(base: SliderColors): SliderColors = this?.let { schema ->
    base.copy(
        thumbColor = schema.thumbColor.toComposeColorOrUnspecified(),
        activeTrackColor = schema.activeTrackColor.toComposeColorOrUnspecified(),
        activeTickColor = schema.activeTickColor.toComposeColorOrUnspecified(),
        inactiveTrackColor = schema.inactiveTrackColor.toComposeColorOrUnspecified(),
        inactiveTickColor = schema.inactiveTickColor.toComposeColorOrUnspecified(),
        disabledThumbColor = schema.disabledThumbColor.toComposeColorOrUnspecified(),
        disabledActiveTrackColor = schema.disabledActiveTrackColor.toComposeColorOrUnspecified(),
        disabledActiveTickColor = schema.disabledActiveTickColor.toComposeColorOrUnspecified(),
        disabledInactiveTrackColor = schema.disabledInactiveTrackColor.toComposeColorOrUnspecified(),
        disabledInactiveTickColor = schema.disabledInactiveTickColor.toComposeColorOrUnspecified()
    )
} ?: base
