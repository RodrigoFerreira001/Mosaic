package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.list_item

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.ListItemTileSchema

object ListItemTileDefinition : TileDefinition<ListItemTileSchema> {
    override val tileSchemaClass = ListItemTileSchema::class
    override val tileRenderer = ListItemTileRenderer
    override val tileHolderBuilder = ListItemTileHolderBuilder
}
