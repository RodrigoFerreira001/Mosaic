package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.tri_state_checkbox

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TriStateCheckboxTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo
import dev.catbit.mosaic.client.extensions.wireName

class TriStateCheckboxTileHolder(
    override val id: String,
    override var tile: TriStateCheckboxTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<TriStateCheckboxTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is TriStateCheckboxTileEvents.OnStateChanged -> {
                tile = tile.copy(state = event.state)
            }
        }
    }

    override fun produceValueWithKey(
        key: String
    ) = mapOf(key to tile.state.wireName())
}
