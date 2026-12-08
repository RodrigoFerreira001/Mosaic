package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.permanent_navigation_drawer

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.PermanentNavigationDrawerTileSchema

object PermanentNavigationDrawerTileHolderBuilder : TileHolderBuilder<PermanentNavigationDrawerTileSchema, PermanentNavigationDrawerTileHolder> {

    override fun BuilderScope.build(
        tileModel: PermanentNavigationDrawerTileSchema
    ): PermanentNavigationDrawerTileHolder = with(tileModel) {
        PermanentNavigationDrawerTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            drawerContentHolders = drawerContent.buildTileHolders(),
            contentHolders = content.buildTileHolders()
        )
    }
}
