package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.wide_navigation_rail

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.WideNavigationRailTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class WideNavigationRailTileHolder(
    override val id: String,
    override var tile: WideNavigationRailTileSchema,
    override val events: MutableList<EventHolder<*>>,
    private val header: TileHolder<*>?
) : TileHolder<WideNavigationRailTileSchema>() {

    override val tiles: MutableList<TileHolder<*>> = listOfNotNull(header).toMutableList()

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() },
        header = header?.get()
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is WideNavigationRailTileEvents.OnItemClicked -> {
                tile = tile.copy(selectedItemId = event.itemId)
            }
        }
    }
}
