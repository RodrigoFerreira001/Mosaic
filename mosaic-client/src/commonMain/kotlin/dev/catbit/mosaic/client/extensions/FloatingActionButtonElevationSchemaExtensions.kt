package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema

/**
 * Resolves this [FloatingActionButtonElevationSchema] for the floating action buttons. A state left `null`
 * takes the Material 3 default (6dp, with 8dp when hovered), the elevation tokens of Material 3
 * `1.12.0-alpha03`, which must be rechecked when that version changes. Use it as
 * `schema?.resolve() ?: FloatingActionButtonDefaults.elevation()`.
 */
@Composable
fun FloatingActionButtonElevationSchema.resolve(): FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(
    defaultElevation = defaultElevation.toDpOr(6.dp),
    pressedElevation = pressedElevation.toDpOr(6.dp),
    focusedElevation = focusedElevation.toDpOr(6.dp),
    hoveredElevation = hoveredElevation.toDpOr(8.dp)
)
