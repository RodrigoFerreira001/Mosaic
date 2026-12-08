package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.range_slider

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface RangeSliderTileEvents : TileEvent {
    data class OnValueChanged(val start: Float, val end: Float) : RangeSliderTileEvents
}
