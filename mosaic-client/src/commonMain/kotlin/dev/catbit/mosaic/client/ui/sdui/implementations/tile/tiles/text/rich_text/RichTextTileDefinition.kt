package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.text.rich_text

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema

object RichTextTileDefinition : TileDefinition<RichTextTileSchema> {
    override val tileSchemaClass = RichTextTileSchema::class
    override val tileRenderer = RichTextTileRenderer
    override val tileHolderBuilder = RichTextTileHolderBuilder
}
