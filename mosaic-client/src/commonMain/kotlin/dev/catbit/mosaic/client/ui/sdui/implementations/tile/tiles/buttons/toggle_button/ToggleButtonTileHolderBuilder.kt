package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.toggle_button

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ToggleButtonTileSchema

object ToggleButtonTileHolderBuilder : TileHolderBuilder<ToggleButtonTileSchema, ToggleButtonTileHolder> {

    override fun BuilderScope.build(
        tileModel: ToggleButtonTileSchema
    ): ToggleButtonTileHolder = with(tileModel) {
        ToggleButtonTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
