package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.horizontal_centered_hero_carousel

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.HorizontalCenteredHeroCarouselTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class HorizontalCenteredHeroCarouselTileHolder(
    override val id: String,
    override var tile: HorizontalCenteredHeroCarouselTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>
) : TileHolder<HorizontalCenteredHeroCarouselTileSchema>() {

    override fun getTileSchema() = tile.copy(
        tiles = tiles.immutableMapTo { it.get() },
        events = events.immutableMapTo { it.get() }
    )
}
