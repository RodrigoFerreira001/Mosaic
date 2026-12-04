package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.SelectableChipElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema

/**
 * Resolvers of [SelectableChipElevationSchema] for the filter and input chips. A state left `null` takes
 * the Material 3 default of that chip. For the flat filter chip the pressed, focused and hovered states
 * have their own default (0, 0 and 1dp) and only the disabled state follows the resting `elevation`; for
 * the input chip the pressed, focused, hovered and disabled states follow the resting `elevation`; the
 * elevated filter chip has a fixed default per state. The dragged state defaults to 8dp. The values are the
 * elevation tokens of Material 3 `1.12.0-alpha03` and must be rechecked when that version changes. Use them as
 * `schema?.resolveFilter() ?: FilterChipDefaults.filterChipElevation()`.
 */
@Composable
fun SelectableChipElevationSchema.resolveFilter(): SelectableChipElevation {
    val resting: Dp = elevation.toDpOr(0.dp)
    return FilterChipDefaults.filterChipElevation(
        elevation = resting,
        pressedElevation = pressedElevation.toDpOr(0.dp),
        focusedElevation = focusedElevation.toDpOr(0.dp),
        hoveredElevation = hoveredElevation.toDpOr(1.dp),
        draggedElevation = draggedElevation.toDpOr(8.dp),
        disabledElevation = disabledElevation.toDpOr(resting)
    )
}

@Composable
fun SelectableChipElevationSchema.resolveElevatedFilter(): SelectableChipElevation = FilterChipDefaults.elevatedFilterChipElevation(
    elevation = elevation.toDpOr(1.dp),
    pressedElevation = pressedElevation.toDpOr(1.dp),
    focusedElevation = focusedElevation.toDpOr(1.dp),
    hoveredElevation = hoveredElevation.toDpOr(3.dp),
    draggedElevation = draggedElevation.toDpOr(8.dp),
    disabledElevation = disabledElevation.toDpOr(0.dp)
)

@Composable
fun SelectableChipElevationSchema.resolveInput(): SelectableChipElevation {
    val resting: Dp = elevation.toDpOr(0.dp)
    return InputChipDefaults.inputChipElevation(
        elevation = resting,
        pressedElevation = pressedElevation.toDpOr(resting),
        focusedElevation = focusedElevation.toDpOr(resting),
        hoveredElevation = hoveredElevation.toDpOr(resting),
        draggedElevation = draggedElevation.toDpOr(8.dp),
        disabledElevation = disabledElevation.toDpOr(resting)
    )
}
