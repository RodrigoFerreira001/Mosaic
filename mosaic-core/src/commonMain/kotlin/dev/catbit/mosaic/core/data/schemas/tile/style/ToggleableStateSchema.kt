package dev.catbit.mosaic.core.data.schemas.tile.style

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The state of a `TriStateCheckbox`, Compose's `ToggleableState`: [ON] draws a check mark, [OFF] an empty box and
 * [INDETERMINATE] a dash, the state of a parent checkbox whose children are partly checked.
 */
@Serializable
enum class ToggleableStateSchema {
    @SerialName("on") ON,
    @SerialName("off") OFF,
    @SerialName("indeterminate") INDETERMINATE
}
