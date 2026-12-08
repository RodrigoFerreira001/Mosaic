package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.expanded_full_screen_search_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface ExpandedFullScreenSearchBarTileEvents : TileEvent {
    data object OnQueryCleared : ExpandedFullScreenSearchBarTileEvents
    data class OnQueryChanged(val query: String) : ExpandedFullScreenSearchBarTileEvents
    data class OnExpandedChanged(val expanded: Boolean) : ExpandedFullScreenSearchBarTileEvents
}