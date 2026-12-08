package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress.linear_wavy_progress_indicator

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearWavyProgressIndicatorTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class LinearWavyProgressIndicatorTileHolder(
    override val id: String,
    override var tile: LinearWavyProgressIndicatorTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<LinearWavyProgressIndicatorTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )
}
