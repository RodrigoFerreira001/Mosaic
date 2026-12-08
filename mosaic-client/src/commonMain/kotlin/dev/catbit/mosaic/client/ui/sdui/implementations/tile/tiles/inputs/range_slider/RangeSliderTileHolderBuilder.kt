package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.range_slider

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RangeSliderTileSchema

object RangeSliderTileHolderBuilder : TileHolderBuilder<RangeSliderTileSchema, RangeSliderTileHolder> {

    override fun BuilderScope.build(
        tileModel: RangeSliderTileSchema
    ): RangeSliderTileHolder = with(tileModel) {
        RangeSliderTileHolder(
            id = id,
            tile = this,
            events = events.buildEventHolders()
        )
    }
}
