package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.single_choice_segmented_button_row

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SingleChoiceSegmentedButtonRowTileSchema

object SingleChoiceSegmentedButtonRowTileDefinition : TileDefinition<SingleChoiceSegmentedButtonRowTileSchema> {
    override val tileSchemaClass = SingleChoiceSegmentedButtonRowTileSchema::class
    override val tileRenderer = SingleChoiceSegmentedButtonRowTileRenderer
    override val tileHolderBuilder = SingleChoiceSegmentedButtonRowTileHolderBuilder
}
