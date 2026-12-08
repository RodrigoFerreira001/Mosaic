package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.surface

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SurfaceTileSchema

object SurfaceTileDefinition : TileDefinition<SurfaceTileSchema> {
    override val tileSchemaClass = SurfaceTileSchema::class
    override val tileRenderer = SurfaceTileRenderer
    override val tileHolderBuilder = SurfaceTileHolderBuilder
}
