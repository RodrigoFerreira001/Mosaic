package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.toggle_button

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface ToggleButtonTileEvents : TileEvent {
    data class OnCheckChanged(val isChecked: Boolean) : ToggleButtonTileEvents
}
