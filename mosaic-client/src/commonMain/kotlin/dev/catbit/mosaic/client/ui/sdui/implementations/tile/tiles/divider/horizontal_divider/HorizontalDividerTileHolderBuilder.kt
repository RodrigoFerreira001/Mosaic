package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.divider.horizontal_divider

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema

object HorizontalDividerTileHolderBuilder : TileHolderBuilder<HorizontalDividerTileSchema, HorizontalDividerTileHolder> {

    override fun BuilderScope.build(
        tileModel: HorizontalDividerTileSchema
    ) = with(tileModel) {
        HorizontalDividerTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
