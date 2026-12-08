package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.loading_indicator

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LoadingIndicatorTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class LoadingIndicatorTileHolder(
    override val id: String,
    override var tile: LoadingIndicatorTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<LoadingIndicatorTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )
}
