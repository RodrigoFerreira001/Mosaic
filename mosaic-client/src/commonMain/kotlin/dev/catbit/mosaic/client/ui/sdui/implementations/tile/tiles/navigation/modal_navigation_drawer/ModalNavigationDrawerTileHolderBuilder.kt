package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.modal_navigation_drawer

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ModalNavigationDrawerTileSchema

object ModalNavigationDrawerTileHolderBuilder : TileHolderBuilder<ModalNavigationDrawerTileSchema, ModalNavigationDrawerTileHolder> {

    override fun BuilderScope.build(
        tileModel: ModalNavigationDrawerTileSchema
    ): ModalNavigationDrawerTileHolder = with(tileModel) {
        ModalNavigationDrawerTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            drawerContentHolders = drawerContent.buildTileHolders(),
            contentHolders = content.buildTileHolders()
        )
    }
}
