package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_transform

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedTransformTileSchema

object AnimatedTransformTileDefinition : TileDefinition<AnimatedTransformTileSchema> {
    override val tileSchemaClass = AnimatedTransformTileSchema::class
    override val tileRenderer = AnimatedTransformTileRenderer
    override val tileHolderBuilder = AnimatedTransformTileHolderBuilder
}
