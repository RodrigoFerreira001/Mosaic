package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.loading_indicator

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LoadingIndicatorTileSchema

object LoadingIndicatorTileHolderBuilder : TileHolderBuilder<LoadingIndicatorTileSchema, LoadingIndicatorTileHolder> {

    override fun BuilderScope.build(
        tileModel: LoadingIndicatorTileSchema
    ): LoadingIndicatorTileHolder = with(tileModel) {
        LoadingIndicatorTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
