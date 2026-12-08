package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.vertical_pager

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.VerticalPagerTileSchema

object VerticalPagerTileDefinition : TileDefinition<VerticalPagerTileSchema> {
    override val tileSchemaClass = VerticalPagerTileSchema::class
    override val tileRenderer = VerticalPagerTileRenderer
    override val tileHolderBuilder = VerticalPagerTileHolderBuilder
}
