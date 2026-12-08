package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.permanent_navigation_drawer

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.PermanentNavigationDrawerTileSchema

object PermanentNavigationDrawerTileDefinition : TileDefinition<PermanentNavigationDrawerTileSchema> {
    override val tileSchemaClass = PermanentNavigationDrawerTileSchema::class
    override val tileRenderer = PermanentNavigationDrawerTileRenderer
    override val tileHolderBuilder = PermanentNavigationDrawerTileHolderBuilder
}
