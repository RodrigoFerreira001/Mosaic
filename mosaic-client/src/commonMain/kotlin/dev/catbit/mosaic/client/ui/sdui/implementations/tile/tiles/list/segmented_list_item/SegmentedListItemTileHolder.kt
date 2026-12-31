package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.segmented_list_item

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.ListItemTileEvents
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.SegmentedListItemTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class SegmentedListItemTileHolder(
    override val id: String,
    override var tile: SegmentedListItemTileSchema,
    override val events: MutableList<EventHolder<*>>,
    private val headline: TileHolder<*>,
    private val overline: TileHolder<*>?,
    private val supporting: TileHolder<*>?,
    private val leading: TileHolder<*>?,
    private val trailing: TileHolder<*>?
) : TileHolder<SegmentedListItemTileSchema>() {

    override val tiles: MutableList<TileHolder<*>> =
        listOfNotNull(leading, overline, headline, supporting, trailing).toMutableList()

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() },
        headline = headline.get(),
        overline = overline?.get(),
        supporting = supporting?.get(),
        leading = leading?.get(),
        trailing = trailing?.get()
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is ListItemTileEvents.OnCheckChanged -> {
                tile = tile.copy(checked = event.isChecked)
            }
        }
    }

    override fun produceValueWithKey(
        key: String
    ) = tile.checked?.let { checked -> mapOf(key to checked) }
}
