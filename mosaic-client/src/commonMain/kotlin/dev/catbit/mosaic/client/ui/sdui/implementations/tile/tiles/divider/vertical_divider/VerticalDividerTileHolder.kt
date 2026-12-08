package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.divider.vertical_divider

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.VerticalDividerTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class VerticalDividerTileHolder(
    override val id: String,
    override var tile: VerticalDividerTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<VerticalDividerTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )
}
