package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.button_group

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonGroupTileSchema

object ButtonGroupTileHolderBuilder : TileHolderBuilder<ButtonGroupTileSchema, ButtonGroupTileHolder> {

    override fun BuilderScope.build(
        tileModel: ButtonGroupTileSchema
    ): ButtonGroupTileHolder = with(tileModel) {
        ButtonGroupTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
