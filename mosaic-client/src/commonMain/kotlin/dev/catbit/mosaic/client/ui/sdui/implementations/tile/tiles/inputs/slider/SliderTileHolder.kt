package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.slider

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.SliderTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class SliderTileHolder(
    override val id: String,
    override var tile: SliderTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<SliderTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is SliderTileEvents.OnValueChanged -> {
                tile = tile.copy(value = event.value)
            }
        }
    }

    override fun produceValueWithKey(
        key: String
    ) = mapOf(key to tile.value)
}
