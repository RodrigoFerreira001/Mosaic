package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.surface

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SurfaceTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class SurfaceTileHolder(
    override val id: String,
    override var tile: SurfaceTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>
) : TileHolder<SurfaceTileSchema>() {

    override fun getTileSchema() = tile.copy(
        tiles = tiles.immutableMapTo { it.get() },
        events = events.immutableMapTo { it.get() }
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is SurfaceTileEvents.OnCheckChanged -> {
                tile = tile.copy(checked = event.isChecked)
            }
        }
    }

    override fun produceValueWithKey(
        key: String
    ) = tile.checked?.let { checked -> mapOf(key to checked) }
}
