package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.linear_wavy_progress_indicator

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearWavyProgressIndicatorTileSchema

object LinearWavyProgressIndicatorTileHolderBuilder : TileHolderBuilder<LinearWavyProgressIndicatorTileSchema, LinearWavyProgressIndicatorTileHolder> {

    override fun BuilderScope.build(
        tileModel: LinearWavyProgressIndicatorTileSchema
    ): LinearWavyProgressIndicatorTileHolder = with(tileModel) {
        LinearWavyProgressIndicatorTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
