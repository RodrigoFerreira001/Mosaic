package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.single_choice_segmented_button_row

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SingleChoiceSegmentedButtonRowTileSchema

object SingleChoiceSegmentedButtonRowTileHolderBuilder : TileHolderBuilder<SingleChoiceSegmentedButtonRowTileSchema, SingleChoiceSegmentedButtonRowTileHolder> {

    override fun BuilderScope.build(
        tileModel: SingleChoiceSegmentedButtonRowTileSchema
    ): SingleChoiceSegmentedButtonRowTileHolder = with(tileModel) {
        SingleChoiceSegmentedButtonRowTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders()
        )
    }
}
