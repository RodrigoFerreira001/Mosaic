package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.text.rich_text

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class RichTextTileHolder(
    override val id: String,
    override var tile: RichTextTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<RichTextTileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )
}
