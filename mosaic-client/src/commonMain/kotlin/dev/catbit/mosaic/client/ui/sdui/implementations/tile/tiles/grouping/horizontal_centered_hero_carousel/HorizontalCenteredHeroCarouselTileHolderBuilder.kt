package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.horizontal_centered_hero_carousel

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.HorizontalCenteredHeroCarouselTileSchema

object HorizontalCenteredHeroCarouselTileHolderBuilder : TileHolderBuilder<HorizontalCenteredHeroCarouselTileSchema, HorizontalCenteredHeroCarouselTileHolder> {

    override fun BuilderScope.build(
        tileModel: HorizontalCenteredHeroCarouselTileSchema
    ) = with(tileModel) {
        HorizontalCenteredHeroCarouselTileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            tiles = tiles.buildTileHolders()
        )
    }
}
