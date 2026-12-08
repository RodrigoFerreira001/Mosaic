package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.slider

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.SliderTileSchema

object SliderTileHolderBuilder : TileHolderBuilder<SliderTileSchema, SliderTileHolder> {

    override fun BuilderScope.build(
        tileModel: SliderTileSchema
    ): SliderTileHolder = with(tileModel) {
        SliderTileHolder(
            id = id,
            tile = this,
            events = events.buildEventHolders()
        )
    }
}
