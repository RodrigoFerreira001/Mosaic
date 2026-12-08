package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.time_input

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimeInputTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class TimeInputTileHolder(
    override val id: String,
    override var tile: TimeInputTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<TimeInputTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is TimeInputTileEvents.OnTimeChanged -> {
                tile = tile.copy(time = event.time)
            }
        }
    }

    override fun produceValueWithKey(key: String) = tile.time?.let { mapOf(key to it) }
}
