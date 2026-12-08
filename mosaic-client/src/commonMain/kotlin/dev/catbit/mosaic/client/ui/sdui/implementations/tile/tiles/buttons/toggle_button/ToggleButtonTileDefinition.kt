package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.toggle_button

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ToggleButtonTileSchema

object ToggleButtonTileDefinition : TileDefinition<ToggleButtonTileSchema> {
    override val tileSchemaClass = ToggleButtonTileSchema::class
    override val tileRenderer = ToggleButtonTileRenderer
    override val tileHolderBuilder = ToggleButtonTileHolderBuilder
}
