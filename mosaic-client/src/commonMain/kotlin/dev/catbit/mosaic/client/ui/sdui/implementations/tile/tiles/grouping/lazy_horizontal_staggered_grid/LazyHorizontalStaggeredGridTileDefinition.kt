package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_horizontal_staggered_grid

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalStaggeredGridTileSchema

object LazyHorizontalStaggeredGridTileDefinition : TileDefinition<LazyHorizontalStaggeredGridTileSchema> {
    override val tileSchemaClass = LazyHorizontalStaggeredGridTileSchema::class
    override val tileRenderer = LazyHorizontalStaggeredGridTileRenderer
    override val tileHolderBuilder = LazyHorizontalStaggeredGridTileHolderBuilder
}
