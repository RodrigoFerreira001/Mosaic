package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.split_button

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SplitButtonTileSchema

object SplitButtonTileDefinition : TileDefinition<SplitButtonTileSchema> {
    override val tileSchemaClass = SplitButtonTileSchema::class
    override val tileRenderer = SplitButtonTileRenderer
    override val tileHolderBuilder = SplitButtonTileHolderBuilder
}
