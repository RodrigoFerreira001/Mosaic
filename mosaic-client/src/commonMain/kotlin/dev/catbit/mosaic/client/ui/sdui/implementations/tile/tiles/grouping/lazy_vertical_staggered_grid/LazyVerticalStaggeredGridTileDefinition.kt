package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_vertical_staggered_grid

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyVerticalStaggeredGridTileSchema

object LazyVerticalStaggeredGridTileDefinition : TileDefinition<LazyVerticalStaggeredGridTileSchema> {
    override val tileSchemaClass = LazyVerticalStaggeredGridTileSchema::class
    override val tileRenderer = LazyVerticalStaggeredGridTileRenderer
    override val tileHolderBuilder = LazyVerticalStaggeredGridTileHolderBuilder
}
