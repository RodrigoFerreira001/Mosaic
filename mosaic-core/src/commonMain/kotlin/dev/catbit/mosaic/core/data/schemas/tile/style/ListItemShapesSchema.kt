package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Shape overrides for Compose's `ListItemShapes`, applied by the interactive forms of `ListItem` and by
 * `SegmentedListItem` over `ListItemDefaults.shapes()`.
 *
 * [shape] is the shape of the row at rest and the others the shape it takes when selected, pressed, focused, hovered
 * or dragged. A property left `null` keeps the default Compose picks, so setting one shape changes only that shape.
 * The stable form of `ListItem` has no shapes and ignores this value.
 */
@Immutable
@Serializable
data class ListItemShapesSchema(
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("selectedShape") val selectedShape: ShapeSchema? = null,
    @SerialName("pressedShape") val pressedShape: ShapeSchema? = null,
    @SerialName("focusedShape") val focusedShape: ShapeSchema? = null,
    @SerialName("hoveredShape") val hoveredShape: ShapeSchema? = null,
    @SerialName("draggedShape") val draggedShape: ShapeSchema? = null
)
