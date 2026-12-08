package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.docked_search_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.DockedSearchBarTileSchema

object DockedSearchBarTileHolderBuilder : TileHolderBuilder<DockedSearchBarTileSchema, DockedSearchBarTileHolder> {

    override fun BuilderScope.build(
        tileModel: DockedSearchBarTileSchema
    ): DockedSearchBarTileHolder = with(tileModel) {
        DockedSearchBarTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            leadingIconHolder = leadingIcon?.let { buildTileHolder(it) },
            trailingIconHolder = trailingIcon?.let { buildTileHolder(it) },
            suggestionHolders = suggestions?.buildTileHolders()
        )
    }
}
