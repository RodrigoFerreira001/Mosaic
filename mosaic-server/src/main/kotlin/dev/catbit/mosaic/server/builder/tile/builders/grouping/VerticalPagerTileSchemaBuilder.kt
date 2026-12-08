package dev.catbit.mosaic.server.builder.tile.builders.grouping

import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.VerticalPagerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PagerTileSchema.PageSizeSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class VerticalPagerTileSchemaBuilder(
    private val id: String,
    private val tiles: TileSchemaBuilderScope.() -> Unit,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val pageSize: PageSizeSchema,
    private val pageSpacing: Int,
    private val contentPadding: Int,
    private val beyondViewportPageCount: Int,
    private val horizontalAlignment: AlignmentSchema.Horizontal?,
    private val userScrollEnabled: Boolean?,
    private val reverseLayout: Boolean?
) : TileSchemaBuilder<VerticalPagerTileSchema>() {

    override fun build() = VerticalPagerTileSchema(
        id = id,
        tiles = TileSchemaBuilderScope().apply(tiles).build(),
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        pageSize = pageSize,
        pageSpacing = pageSpacing,
        contentPadding = contentPadding,
        beyondViewportPageCount = beyondViewportPageCount,
        horizontalAlignment = horizontalAlignment,
        userScrollEnabled = userScrollEnabled,
        reverseLayout = reverseLayout
    )
}

/**
 * Declares a `VerticalPager` tile: one page per child tile, scrolling vertically. Takes the parameters of `Pager`
 * with the axes swapped.
 *
 * @param pageSize Page extent along the scroll axis, [pageFill] (default) or [pageFixed] in dp.
 * @param pageSpacing Gap between pages in dp. Defaults to `0`.
 * @param contentPadding Vertical padding around the pages in dp. Defaults to `0`.
 * @param beyondViewportPageCount Off-screen pages kept composed. Defaults to `0`.
 * @param horizontalAlignment Aligns narrower pages along the cross axis. Defaults to `null`, which centers them.
 * @param userScrollEnabled `false` stops swiping. Defaults to `null`, which is `true`.
 * @param reverseLayout `true` lays pages out from the end. Defaults to `null`, which is `false`.
 * @param tiles Declares the pages, one child tile each.
 */
fun TileSchemaBuilderScope.VerticalPager(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    pageSize: PageSizeSchema = pageFill(),
    pageSpacing: Int = 0,
    contentPadding: Int = 0,
    beyondViewportPageCount: Int = 0,
    horizontalAlignment: AlignmentSchema.Horizontal? = null,
    userScrollEnabled: Boolean? = null,
    reverseLayout: Boolean? = null,
    tiles: TileSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        VerticalPagerTileSchemaBuilder(
            id = id,
            tiles = tiles,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            pageSize = pageSize,
            pageSpacing = pageSpacing,
            contentPadding = contentPadding,
            beyondViewportPageCount = beyondViewportPageCount,
            horizontalAlignment = horizontalAlignment,
            userScrollEnabled = userScrollEnabled,
            reverseLayout = reverseLayout
        )
    )
}
