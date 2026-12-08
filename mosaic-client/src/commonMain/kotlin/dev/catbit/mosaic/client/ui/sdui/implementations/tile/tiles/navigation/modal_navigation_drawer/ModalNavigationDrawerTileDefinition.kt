package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.modal_navigation_drawer

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ModalNavigationDrawerTileSchema

object ModalNavigationDrawerTileDefinition : TileDefinition<ModalNavigationDrawerTileSchema> {
    override val tileSchemaClass = ModalNavigationDrawerTileSchema::class
    override val tileRenderer = ModalNavigationDrawerTileRenderer
    override val tileHolderBuilder = ModalNavigationDrawerTileHolderBuilder
}
