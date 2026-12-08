package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.tri_state_checkbox

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema

sealed interface TriStateCheckboxTileEvents : TileEvent {
    data class OnStateChanged(val state: ToggleableStateSchema) : TriStateCheckboxTileEvents
}
