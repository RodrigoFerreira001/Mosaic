package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.single_choice_segmented_button_row

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SingleChoiceSegmentedButtonRowTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class SingleChoiceSegmentedButtonRowTileHolder(
    override val id: String,
    override var tile: SingleChoiceSegmentedButtonRowTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<SingleChoiceSegmentedButtonRowTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is SingleChoiceSegmentedButtonRowTileEvents.OnSegmentSelected -> {
                tile = tile.copy(selectedItemId = event.itemId)
            }
        }
    }

    override fun produceValueWithKey(key: String) = tile.selectedItemId?.let { mapOf(key to it) }
}
