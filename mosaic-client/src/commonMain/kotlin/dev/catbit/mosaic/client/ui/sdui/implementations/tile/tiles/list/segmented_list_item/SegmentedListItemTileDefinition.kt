package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.segmented_list_item

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.SegmentedListItemTileSchema

object SegmentedListItemTileDefinition : TileDefinition<SegmentedListItemTileSchema> {
    override val tileSchemaClass = SegmentedListItemTileSchema::class
    override val tileRenderer = SegmentedListItemTileRenderer
    override val tileHolderBuilder = SegmentedListItemTileHolderBuilder
}
