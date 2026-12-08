package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.circular_wavy_progress_indicator

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularWavyProgressIndicatorTileSchema

object CircularWavyProgressIndicatorTileDefinition : TileDefinition<CircularWavyProgressIndicatorTileSchema> {
    override val tileSchemaClass = CircularWavyProgressIndicatorTileSchema::class
    override val tileRenderer = CircularWavyProgressIndicatorTileRenderer
    override val tileHolderBuilder = CircularWavyProgressIndicatorTileHolderBuilder
}
