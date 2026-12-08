package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.short_navigation_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ShortNavigationBarTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class ShortNavigationBarTileHolder(
    override val id: String,
    override var tile: ShortNavigationBarTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<ShortNavigationBarTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is ShortNavigationBarTileEvents.OnItemClicked -> {
                tile = tile.copy(selectedItemId = event.itemId)
            }
        }
    }
}
