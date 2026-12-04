package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema

/**
 * Resolvers of [ButtonElevationSchema] for the Material 3 button variants. A state left `null` takes the
 * Material 3 default of that variant; the defaults are the elevation tokens of Material 3
 * `1.12.0-alpha03` and must be rechecked when that version changes. Use them as
 * `schema?.resolveFilled() ?: ButtonDefaults.buttonElevation()`.
 */
@Composable
fun ButtonElevationSchema.resolveFilled(): ButtonElevation = resolve(0.dp, 0.dp, 0.dp, 1.dp, 0.dp) { d, p, f, h, x ->
    ButtonDefaults.buttonElevation(d, p, f, h, x)
}

@Composable
fun ButtonElevationSchema.resolveElevated(): ButtonElevation = resolve(1.dp, 1.dp, 1.dp, 3.dp, 0.dp) { d, p, f, h, x ->
    ButtonDefaults.elevatedButtonElevation(d, p, f, h, x)
}

@Composable
fun ButtonElevationSchema.resolveFilledTonal(): ButtonElevation = resolve(0.dp, 0.dp, 0.dp, 1.dp, 0.dp) { d, p, f, h, x ->
    ButtonDefaults.filledTonalButtonElevation(d, p, f, h, x)
}

/** For the variants whose Compose default is no elevation at all (outlined and text buttons). */
@Composable
fun ButtonElevationSchema.resolveFlat(): ButtonElevation = resolve(0.dp, 0.dp, 0.dp, 0.dp, 0.dp) { d, p, f, h, x ->
    ButtonDefaults.buttonElevation(d, p, f, h, x)
}

@Composable
private fun ButtonElevationSchema.resolve(
    default: Dp,
    pressed: Dp,
    focused: Dp,
    hovered: Dp,
    disabled: Dp,
    factory: @Composable (Dp, Dp, Dp, Dp, Dp) -> ButtonElevation
): ButtonElevation = factory(
    defaultElevation.toDpOr(default),
    pressedElevation.toDpOr(pressed),
    focusedElevation.toDpOr(focused),
    hoveredElevation.toDpOr(hovered),
    disabledElevation.toDpOr(disabled)
)
