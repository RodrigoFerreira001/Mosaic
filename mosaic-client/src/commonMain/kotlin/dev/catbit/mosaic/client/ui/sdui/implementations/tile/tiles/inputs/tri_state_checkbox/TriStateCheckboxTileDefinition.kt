package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.tri_state_checkbox

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TriStateCheckboxTileSchema

object TriStateCheckboxTileDefinition : TileDefinition<TriStateCheckboxTileSchema> {
    override val tileSchemaClass = TriStateCheckboxTileSchema::class
    override val tileRenderer = TriStateCheckboxTileRenderer
    override val tileHolderBuilder = TriStateCheckboxTileHolderBuilder
}
