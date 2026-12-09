package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.pull_to_refresh

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PullToRefreshTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class PullToRefreshTileHolder(
    override val id: String,
    override var tile: PullToRefreshTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>,
    private val indicator: TileHolder<*>? = null
) : TileHolder<PullToRefreshTileSchema>() {

    override fun isDirty(): Boolean = super.isDirty() || indicator?.isDirty() == true

    override fun getTileSchema() = tile.copy(
        tiles = tiles.immutableMapTo { it.get() },
        events = events.immutableMapTo { it.get() },
        indicator = indicator?.get()
    )

    override fun getTileHolder(
        tileId: String,
        includeEventsOnSearch: Boolean
    ): TileHolder<*>? = super.getTileHolder(tileId, includeEventsOnSearch)
        ?: indicator?.getTileHolder(tileId, includeEventsOnSearch)

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is PullToRefreshTileEvents.OnRefreshStart -> {
                tile = tile.copy(isRefreshing = true)
            }

            PullToRefreshTileEvents.StopRefreshing -> {
                tile = tile.copy(isRefreshing = false)
            }
        }
    }
}
