package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.date_range_picker

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DateRangePickerTileSchema

object DateRangePickerTileHolderBuilder : TileHolderBuilder<DateRangePickerTileSchema, DateRangePickerTileHolder> {

    override fun BuilderScope.build(
        tileModel: DateRangePickerTileSchema
    ): DateRangePickerTileHolder = with(tileModel) {
        DateRangePickerTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
