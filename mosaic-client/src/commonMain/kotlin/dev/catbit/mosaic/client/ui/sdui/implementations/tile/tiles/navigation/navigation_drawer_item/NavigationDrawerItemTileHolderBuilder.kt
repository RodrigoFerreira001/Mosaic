package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.navigation_drawer_item

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationDrawerItemTileSchema

object NavigationDrawerItemTileHolderBuilder :
    TileHolderBuilder<NavigationDrawerItemTileSchema, NavigationDrawerItemTileHolder> {

    override fun BuilderScope.build(
        tileModel: NavigationDrawerItemTileSchema
    ): NavigationDrawerItemTileHolder = with(tileModel) {
        NavigationDrawerItemTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            badgeHolder = badge?.let { buildTileHolder(it) }
        )
    }
}
