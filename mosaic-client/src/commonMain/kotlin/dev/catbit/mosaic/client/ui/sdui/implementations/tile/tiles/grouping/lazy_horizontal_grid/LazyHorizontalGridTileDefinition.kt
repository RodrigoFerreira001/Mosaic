package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_horizontal_grid

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalGridTileSchema

object LazyHorizontalGridTileDefinition : TileDefinition<LazyHorizontalGridTileSchema> {
    override val tileSchemaClass = LazyHorizontalGridTileSchema::class
    override val tileRenderer = LazyHorizontalGridTileRenderer
    override val tileHolderBuilder = LazyHorizontalGridTileHolderBuilder
}
