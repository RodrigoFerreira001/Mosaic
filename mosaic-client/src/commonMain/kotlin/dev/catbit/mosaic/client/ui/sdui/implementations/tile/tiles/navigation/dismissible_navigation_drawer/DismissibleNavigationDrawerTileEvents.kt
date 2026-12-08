package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.dismissible_navigation_drawer

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface DismissibleNavigationDrawerTileEvents : TileEvent {
    data class OnOpenedChanged(val opened: Boolean) : DismissibleNavigationDrawerTileEvents
}
