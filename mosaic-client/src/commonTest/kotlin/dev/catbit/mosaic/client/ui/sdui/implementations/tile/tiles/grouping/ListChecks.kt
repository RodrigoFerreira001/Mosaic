package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.RowTileSchema
import kotlinx.collections.immutable.toPersistentList

/** A square of [side], painted only when it has a [color]. */
internal fun square(id: String, side: Int = 50, color: String? = null): TileSchema = BoxTileSchema(
    id = id, tiles = emptyList<TileSchema>().toPersistentList(), events = null,
    style = fixedStyle(side, side).copy(background = color?.let { BackgroundSchema.SolidColor(ColorSchema.Hex(it)) }),
    searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.TopStart
)

/** [count] squares of 50 named `i0`, `i1`… starting from [from]. */
internal fun squares(count: Int, from: Int = 0, color: String? = "#00FF00") = List(count) { square("i${from + it}", color = color) }

internal fun inBox(vararg tiles: TileSchema, id: String = "root", style: StyleSchema = fixedStyle(200, 200)): TileSchema = BoxTileSchema(
    id = id, tiles = tiles.toList().toPersistentList(), events = null, style = style,
    searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.TopStart
)

internal fun inColumn(vararg tiles: TileSchema): TileSchema = ColumnTileSchema(
    id = "root", tiles = tiles.toList().toPersistentList(), events = null, style = fixedStyle(200, 200),
    searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
    arrangement = ArrangementSchema.Vertical.Top, alignment = AlignmentSchema.Horizontal.Start
)

internal fun inRow(vararg tiles: TileSchema): TileSchema = RowTileSchema(
    id = "root", tiles = tiles.toList().toPersistentList(), events = null, style = fixedStyle(200, 200),
    searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
    arrangement = ArrangementSchema.Horizontal.Start, alignment = AlignmentSchema.Vertical.Top
)

internal fun column(
    style: StyleSchema,
    tiles: List<TileSchema>,
    scrollbar: Boolean = false,
    visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
    reverse: Boolean? = null,
    contentPadding: PaddingSchema? = null,
    threshold: Int? = null,
    events: List<EventSchema>? = null
): TileSchema = LazyColumnTileSchema(
    id = TILE, tiles = tiles.toPersistentList(), events = events?.toPersistentList(), style = style,
    searchableTerms = null, filterChildrenByTerm = null, visibility = visibility,
    arrangement = ArrangementSchema.Vertical.Top, alignment = AlignmentSchema.Horizontal.Start,
    displayScrollbar = scrollbar, reverseLayout = reverse, contentPadding = contentPadding, scrollThreshold = threshold
)

internal fun row(
    style: StyleSchema,
    tiles: List<TileSchema>,
    scrollbar: Boolean = false,
    visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
    reverse: Boolean? = null,
    contentPadding: PaddingSchema? = null,
    threshold: Int? = null,
    events: List<EventSchema>? = null
): TileSchema = LazyRowTileSchema(
    id = TILE, tiles = tiles.toPersistentList(), events = events?.toPersistentList(), style = style,
    searchableTerms = null, filterChildrenByTerm = null, visibility = visibility,
    arrangement = ArrangementSchema.Horizontal.Start, alignment = AlignmentSchema.Vertical.Top,
    displayScrollbar = scrollbar, reverseLayout = reverse, contentPadding = contentPadding, scrollThreshold = threshold
)

/** Where the tile [id] is on the screen and its size, as `x,y widthxheight`. */
internal fun TileScreen.place(id: String) = with(node(id).fetchSemanticsNode()) {
    "${positionInRoot.x.toInt()},${positionInRoot.y.toInt()} ${size.width}x${size.height}"
}

/** The squares made by [squares] that are inside the tile, at least in part. */
internal fun TileScreen.visibleSquares(count: Int): List<Int> {
    val list = node(TILE).fetchSemanticsNode().boundsInRoot
    return (0 until count).filter { index ->
        onAllNodes(androidx.compose.ui.test.hasTestTag("i$index"), useUnmergedTree = true).fetchSemanticsNodes().any { node ->
            node.layoutInfo.isPlaced && node.boundsInRoot.let { !it.isEmpty && it.overlaps(list) }
        }
    }
}
