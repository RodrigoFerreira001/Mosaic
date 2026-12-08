package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.button_group

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface ButtonGroupTileEvents : TileEvent {
    data class OnItemCheckChanged(val itemId: String, val isChecked: Boolean) : ButtonGroupTileEvents
}
