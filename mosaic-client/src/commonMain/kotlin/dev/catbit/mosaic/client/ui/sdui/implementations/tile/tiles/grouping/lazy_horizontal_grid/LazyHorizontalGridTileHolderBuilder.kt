package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_horizontal_grid

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalGridTileSchema

object LazyHorizontalGridTileHolderBuilder : TileHolderBuilder<LazyHorizontalGridTileSchema, LazyHorizontalGridTileHolder> {

    override fun BuilderScope.build(
        tileModel: LazyHorizontalGridTileSchema
    ): LazyHorizontalGridTileHolder = with(tileModel) {
        LazyHorizontalGridTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            tiles = tiles.buildTileHolders()
        )
    }
}
