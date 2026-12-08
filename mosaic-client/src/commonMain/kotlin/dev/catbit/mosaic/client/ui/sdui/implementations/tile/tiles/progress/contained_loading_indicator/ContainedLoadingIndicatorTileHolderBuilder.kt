package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.contained_loading_indicator

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.ContainedLoadingIndicatorTileSchema

object ContainedLoadingIndicatorTileHolderBuilder : TileHolderBuilder<ContainedLoadingIndicatorTileSchema, ContainedLoadingIndicatorTileHolder> {

    override fun BuilderScope.build(
        tileModel: ContainedLoadingIndicatorTileSchema
    ): ContainedLoadingIndicatorTileHolder = with(tileModel) {
        ContainedLoadingIndicatorTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
