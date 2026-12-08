package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.list_item

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.ListItemTileSchema

object ListItemTileHolderBuilder : TileHolderBuilder<ListItemTileSchema, ListItemTileHolder> {

    override fun BuilderScope.build(
        tileModel: ListItemTileSchema
    ): ListItemTileHolder = with(tileModel) {
        ListItemTileHolder(
            id = id,
            tile = this,
            events = events.buildEventHolders(),
            headline = buildTileHolder(headline),
            overline = overline?.let { buildTileHolder(it) },
            supporting = supporting?.let { buildTileHolder(it) },
            leading = leading?.let { buildTileHolder(it) },
            trailing = trailing?.let { buildTileHolder(it) }
        )
    }
}
