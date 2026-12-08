package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.extended_fab

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ExtendedFloatingActionButtonTileSchema

object ExtendedFloatingActionButtonTileHolderBuilder : TileHolderBuilder<ExtendedFloatingActionButtonTileSchema, ExtendedFloatingActionButtonTileHolder> {

    override fun BuilderScope.build(
        tileModel: ExtendedFloatingActionButtonTileSchema
    ): ExtendedFloatingActionButtonTileHolder = with(tileModel) {
        ExtendedFloatingActionButtonTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
