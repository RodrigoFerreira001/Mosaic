package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.divider.vertical_divider

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.VerticalDividerTileSchema

object VerticalDividerTileDefinition : TileDefinition<VerticalDividerTileSchema> {
    override val tileSchemaClass = VerticalDividerTileSchema::class
    override val tileRenderer = VerticalDividerTileRenderer
    override val tileHolderBuilder = VerticalDividerTileHolderBuilder
}
