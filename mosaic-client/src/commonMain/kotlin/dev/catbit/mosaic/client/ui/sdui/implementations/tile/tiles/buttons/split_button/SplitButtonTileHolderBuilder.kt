package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.split_button

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SplitButtonTileSchema

object SplitButtonTileHolderBuilder : TileHolderBuilder<SplitButtonTileSchema, SplitButtonTileHolder> {

    override fun BuilderScope.build(
        tileModel: SplitButtonTileSchema
    ): SplitButtonTileHolder = with(tileModel) {
        SplitButtonTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
