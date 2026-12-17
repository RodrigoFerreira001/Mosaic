package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_transform

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedTransformTileSchema

object AnimatedTransformTileHolderBuilder : TileHolderBuilder<AnimatedTransformTileSchema, AnimatedTransformTileHolder> {

    override fun BuilderScope.build(
        tileModel: AnimatedTransformTileSchema
    ) = with(tileModel) {
        AnimatedTransformTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            tiles = tiles.buildTileHolders()
        )
    }
}
