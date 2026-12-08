package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.horizontal_centered_hero_carousel

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.HorizontalCenteredHeroCarouselTileSchema

object HorizontalCenteredHeroCarouselTileDefinition : TileDefinition<HorizontalCenteredHeroCarouselTileSchema> {
    override val tileSchemaClass = HorizontalCenteredHeroCarouselTileSchema::class
    override val tileRenderer =
        HorizontalCenteredHeroCarouselTileRenderer
    override val tileHolderBuilder =
        HorizontalCenteredHeroCarouselTileHolderBuilder
}
