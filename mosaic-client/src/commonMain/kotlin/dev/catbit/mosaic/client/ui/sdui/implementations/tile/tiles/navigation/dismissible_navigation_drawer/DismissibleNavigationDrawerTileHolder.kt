package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.dismissible_navigation_drawer

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.DismissibleNavigationDrawerTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class DismissibleNavigationDrawerTileHolder(
    override val id: String,
    override var tile: DismissibleNavigationDrawerTileSchema,
    override val events: MutableList<EventHolder<*>>,
    private val drawerContentHolders: MutableList<TileHolder<*>>,
    private val contentHolders: MutableList<TileHolder<*>>
) : TileHolder<DismissibleNavigationDrawerTileSchema>() {

    override val tiles: MutableList<TileHolder<*>> =
        (drawerContentHolders + contentHolders).toMutableList()

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() },
        drawerContent = drawerContentHolders.immutableMapTo { it.get() },
        content = contentHolders.immutableMapTo { it.get() }
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is DismissibleNavigationDrawerTileEvents.OnOpenedChanged -> {
                tile = tile.copy(opened = event.opened)
            }
        }
    }
}
