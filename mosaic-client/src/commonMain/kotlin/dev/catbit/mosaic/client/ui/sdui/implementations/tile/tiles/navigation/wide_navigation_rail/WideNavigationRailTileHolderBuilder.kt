package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.wide_navigation_rail

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.WideNavigationRailTileSchema

object WideNavigationRailTileHolderBuilder :
    TileHolderBuilder<WideNavigationRailTileSchema, WideNavigationRailTileHolder> {

    override fun BuilderScope.build(
        tileModel: WideNavigationRailTileSchema
    ): WideNavigationRailTileHolder = with(tileModel) {
        WideNavigationRailTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            header = header?.let { buildTileHolder(it) }
        )
    }
}
