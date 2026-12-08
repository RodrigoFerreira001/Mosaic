package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.linear_wavy_progress_indicator

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearWavyProgressIndicatorTileSchema

object LinearWavyProgressIndicatorTileDefinition : TileDefinition<LinearWavyProgressIndicatorTileSchema> {
    override val tileSchemaClass = LinearWavyProgressIndicatorTileSchema::class
    override val tileRenderer = LinearWavyProgressIndicatorTileRenderer
    override val tileHolderBuilder = LinearWavyProgressIndicatorTileHolderBuilder
}
