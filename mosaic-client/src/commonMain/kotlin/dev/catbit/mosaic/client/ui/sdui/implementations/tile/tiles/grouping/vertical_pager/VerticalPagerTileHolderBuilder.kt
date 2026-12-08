package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.vertical_pager

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.VerticalPagerTileSchema

object VerticalPagerTileHolderBuilder : TileHolderBuilder<VerticalPagerTileSchema, VerticalPagerTileHolder> {

    override fun BuilderScope.build(
        tileModel: VerticalPagerTileSchema
    ) = with(tileModel) {
        VerticalPagerTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            tiles = tiles.buildTileHolders()
        )
    }
}
