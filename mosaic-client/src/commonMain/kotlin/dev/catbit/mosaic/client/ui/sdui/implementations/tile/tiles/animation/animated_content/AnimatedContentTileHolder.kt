package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_content

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedContentTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class AnimatedContentTileHolder(
    override val id: String,
    override var tile: AnimatedContentTileSchema,
    override val events: MutableList<EventHolder<*>>,
    private val entries: List<Entry>
) : TileHolder<AnimatedContentTileSchema>() {

    class Entry(val key: String, val tiles: List<TileHolder<*>>)

    override val tiles: MutableList<TileHolder<*>> = entries.flatMap { it.tiles }.toMutableList()

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() },
        contents = entries.immutableMapTo { entry ->
            AnimatedContentTileSchema.Entry(key = entry.key, tiles = entry.tiles.immutableMapTo { it.get() })
        }
    )
}
