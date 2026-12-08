package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.range_slider

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RangeSliderTileSchema

object RangeSliderTileDefinition : TileDefinition<RangeSliderTileSchema> {
    override val tileSchemaClass = RangeSliderTileSchema::class
    override val tileRenderer = RangeSliderTileRenderer
    override val tileHolderBuilder = RangeSliderTileHolderBuilder
}
