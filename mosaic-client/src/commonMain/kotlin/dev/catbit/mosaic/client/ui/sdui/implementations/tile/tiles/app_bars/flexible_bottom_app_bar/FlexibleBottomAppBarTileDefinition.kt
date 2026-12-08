package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.flexible_bottom_app_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.FlexibleBottomAppBarTileSchema

object FlexibleBottomAppBarTileDefinition : TileDefinition<FlexibleBottomAppBarTileSchema> {
    override val tileSchemaClass = FlexibleBottomAppBarTileSchema::class
    override val tileRenderer = FlexibleBottomAppBarTileRenderer
    override val tileHolderBuilder = FlexibleBottomAppBarTileHolderBuilder
}
