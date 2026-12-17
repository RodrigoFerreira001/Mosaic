package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_visibility

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedVisibilityTileSchema

object AnimatedVisibilityTileHolderBuilder : TileHolderBuilder<AnimatedVisibilityTileSchema, AnimatedVisibilityTileHolder> {

    override fun BuilderScope.build(
        tileModel: AnimatedVisibilityTileSchema
    ) = with(tileModel) {
        AnimatedVisibilityTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            tiles = tiles.buildTileHolders()
        )
    }
}
