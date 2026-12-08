package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.floating_action_button_menu

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class FloatingActionButtonMenuTileHolder(
    override val id: String,
    override var tile: FloatingActionButtonMenuTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<FloatingActionButtonMenuTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is FloatingActionButtonMenuTileEvents.OnExpandedChanged -> {
                tile = tile.copy(expanded = event.expanded)
            }
        }
    }
}
