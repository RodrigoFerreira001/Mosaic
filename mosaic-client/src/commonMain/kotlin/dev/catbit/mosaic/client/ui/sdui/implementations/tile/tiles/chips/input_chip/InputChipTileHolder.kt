package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.input_chip

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.InputChipTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class InputChipTileHolder(
    override val id: String,
    override var tile: InputChipTileSchema,
    override val events: MutableList<EventHolder<*>>,
    private val avatar: TileHolder<*>? = null
) : TileHolder<InputChipTileSchema>() {

    override val tiles: MutableList<TileHolder<*>>? = avatar?.let { mutableListOf(it) }

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() },
        avatar = avatar?.get()
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is InputChipTileEvents.OnCheckChanged -> {
                tile = tile.copy(selected = event.isSelected)
            }
        }
    }

    override fun produceValueWithKey(
        key: String
    ) = mapOf(key to tile.selected)
}
