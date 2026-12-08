package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.divider.vertical_divider

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.VerticalDividerTileSchema

object VerticalDividerTileHolderBuilder : TileHolderBuilder<VerticalDividerTileSchema, VerticalDividerTileHolder> {

    override fun BuilderScope.build(
        tileModel: VerticalDividerTileSchema
    ) = with(tileModel) {
        VerticalDividerTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
