package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.range_slider

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RangeSliderTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatRangeSchema

class RangeSliderTileHolder(
    override val id: String,
    override var tile: RangeSliderTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<RangeSliderTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is RangeSliderTileEvents.OnValueChanged -> {
                tile = tile.copy(value = FloatRangeSchema(start = event.start, end = event.end))
            }
        }
    }

    override fun produceValueWithKey(
        key: String
    ) = listOf(tile.value.start, tile.value.end).let { mapOf(key to it) }
}
