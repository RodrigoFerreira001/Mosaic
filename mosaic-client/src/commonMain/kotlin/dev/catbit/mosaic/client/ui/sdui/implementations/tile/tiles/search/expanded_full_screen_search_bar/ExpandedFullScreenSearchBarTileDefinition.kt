package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.expanded_full_screen_search_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.ExpandedFullScreenSearchBarTileSchema

object ExpandedFullScreenSearchBarTileDefinition : TileDefinition<ExpandedFullScreenSearchBarTileSchema> {
    override val tileSchemaClass = ExpandedFullScreenSearchBarTileSchema::class
    override val tileRenderer = ExpandedFullScreenSearchBarTileRenderer
    override val tileHolderBuilder = ExpandedFullScreenSearchBarTileHolderBuilder
}
