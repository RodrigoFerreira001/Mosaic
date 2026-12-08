package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.flexible_bottom_app_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.FlexibleBottomAppBarTileSchema

object FlexibleBottomAppBarTileHolderBuilder :
    TileHolderBuilder<FlexibleBottomAppBarTileSchema, FlexibleBottomAppBarTileHolder> {

    override fun BuilderScope.build(
        tileModel: FlexibleBottomAppBarTileSchema
    ): FlexibleBottomAppBarTileHolder = with(tileModel) {
        FlexibleBottomAppBarTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            tiles = content.buildTileHolders()
        )
    }
}
