package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.surface

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface SurfaceTileEvents : TileEvent {
    data class OnCheckChanged(val isChecked: Boolean) : SurfaceTileEvents
}
