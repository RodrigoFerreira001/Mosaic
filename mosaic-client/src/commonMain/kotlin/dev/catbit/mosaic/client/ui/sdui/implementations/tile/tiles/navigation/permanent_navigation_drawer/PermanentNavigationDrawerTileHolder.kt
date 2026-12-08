package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.permanent_navigation_drawer

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.PermanentNavigationDrawerTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class PermanentNavigationDrawerTileHolder(
    override val id: String,
    override var tile: PermanentNavigationDrawerTileSchema,
    override val events: MutableList<EventHolder<*>>,
    private val drawerContentHolders: MutableList<TileHolder<*>>,
    private val contentHolders: MutableList<TileHolder<*>>
) : TileHolder<PermanentNavigationDrawerTileSchema>() {

    override val tiles: MutableList<TileHolder<*>> =
        (drawerContentHolders + contentHolders).toMutableList()

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() },
        drawerContent = drawerContentHolders.immutableMapTo { it.get() },
        content = contentHolders.immutableMapTo { it.get() }
    )
}
