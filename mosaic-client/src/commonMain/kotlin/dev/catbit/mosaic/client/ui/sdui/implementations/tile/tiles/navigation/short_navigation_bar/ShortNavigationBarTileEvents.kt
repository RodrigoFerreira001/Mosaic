package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.short_navigation_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface ShortNavigationBarTileEvents : TileEvent {
    data class OnItemClicked(val itemId: String) : ShortNavigationBarTileEvents
}
