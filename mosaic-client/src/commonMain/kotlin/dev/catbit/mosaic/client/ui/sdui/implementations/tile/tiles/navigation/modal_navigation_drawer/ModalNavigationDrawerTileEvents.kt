package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.modal_navigation_drawer

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface ModalNavigationDrawerTileEvents : TileEvent {
    data class OnOpenedChanged(val opened: Boolean) : ModalNavigationDrawerTileEvents
}
