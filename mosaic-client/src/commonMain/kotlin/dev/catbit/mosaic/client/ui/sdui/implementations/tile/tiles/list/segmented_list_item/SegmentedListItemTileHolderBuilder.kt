package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.segmented_list_item

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.SegmentedListItemTileSchema

object SegmentedListItemTileHolderBuilder : TileHolderBuilder<SegmentedListItemTileSchema, SegmentedListItemTileHolder> {

    override fun BuilderScope.build(
        tileModel: SegmentedListItemTileSchema
    ): SegmentedListItemTileHolder = with(tileModel) {
        SegmentedListItemTileHolder(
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
