package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_vertical_grid

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyVerticalGridTileSchema

object LazyVerticalGridTileHolderBuilder : TileHolderBuilder<LazyVerticalGridTileSchema, LazyVerticalGridTileHolder> {

    override fun BuilderScope.build(
        tileModel: LazyVerticalGridTileSchema
    ): LazyVerticalGridTileHolder = with(tileModel) {
        LazyVerticalGridTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            tiles = tiles.buildTileHolders()
        )
    }
}
