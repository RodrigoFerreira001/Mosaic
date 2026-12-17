package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_visibility

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedVisibilityTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class AnimatedVisibilityTileHolder(
    override val id: String,
    override var tile: AnimatedVisibilityTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>
) : TileHolder<AnimatedVisibilityTileSchema>() {

    override fun getTileSchema() = tile.copy(
        tiles = tiles.immutableMapTo { it.get() },
        events = events.immutableMapTo { it.get() }
    )
}
