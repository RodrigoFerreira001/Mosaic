package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.navigation_drawer_item

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationDrawerItemTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class NavigationDrawerItemTileHolder(
    override val id: String,
    override var tile: NavigationDrawerItemTileSchema,
    override val events: MutableList<EventHolder<*>>,
    private val badgeHolder: TileHolder<*>?
) : TileHolder<NavigationDrawerItemTileSchema>() {

    override val tiles: MutableList<TileHolder<*>> = listOfNotNull(badgeHolder).toMutableList()

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() },
        badge = badgeHolder?.get()
    )
}
