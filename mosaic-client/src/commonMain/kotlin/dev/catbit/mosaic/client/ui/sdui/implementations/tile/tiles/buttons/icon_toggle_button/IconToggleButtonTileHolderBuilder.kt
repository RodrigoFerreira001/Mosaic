package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_toggle_button

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconToggleButtonTileSchema

object IconToggleButtonTileHolderBuilder : TileHolderBuilder<IconToggleButtonTileSchema, IconToggleButtonTileHolder> {

    override fun BuilderScope.build(
        tileModel: IconToggleButtonTileSchema
    ): IconToggleButtonTileHolder = with(tileModel) {
        IconToggleButtonTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
