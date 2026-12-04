package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ChipElevation
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipElevationSchema

/**
 * Resolvers of [ChipElevationSchema] for the assist and suggestion chips. A state left `null` takes the
 * Material 3 default of that chip. For the flat chips the pressed, focused, hovered and disabled states
 * default to the resting `elevation` (so setting only `elevation` moves all of them), and the dragged state
 * defaults to 8dp; the elevated chips have a fixed default per state. The values are the elevation
 * tokens of Material 3 `1.12.0-alpha03` and must be rechecked when that version changes. Use them as
 * `schema?.resolveAssist() ?: AssistChipDefaults.assistChipElevation()`.
 */
@Composable
fun ChipElevationSchema.resolveAssist(): ChipElevation {
    val resting: Dp = elevation.toDpOr(0.dp)
    return AssistChipDefaults.assistChipElevation(
        elevation = resting,
        pressedElevation = pressedElevation.toDpOr(resting),
        focusedElevation = focusedElevation.toDpOr(resting),
        hoveredElevation = hoveredElevation.toDpOr(resting),
        draggedElevation = draggedElevation.toDpOr(8.dp),
        disabledElevation = disabledElevation.toDpOr(resting)
    )
}

@Composable
fun ChipElevationSchema.resolveElevatedAssist(): ChipElevation = AssistChipDefaults.elevatedAssistChipElevation(
    elevation = elevation.toDpOr(1.dp),
    pressedElevation = pressedElevation.toDpOr(1.dp),
    focusedElevation = focusedElevation.toDpOr(1.dp),
    hoveredElevation = hoveredElevation.toDpOr(3.dp),
    draggedElevation = draggedElevation.toDpOr(8.dp),
    disabledElevation = disabledElevation.toDpOr(0.dp)
)

@Composable
fun ChipElevationSchema.resolveSuggestion(): ChipElevation {
    val resting: Dp = elevation.toDpOr(0.dp)
    return SuggestionChipDefaults.suggestionChipElevation(
        elevation = resting,
        pressedElevation = pressedElevation.toDpOr(resting),
        focusedElevation = focusedElevation.toDpOr(resting),
        hoveredElevation = hoveredElevation.toDpOr(resting),
        draggedElevation = draggedElevation.toDpOr(8.dp),
        disabledElevation = disabledElevation.toDpOr(resting)
    )
}

@Composable
fun ChipElevationSchema.resolveElevatedSuggestion(): ChipElevation = SuggestionChipDefaults.elevatedSuggestionChipElevation(
    elevation = elevation.toDpOr(1.dp),
    pressedElevation = pressedElevation.toDpOr(1.dp),
    focusedElevation = focusedElevation.toDpOr(1.dp),
    hoveredElevation = hoveredElevation.toDpOr(3.dp),
    draggedElevation = draggedElevation.toDpOr(8.dp),
    disabledElevation = disabledElevation.toDpOr(0.dp)
)
