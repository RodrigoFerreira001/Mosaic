package dev.catbit.mosaic.server.builder.tile.builders.grouping

import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.HorizontalCenteredHeroCarouselTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class HorizontalCenteredHeroCarouselTileSchemaBuilder(
    private val id: String,
    private val tiles: TileSchemaBuilderScope.() -> Unit,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val maxItemWidth: Int?,
    private val itemSpacing: Int,
    private val contentPadding: Int,
    private val userScrollEnabled: Boolean,
    private val minSmallItemWidth: Int?,
    private val maxSmallItemWidth: Int?
) : TileSchemaBuilder<HorizontalCenteredHeroCarouselTileSchema>() {

    override fun build() = HorizontalCenteredHeroCarouselTileSchema(
        id = id,
        tiles = TileSchemaBuilderScope().apply(tiles).build(),
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        maxItemWidth = maxItemWidth,
        itemSpacing = itemSpacing,
        contentPadding = contentPadding,
        userScrollEnabled = userScrollEnabled,
        minSmallItemWidth = minSmallItemWidth,
        maxSmallItemWidth = maxSmallItemWidth
    )
}

/**
 * Declares a `HorizontalCenteredHeroCarousel` tile: a carousel whose focused item is centered and large between two
 * smaller ones.
 *
 * @param maxItemWidth Cap on the width of the focused item in dp. Defaults to none.
 * @param itemSpacing Gap between items in dp. Defaults to `0`.
 * @param contentPadding Horizontal padding around the items in dp. Defaults to `0`.
 * @param userScrollEnabled `false` stops manual swiping. Defaults to `true`.
 * @param minSmallItemWidth Lower bound of the side items' width in dp. Defaults to the Compose default.
 * @param maxSmallItemWidth Upper bound of the side items' width in dp. Defaults to the Compose default.
 * @param tiles Declares the items, one child tile each.
 */
fun TileSchemaBuilderScope.HorizontalCenteredHeroCarousel(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    maxItemWidth: Int? = null,
    itemSpacing: Int = 0,
    contentPadding: Int = 0,
    userScrollEnabled: Boolean = true,
    minSmallItemWidth: Int? = null,
    maxSmallItemWidth: Int? = null,
    tiles: TileSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        HorizontalCenteredHeroCarouselTileSchemaBuilder(
            id = id,
            tiles = tiles,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            maxItemWidth = maxItemWidth,
            itemSpacing = itemSpacing,
            contentPadding = contentPadding,
            userScrollEnabled = userScrollEnabled,
            minSmallItemWidth = minSmallItemWidth,
            maxSmallItemWidth = maxSmallItemWidth
        )
    )
}
