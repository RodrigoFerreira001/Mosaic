package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class IconTileHolder(
    override val id: String,
    override var tile: IconTileSchema,
    override val events: MutableList<EventHolder<*>>,
    private val badge: TileHolder<*>? = null
) : TileHolder<IconTileSchema>() {

    override val tiles: MutableList<TileHolder<*>>? = badge?.let { mutableListOf(it) }

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() },
        badge = badge?.get()
    )
}
