package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.date_range_picker

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface DateRangePickerTileEvents : TileEvent {
    data class OnRangeChanged(val startDate: String?, val endDate: String?) : DateRangePickerTileEvents
}
