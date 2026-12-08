package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.slider

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface SliderTileEvents : TileEvent {
    data class OnValueChanged(val value: Float) : SliderTileEvents
}
