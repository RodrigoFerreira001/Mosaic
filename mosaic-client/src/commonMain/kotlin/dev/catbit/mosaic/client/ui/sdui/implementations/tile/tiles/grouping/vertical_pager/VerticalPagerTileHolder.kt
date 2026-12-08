package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.vertical_pager

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.VerticalPagerTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class VerticalPagerTileHolder(
    override val id: String,
    override var tile: VerticalPagerTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>
) : TileHolder<VerticalPagerTileSchema>() {

    override fun getTileSchema() = tile.copy(
        tiles = tiles.immutableMapTo { it.get() },
        events = events.immutableMapTo { it.get() }
    )
}
