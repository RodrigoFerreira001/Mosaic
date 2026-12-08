package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.short_navigation_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ShortNavigationBarTileSchema

object ShortNavigationBarTileDefinition : TileDefinition<ShortNavigationBarTileSchema> {
    override val tileSchemaClass = ShortNavigationBarTileSchema::class
    override val tileRenderer = ShortNavigationBarTileRenderer
    override val tileHolderBuilder = ShortNavigationBarTileHolderBuilder
}
