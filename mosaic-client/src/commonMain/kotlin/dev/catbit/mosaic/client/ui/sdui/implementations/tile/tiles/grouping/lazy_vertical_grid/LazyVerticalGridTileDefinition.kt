package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_vertical_grid

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyVerticalGridTileSchema

object LazyVerticalGridTileDefinition : TileDefinition<LazyVerticalGridTileSchema> {
    override val tileSchemaClass = LazyVerticalGridTileSchema::class
    override val tileRenderer = LazyVerticalGridTileRenderer
    override val tileHolderBuilder = LazyVerticalGridTileHolderBuilder
}
