package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.multi_choice_segmented_button_row

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.MultiChoiceSegmentedButtonRowTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo
import kotlinx.collections.immutable.toImmutableList

class MultiChoiceSegmentedButtonRowTileHolder(
    override val id: String,
    override var tile: MultiChoiceSegmentedButtonRowTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<MultiChoiceSegmentedButtonRowTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is MultiChoiceSegmentedButtonRowTileEvents.OnSegmentCheckChanged -> {
                val current = tile.checkedItemIds.orEmpty()
                tile = tile.copy(
                    checkedItemIds = (if (event.isChecked) current + event.itemId else current - event.itemId)
                        .distinct()
                        .toImmutableList()
                )
            }
        }
    }

    override fun produceValueWithKey(key: String) = mapOf(key to tile.checkedItemIds.orEmpty().toList())
}
