package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.text.rich_text

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema

object RichTextTileHolderBuilder : TileHolderBuilder<RichTextTileSchema, RichTextTileHolder> {

    override fun BuilderScope.build(
        tileModel: RichTextTileSchema
    ): RichTextTileHolder = with(tileModel) {
        RichTextTileHolder(
            id = id,
            tile = this,
            events = events.buildEventHolders()
        )
    }
}
