package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.circular_wavy_progress_indicator

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularWavyProgressIndicatorTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class CircularWavyProgressIndicatorTileHolder(
    override val id: String,
    override var tile: CircularWavyProgressIndicatorTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<CircularWavyProgressIndicatorTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )
}
