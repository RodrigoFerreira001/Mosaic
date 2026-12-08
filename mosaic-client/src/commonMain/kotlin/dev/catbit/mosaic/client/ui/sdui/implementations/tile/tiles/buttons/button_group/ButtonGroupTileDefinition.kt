package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.button_group

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonGroupTileSchema

object ButtonGroupTileDefinition : TileDefinition<ButtonGroupTileSchema> {
    override val tileSchemaClass = ButtonGroupTileSchema::class
    override val tileRenderer = ButtonGroupTileRenderer
    override val tileHolderBuilder = ButtonGroupTileHolderBuilder
}
