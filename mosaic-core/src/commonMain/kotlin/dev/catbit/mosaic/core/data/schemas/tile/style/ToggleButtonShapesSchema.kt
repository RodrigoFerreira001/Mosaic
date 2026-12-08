package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Shape overrides for Compose's `ToggleButtonShapes`, used by `ToggleButton`.
 *
 * [shape] is the resting shape, [pressedShape] the shape while pressed and [checkedShape] the shape while checked.
 * A property left `null` keeps the matching shape of `ToggleButtonDefaults.shapesFor` for the default button height.
 */
@Immutable
@Serializable
data class ToggleButtonShapesSchema(
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("pressedShape") val pressedShape: ShapeSchema? = null,
    @SerialName("checkedShape") val checkedShape: ShapeSchema? = null
)
