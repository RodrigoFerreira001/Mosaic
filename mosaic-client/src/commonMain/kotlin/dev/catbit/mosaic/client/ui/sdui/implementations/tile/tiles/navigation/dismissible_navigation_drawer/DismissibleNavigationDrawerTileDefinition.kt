package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.dismissible_navigation_drawer

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.DismissibleNavigationDrawerTileSchema

object DismissibleNavigationDrawerTileDefinition : TileDefinition<DismissibleNavigationDrawerTileSchema> {
    override val tileSchemaClass = DismissibleNavigationDrawerTileSchema::class
    override val tileRenderer = DismissibleNavigationDrawerTileRenderer
    override val tileHolderBuilder = DismissibleNavigationDrawerTileHolderBuilder
}
