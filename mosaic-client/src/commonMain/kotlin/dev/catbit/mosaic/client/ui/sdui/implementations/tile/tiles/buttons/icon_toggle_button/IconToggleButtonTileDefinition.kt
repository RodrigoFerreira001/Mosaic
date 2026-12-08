package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_toggle_button

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconToggleButtonTileSchema

object IconToggleButtonTileDefinition : TileDefinition<IconToggleButtonTileSchema> {
    override val tileSchemaClass = IconToggleButtonTileSchema::class
    override val tileRenderer = IconToggleButtonTileRenderer
    override val tileHolderBuilder = IconToggleButtonTileHolderBuilder
}
