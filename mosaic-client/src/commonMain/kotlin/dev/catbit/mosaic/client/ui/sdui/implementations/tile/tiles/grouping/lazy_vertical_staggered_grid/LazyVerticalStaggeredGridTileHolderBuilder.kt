package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_vertical_staggered_grid

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyVerticalStaggeredGridTileSchema

object LazyVerticalStaggeredGridTileHolderBuilder : TileHolderBuilder<LazyVerticalStaggeredGridTileSchema, LazyVerticalStaggeredGridTileHolder> {

    override fun BuilderScope.build(
        tileModel: LazyVerticalStaggeredGridTileSchema
    ): LazyVerticalStaggeredGridTileHolder = with(tileModel) {
        LazyVerticalStaggeredGridTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            tiles = tiles.buildTileHolders()
        )
    }
}
