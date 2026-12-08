package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.tri_state_checkbox

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TriStateCheckboxTileSchema

object TriStateCheckboxTileHolderBuilder : TileHolderBuilder<TriStateCheckboxTileSchema, TriStateCheckboxTileHolder> {

    override fun BuilderScope.build(
        tileModel: TriStateCheckboxTileSchema
    ): TriStateCheckboxTileHolder = with(tileModel) {
        TriStateCheckboxTileHolder(
            id = id,
            tile = this,
            events = events.buildEventHolders()
        )
    }
}
