package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.time_input

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimeInputTileSchema

object TimeInputTileHolderBuilder : TileHolderBuilder<TimeInputTileSchema, TimeInputTileHolder> {

    override fun BuilderScope.build(
        tileModel: TimeInputTileSchema
    ): TimeInputTileHolder = with(tileModel) {
        TimeInputTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
