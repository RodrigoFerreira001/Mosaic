package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.docked_search_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface DockedSearchBarTileEvents : TileEvent {
    data object OnQueryCleared : DockedSearchBarTileEvents
    data class OnQueryChanged(val query: String) : DockedSearchBarTileEvents
    data class OnExpandedChanged(val expanded: Boolean) : DockedSearchBarTileEvents
}