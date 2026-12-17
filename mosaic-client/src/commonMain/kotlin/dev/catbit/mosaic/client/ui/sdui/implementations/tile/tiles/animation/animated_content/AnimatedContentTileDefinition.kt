package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_content

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedContentTileSchema

object AnimatedContentTileDefinition : TileDefinition<AnimatedContentTileSchema> {
    override val tileSchemaClass = AnimatedContentTileSchema::class
    override val tileRenderer = AnimatedContentTileRenderer
    override val tileHolderBuilder = AnimatedContentTileHolderBuilder
}
