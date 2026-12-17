package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_content

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedContentTileSchema

object AnimatedContentTileHolderBuilder : TileHolderBuilder<AnimatedContentTileSchema, AnimatedContentTileHolder> {

    override fun BuilderScope.build(
        tileModel: AnimatedContentTileSchema
    ) = with(tileModel) {
        AnimatedContentTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            entries = contents.map { entry ->
                AnimatedContentTileHolder.Entry(key = entry.key, tiles = entry.tiles.buildTileHolders())
            }
        )
    }
}
