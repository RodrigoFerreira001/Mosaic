package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.short_navigation_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ShortNavigationBarTileSchema

object ShortNavigationBarTileHolderBuilder : TileHolderBuilder<ShortNavigationBarTileSchema, ShortNavigationBarTileHolder> {

    override fun BuilderScope.build(
        tileModel: ShortNavigationBarTileSchema
    ): ShortNavigationBarTileHolder = with(tileModel) {
        ShortNavigationBarTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
