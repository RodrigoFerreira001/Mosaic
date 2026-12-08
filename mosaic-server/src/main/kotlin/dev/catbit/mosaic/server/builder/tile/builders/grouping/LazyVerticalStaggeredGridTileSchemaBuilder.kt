package dev.catbit.mosaic.server.builder.tile.builders.grouping

import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.GridCellsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyVerticalStaggeredGridTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class LazyVerticalStaggeredGridTileSchemaBuilder(
    private val id: String,
    private val tiles: TileSchemaBuilderScope.() -> Unit,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val columns: GridCellsSchema,
    private val filterChildrenByTerm: String?,
    private val contentPadding: PaddingSchema?,
    private val verticalSpacing: Int?,
    private val horizontalSpacing: Int?,
    private val reverseLayout: Boolean?,
    private val userScrollEnabled: Boolean?
) : TileSchemaBuilder<LazyVerticalStaggeredGridTileSchema>() {

    override fun build() = LazyVerticalStaggeredGridTileSchema(
        id = id,
        tiles = TileSchemaBuilderScope().apply(tiles).build(),
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        columns = columns,
        filterChildrenByTerm = filterChildrenByTerm,
        contentPadding = contentPadding,
        verticalSpacing = verticalSpacing,
        horizontalSpacing = horizontalSpacing,
        reverseLayout = reverseLayout,
        userScrollEnabled = userScrollEnabled
    )
}

/**
 * Declares a `LazyVerticalStaggeredGrid` tile: Compose `LazyVerticalStaggeredGrid`; items keep their own height, so columns are not aligned in rows, and [columns] divides its width.
 *
 * @param columns How the cross axis is divided; use [fixedGridCells], [adaptiveGridCells] or [fixedSizeGridCells].
 * @param filterChildrenByTerm Term used to filter [tiles] by their own `searchableTerms`. Defaults to none (no filtering).
 * @param contentPadding Padding around the content. Defaults to none.
 * @param verticalSpacing Vertical gap between cells in dp. Defaults to none.
 * @param horizontalSpacing Horizontal gap between cells in dp. Defaults to none.
 * @param reverseLayout `true` lays items out from the end. Defaults to `null`, which is `false`.
 * @param userScrollEnabled `false` stops scrolling. Defaults to `null`, which is `true`.
 * @param tiles Declares the children, one cell each.
 */
fun TileSchemaBuilderScope.LazyVerticalStaggeredGrid(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    columns: GridCellsSchema,
    filterChildrenByTerm: String? = null,
    contentPadding: PaddingSchema? = null,
    verticalSpacing: Int? = null,
    horizontalSpacing: Int? = null,
    reverseLayout: Boolean? = null,
    userScrollEnabled: Boolean? = null,
    tiles: TileSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        LazyVerticalStaggeredGridTileSchemaBuilder(
            id = id,
            tiles = tiles,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            columns = columns,
            filterChildrenByTerm = filterChildrenByTerm,
            contentPadding = contentPadding,
            verticalSpacing = verticalSpacing,
            horizontalSpacing = horizontalSpacing,
            reverseLayout = reverseLayout,
            userScrollEnabled = userScrollEnabled
        )
    )
}
