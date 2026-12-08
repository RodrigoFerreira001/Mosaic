package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.extended_fab

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ExtendedFloatingActionButtonTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class ExtendedFloatingActionButtonTileHolder(
    override val id: String,
    override var tile: ExtendedFloatingActionButtonTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<ExtendedFloatingActionButtonTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )
}
