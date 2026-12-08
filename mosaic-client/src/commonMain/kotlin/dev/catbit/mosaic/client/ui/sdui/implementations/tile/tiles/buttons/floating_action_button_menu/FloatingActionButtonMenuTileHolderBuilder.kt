package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.floating_action_button_menu

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema

object FloatingActionButtonMenuTileHolderBuilder : TileHolderBuilder<FloatingActionButtonMenuTileSchema, FloatingActionButtonMenuTileHolder> {

    override fun BuilderScope.build(
        tileModel: FloatingActionButtonMenuTileSchema
    ): FloatingActionButtonMenuTileHolder = with(tileModel) {
        FloatingActionButtonMenuTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
