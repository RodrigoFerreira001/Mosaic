package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.expanded_full_screen_search_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.ExpandedFullScreenSearchBarTileSchema

object ExpandedFullScreenSearchBarTileHolderBuilder : TileHolderBuilder<ExpandedFullScreenSearchBarTileSchema, ExpandedFullScreenSearchBarTileHolder> {

    override fun BuilderScope.build(
        tileModel: ExpandedFullScreenSearchBarTileSchema
    ): ExpandedFullScreenSearchBarTileHolder = with(tileModel) {
        ExpandedFullScreenSearchBarTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            leadingIconHolder = leadingIcon?.let { buildTileHolder(it) },
            trailingIconHolder = trailingIcon?.let { buildTileHolder(it) },
            suggestionHolders = suggestions?.buildTileHolders()
        )
    }
}
