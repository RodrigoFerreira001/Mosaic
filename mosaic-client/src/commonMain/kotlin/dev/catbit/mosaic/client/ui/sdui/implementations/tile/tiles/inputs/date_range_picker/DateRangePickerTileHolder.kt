package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.date_range_picker

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DateRangePickerTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class DateRangePickerTileHolder(
    override val id: String,
    override var tile: DateRangePickerTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<DateRangePickerTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is DateRangePickerTileEvents.OnRangeChanged -> {
                tile = tile.copy(startDate = event.startDate, endDate = event.endDate)
            }
        }
    }

    override fun produceValueWithKey(key: String) = tile.startDate?.let { mapOf(key to listOf(it, tile.endDate)) }
}
