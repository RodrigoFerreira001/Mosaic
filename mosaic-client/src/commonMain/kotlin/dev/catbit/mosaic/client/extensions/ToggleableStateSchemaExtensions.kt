package dev.catbit.mosaic.client.extensions

import androidx.compose.ui.state.ToggleableState
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema

fun ToggleableStateSchema.toComposeState() = when (this) {
    ToggleableStateSchema.ON -> ToggleableState.On
    ToggleableStateSchema.OFF -> ToggleableState.Off
    ToggleableStateSchema.INDETERMINATE -> ToggleableState.Indeterminate
}

/** The name of this state on the wire, the same text the schema serializes. */
fun ToggleableStateSchema.wireName() = when (this) {
    ToggleableStateSchema.ON -> "on"
    ToggleableStateSchema.OFF -> "off"
    ToggleableStateSchema.INDETERMINATE -> "indeterminate"
}
