package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.navigation_drawer_item

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationDrawerItemTileSchema

object NavigationDrawerItemTileDefinition : TileDefinition<NavigationDrawerItemTileSchema> {
    override val tileSchemaClass = NavigationDrawerItemTileSchema::class
    override val tileRenderer = NavigationDrawerItemTileRenderer
    override val tileHolderBuilder = NavigationDrawerItemTileHolderBuilder
}
