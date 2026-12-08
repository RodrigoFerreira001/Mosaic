package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.dismissible_navigation_drawer

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.DismissibleNavigationDrawerTileSchema

object DismissibleNavigationDrawerTileHolderBuilder : TileHolderBuilder<DismissibleNavigationDrawerTileSchema, DismissibleNavigationDrawerTileHolder> {

    override fun BuilderScope.build(
        tileModel: DismissibleNavigationDrawerTileSchema
    ): DismissibleNavigationDrawerTileHolder = with(tileModel) {
        DismissibleNavigationDrawerTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            drawerContentHolders = drawerContent.buildTileHolders(),
            contentHolders = content.buildTileHolders()
        )
    }
}
