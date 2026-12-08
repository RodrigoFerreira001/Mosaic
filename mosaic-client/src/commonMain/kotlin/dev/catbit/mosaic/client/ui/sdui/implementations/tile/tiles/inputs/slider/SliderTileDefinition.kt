package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.slider

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.SliderTileSchema

object SliderTileDefinition : TileDefinition<SliderTileSchema> {
    override val tileSchemaClass = SliderTileSchema::class
    override val tileRenderer = SliderTileRenderer
    override val tileHolderBuilder = SliderTileHolderBuilder
}
