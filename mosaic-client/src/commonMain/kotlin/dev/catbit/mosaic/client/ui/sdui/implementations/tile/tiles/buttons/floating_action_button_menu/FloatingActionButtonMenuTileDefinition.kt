package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.floating_action_button_menu

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema

object FloatingActionButtonMenuTileDefinition : TileDefinition<FloatingActionButtonMenuTileSchema> {
    override val tileSchemaClass = FloatingActionButtonMenuTileSchema::class
    override val tileRenderer = FloatingActionButtonMenuTileRenderer
    override val tileHolderBuilder = FloatingActionButtonMenuTileHolderBuilder
}
