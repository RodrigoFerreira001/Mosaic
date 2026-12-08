package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.time_input

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface TimeInputTileEvents : TileEvent {
    data class OnTimeChanged(val time: String) : TimeInputTileEvents
}
