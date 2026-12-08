package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.circular_wavy_progress_indicator

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularWavyProgressIndicatorTileSchema

object CircularWavyProgressIndicatorTileHolderBuilder : TileHolderBuilder<CircularWavyProgressIndicatorTileSchema, CircularWavyProgressIndicatorTileHolder> {

    override fun BuilderScope.build(
        tileModel: CircularWavyProgressIndicatorTileSchema
    ): CircularWavyProgressIndicatorTileHolder = with(tileModel) {
        CircularWavyProgressIndicatorTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
