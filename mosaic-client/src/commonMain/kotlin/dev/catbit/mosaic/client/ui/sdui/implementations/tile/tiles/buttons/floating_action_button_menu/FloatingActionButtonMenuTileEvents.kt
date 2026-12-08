package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.floating_action_button_menu

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface FloatingActionButtonMenuTileEvents : TileEvent {
    data class OnExpandedChanged(val expanded: Boolean) : FloatingActionButtonMenuTileEvents
}
