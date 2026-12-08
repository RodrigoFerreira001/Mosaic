package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.button_group

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonGroupTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo
import kotlinx.collections.immutable.toImmutableList

class ButtonGroupTileHolder(
    override val id: String,
    override var tile: ButtonGroupTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<ButtonGroupTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is ButtonGroupTileEvents.OnItemCheckChanged -> {
                tile = tile.copy(
                    items = tile.items.map {
                        if (it.id == event.itemId) it.copy(checked = event.isChecked) else it
                    }.toImmutableList()
                )
            }
        }
    }
}
