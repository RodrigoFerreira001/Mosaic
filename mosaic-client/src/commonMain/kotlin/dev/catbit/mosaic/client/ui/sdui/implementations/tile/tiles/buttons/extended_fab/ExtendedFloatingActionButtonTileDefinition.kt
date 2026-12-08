package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.extended_fab

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ExtendedFloatingActionButtonTileSchema

object ExtendedFloatingActionButtonTileDefinition : TileDefinition<ExtendedFloatingActionButtonTileSchema> {
    override val tileSchemaClass = ExtendedFloatingActionButtonTileSchema::class
    override val tileRenderer = ExtendedFloatingActionButtonTileRenderer
    override val tileHolderBuilder = ExtendedFloatingActionButtonTileHolderBuilder
}
