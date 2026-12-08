package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.contained_loading_indicator

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.ContainedLoadingIndicatorTileSchema

object ContainedLoadingIndicatorTileDefinition : TileDefinition<ContainedLoadingIndicatorTileSchema> {
    override val tileSchemaClass = ContainedLoadingIndicatorTileSchema::class
    override val tileRenderer = ContainedLoadingIndicatorTileRenderer
    override val tileHolderBuilder = ContainedLoadingIndicatorTileHolderBuilder
}
