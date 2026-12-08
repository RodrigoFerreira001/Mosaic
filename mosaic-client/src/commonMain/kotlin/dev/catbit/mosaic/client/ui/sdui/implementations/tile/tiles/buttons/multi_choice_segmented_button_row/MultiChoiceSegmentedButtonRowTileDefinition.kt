package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.multi_choice_segmented_button_row

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.MultiChoiceSegmentedButtonRowTileSchema

object MultiChoiceSegmentedButtonRowTileDefinition : TileDefinition<MultiChoiceSegmentedButtonRowTileSchema> {
    override val tileSchemaClass = MultiChoiceSegmentedButtonRowTileSchema::class
    override val tileRenderer = MultiChoiceSegmentedButtonRowTileRenderer
    override val tileHolderBuilder = MultiChoiceSegmentedButtonRowTileHolderBuilder
}
