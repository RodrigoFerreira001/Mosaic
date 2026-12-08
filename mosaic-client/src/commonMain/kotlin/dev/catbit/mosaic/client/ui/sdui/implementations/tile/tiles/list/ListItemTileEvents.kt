package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface ListItemTileEvents : TileEvent {
    data class OnCheckChanged(val isChecked: Boolean) : ListItemTileEvents
}
