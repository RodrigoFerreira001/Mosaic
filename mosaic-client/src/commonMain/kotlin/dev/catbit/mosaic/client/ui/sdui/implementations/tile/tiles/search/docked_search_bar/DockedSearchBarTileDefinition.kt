package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.docked_search_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.DockedSearchBarTileSchema

object DockedSearchBarTileDefinition : TileDefinition<DockedSearchBarTileSchema> {
    override val tileSchemaClass = DockedSearchBarTileSchema::class
    override val tileRenderer = DockedSearchBarTileRenderer
    override val tileHolderBuilder = DockedSearchBarTileHolderBuilder
}
