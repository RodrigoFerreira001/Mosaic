package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.multi_choice_segmented_button_row

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.MultiChoiceSegmentedButtonRowTileSchema

object MultiChoiceSegmentedButtonRowTileHolderBuilder : TileHolderBuilder<MultiChoiceSegmentedButtonRowTileSchema, MultiChoiceSegmentedButtonRowTileHolder> {

    override fun BuilderScope.build(
        tileModel: MultiChoiceSegmentedButtonRowTileSchema
    ): MultiChoiceSegmentedButtonRowTileHolder = with(tileModel) {
        MultiChoiceSegmentedButtonRowTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
