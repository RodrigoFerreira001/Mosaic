package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_horizontal_staggered_grid

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalStaggeredGridTileSchema

object LazyHorizontalStaggeredGridTileHolderBuilder : TileHolderBuilder<LazyHorizontalStaggeredGridTileSchema, LazyHorizontalStaggeredGridTileHolder> {

    override fun BuilderScope.build(
        tileModel: LazyHorizontalStaggeredGridTileSchema
    ): LazyHorizontalStaggeredGridTileHolder = with(tileModel) {
        LazyHorizontalStaggeredGridTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            tiles = tiles.buildTileHolders()
        )
    }
}
