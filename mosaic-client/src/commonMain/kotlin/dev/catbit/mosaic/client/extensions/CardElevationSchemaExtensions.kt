package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.core.data.schemas.tile.style.CardElevationSchema

/**
 * Resolvers of [CardElevationSchema] for the Material 3 card kinds. A state left `null` takes the Material 3
 * default of that kind; the defaults are the elevation tokens of Material 3 `1.12.0-alpha03` and must be
 * rechecked when that version changes. For the outlined card the pressed, focused and hovered states
 * default to the default elevation, as `outlinedCardElevation` does. Use them as
 * `schema?.resolveFilled() ?: CardDefaults.cardElevation()`.
 */
@Composable
fun CardElevationSchema.resolveFilled(): CardElevation = CardDefaults.cardElevation(
    defaultElevation = defaultElevation.toDpOr(0.dp),
    pressedElevation = pressedElevation.toDpOr(0.dp),
    focusedElevation = focusedElevation.toDpOr(0.dp),
    hoveredElevation = hoveredElevation.toDpOr(1.dp),
    draggedElevation = draggedElevation.toDpOr(6.dp),
    disabledElevation = disabledElevation.toDpOr(0.dp)
)

@Composable
fun CardElevationSchema.resolveElevated(): CardElevation = CardDefaults.elevatedCardElevation(
    defaultElevation = defaultElevation.toDpOr(1.dp),
    pressedElevation = pressedElevation.toDpOr(1.dp),
    focusedElevation = focusedElevation.toDpOr(1.dp),
    hoveredElevation = hoveredElevation.toDpOr(3.dp),
    draggedElevation = draggedElevation.toDpOr(8.dp),
    disabledElevation = disabledElevation.toDpOr(1.dp)
)

@Composable
fun CardElevationSchema.resolveOutlined(): CardElevation {
    val default: Dp = defaultElevation.toDpOr(0.dp)
    return CardDefaults.outlinedCardElevation(
        defaultElevation = default,
        pressedElevation = pressedElevation.toDpOr(default),
        focusedElevation = focusedElevation.toDpOr(default),
        hoveredElevation = hoveredElevation.toDpOr(default),
        draggedElevation = draggedElevation.toDpOr(6.dp),
        disabledElevation = disabledElevation.toDpOr(0.dp)
    )
}
