package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.loading_indicator

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LoadingIndicatorTileSchema

object LoadingIndicatorTileDefinition : TileDefinition<LoadingIndicatorTileSchema> {
    override val tileSchemaClass = LoadingIndicatorTileSchema::class
    override val tileRenderer = LoadingIndicatorTileRenderer
    override val tileHolderBuilder = LoadingIndicatorTileHolderBuilder
}
