package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.time_input

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimeInputTileSchema

object TimeInputTileDefinition : TileDefinition<TimeInputTileSchema> {
    override val tileSchemaClass = TimeInputTileSchema::class
    override val tileRenderer = TimeInputTileRenderer
    override val tileHolderBuilder = TimeInputTileHolderBuilder
}
