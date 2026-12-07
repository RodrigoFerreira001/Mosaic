package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class IconTileHolder(
    override val id: String,
    override var tile: IconTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null,
    private val badge: TileHolder<*>? = null
) : TileHolder<IconTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() },
        badge = badge?.get()
    )

    override fun getTileHolder(
        tileId: String,
        includeEventsOnSearch: Boolean
    ): TileHolder<*>? = super.getTileHolder(tileId, includeEventsOnSearch)
        ?: badge?.getTileHolder(tileId, includeEventsOnSearch)
}
