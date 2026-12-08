package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_toggle_button

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface IconToggleButtonTileEvents : TileEvent {
    data class OnCheckChanged(val isChecked: Boolean) : IconToggleButtonTileEvents
}
