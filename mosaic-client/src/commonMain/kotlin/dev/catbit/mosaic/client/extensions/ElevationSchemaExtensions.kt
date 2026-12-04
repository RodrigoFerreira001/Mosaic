package dev.catbit.mosaic.client.extensions

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema

/**
 * Converts an [ElevationSchema] into a Compose [Dp]. [ElevationSchema.Dp] resolves to its amount, with a
 * negative value as `0`; [ElevationSchema.Level] resolves to the amount the Material 3 specification gives
 * the level: 0, 1, 3, 6, 8 and 12dp.
 */
fun ElevationSchema.toDp(): Dp = when (this) {
    is ElevationSchema.Dp -> value.coerceAtLeast(0).dp
    is ElevationSchema.Level -> when (value) {
        ElevationSchema.Level.Value.LEVEL_0 -> 0.dp
        ElevationSchema.Level.Value.LEVEL_1 -> 1.dp
        ElevationSchema.Level.Value.LEVEL_2 -> 3.dp
        ElevationSchema.Level.Value.LEVEL_3 -> 6.dp
        ElevationSchema.Level.Value.LEVEL_4 -> 8.dp
        ElevationSchema.Level.Value.LEVEL_5 -> 12.dp
    }
}

internal fun ElevationSchema?.toDpOr(fallback: Dp): Dp = this?.toDp() ?: fallback
