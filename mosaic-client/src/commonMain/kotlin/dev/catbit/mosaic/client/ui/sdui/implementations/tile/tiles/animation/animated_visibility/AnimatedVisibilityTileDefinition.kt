package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_visibility

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedVisibilityTileSchema

object AnimatedVisibilityTileDefinition : TileDefinition<AnimatedVisibilityTileSchema> {
    override val tileSchemaClass = AnimatedVisibilityTileSchema::class
    override val tileRenderer = AnimatedVisibilityTileRenderer
    override val tileHolderBuilder = AnimatedVisibilityTileHolderBuilder
}
