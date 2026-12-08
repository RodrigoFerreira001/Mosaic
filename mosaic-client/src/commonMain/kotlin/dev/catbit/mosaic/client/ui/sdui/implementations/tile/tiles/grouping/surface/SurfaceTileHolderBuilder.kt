package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.surface

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SurfaceTileSchema

object SurfaceTileHolderBuilder : TileHolderBuilder<SurfaceTileSchema, SurfaceTileHolder> {

    override fun BuilderScope.build(
        tileModel: SurfaceTileSchema
    ) = with(tileModel) {
        SurfaceTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            tiles = tiles.buildTileHolders()
        )
    }
}
