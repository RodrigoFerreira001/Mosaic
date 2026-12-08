package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.divider.horizontal_divider

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema

object HorizontalDividerTileDefinition : TileDefinition<HorizontalDividerTileSchema> {
    override val tileSchemaClass = HorizontalDividerTileSchema::class
    override val tileRenderer = HorizontalDividerTileRenderer
    override val tileHolderBuilder = HorizontalDividerTileHolderBuilder
}
