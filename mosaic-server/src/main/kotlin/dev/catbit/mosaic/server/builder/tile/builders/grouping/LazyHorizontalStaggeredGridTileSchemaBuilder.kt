package dev.catbit.mosaic.server.builder.tile.builders.grouping

import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.GridCellsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalStaggeredGridTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class LazyHorizontalStaggeredGridTileSchemaBuilder(
    private val id: String,
    private val tiles: TileSchemaBuilderScope.() -> Unit,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val rows: GridCellsSchema,
    private val filterChildrenByTerm: String?,
    private val contentPadding: PaddingSchema?,
    private val verticalSpacing: Int?,
    private val horizontalSpacing: Int?,
    private val reverseLayout: Boolean?,
    private val userScrollEnabled: Boolean?
) : TileSchemaBuilder<LazyHorizontalStaggeredGridTileSchema>() {

    override fun build() = LazyHorizontalStaggeredGridTileSchema(
        id = id,
        tiles = TileSchemaBuilderScope().apply(tiles).build(),
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        rows = rows,
        filterChildrenByTerm = filterChildrenByTerm,
        contentPadding = contentPadding,
        verticalSpacing = verticalSpacing,
        horizontalSpacing = horizontalSpacing,
        reverseLayout = reverseLayout,
        userScrollEnabled = userScrollEnabled
    )
}

/**
 * Declares a `LazyHorizontalStaggeredGrid` tile: Compose `LazyHorizontalStaggeredGrid`; items keep their own width, so rows are not aligned in columns, and [rows] divides its height.
 *
 * @param rows How the cross axis is divided; use [fixedGridCells], [adaptiveGridCells] or [fixedSizeGridCells].
 * @param filterChildrenByTerm Term used to filter [tiles] by their own `searchableTerms`. Defaults to none (no filtering).
 * @param contentPadding Padding around the content. Defaults to none.
 * @param verticalSpacing Vertical gap between cells in dp. Defaults to none.
 * @param horizontalSpacing Horizontal gap between cells in dp. Defaults to none.
 * @param reverseLayout `true` lays items out from the end. Defaults to `null`, which is `false`.
 * @param userScrollEnabled `false` stops scrolling. Defaults to `null`, which is `true`.
 * @param tiles Declares the children, one cell each.
 */
fun TileSchemaBuilderScope.LazyHorizontalStaggeredGrid(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    rows: GridCellsSchema,
    filterChildrenByTerm: String? = null,
    contentPadding: PaddingSchema? = null,
    verticalSpacing: Int? = null,
    horizontalSpacing: Int? = null,
    reverseLayout: Boolean? = null,
    userScrollEnabled: Boolean? = null,
    tiles: TileSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        LazyHorizontalStaggeredGridTileSchemaBuilder(
            id = id,
            tiles = tiles,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            rows = rows,
            filterChildrenByTerm = filterChildrenByTerm,
            contentPadding = contentPadding,
            verticalSpacing = verticalSpacing,
            horizontalSpacing = horizontalSpacing,
            reverseLayout = reverseLayout,
            userScrollEnabled = userScrollEnabled
        )
    )
}
