package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.wide_navigation_rail

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface WideNavigationRailTileEvents : TileEvent {
    data class OnItemClicked(val itemId: String) : WideNavigationRailTileEvents
}
