package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.date_range_picker

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DateRangePickerTileSchema

object DateRangePickerTileDefinition : TileDefinition<DateRangePickerTileSchema> {
    override val tileSchemaClass = DateRangePickerTileSchema::class
    override val tileRenderer = DateRangePickerTileRenderer
    override val tileHolderBuilder = DateRangePickerTileHolderBuilder
}
