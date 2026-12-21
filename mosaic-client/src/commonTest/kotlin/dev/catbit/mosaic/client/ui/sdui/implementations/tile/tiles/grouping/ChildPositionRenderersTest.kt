package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import dev.catbit.mosaic.client.test.support.anyTileRenderer
import dev.catbit.mosaic.client.test.support.tileTest
import dev.catbit.mosaic.client.test.support.TileSwitcher
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.column.ColumnTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.row.RowTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.RowTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class ChildPositionRenderersTest : PlatformUiTest() {

    private val red = Color(0xFFFF0000)
    private val green = Color(0xFF00FF00)
    private val gray = Color(0xFFCCCCCC)
    private val orange = Color(0xFFFFA500)

    private val childRenderers = mapOf(
        BoxTileSchema::class to BoxTileRenderer,
        ColumnTileSchema::class to ColumnTileRenderer,
        RowTileSchema::class to RowTileRenderer
    )

    private data class Bounds(val left: Int, val top: Int, val right: Int, val bottom: Int) {
        val width get() = right - left + 1
        val height get() = bottom - top + 1
    }

    private fun PixelMap.boundsOf(color: Color): Bounds? {
        var left = Int.MAX_VALUE
        var top = Int.MAX_VALUE
        var right = -1
        var bottom = -1
        for (y in 0 until height) for (x in 0 until width) {
            if (at(x, y) == color) {
                left = minOf(left, x)
                top = minOf(top, y)
                right = maxOf(right, x)
                bottom = maxOf(bottom, y)
            }
        }
        return if (right < 0) null else Bounds(left, top, right, bottom)
    }

    private fun style(
        width: SizeSchema.Behavior.Horizontal,
        height: SizeSchema.Behavior.Vertical,
        color: Color? = null,
        align: AlignmentSchema? = null,
        matchParentSize: Boolean? = null
    ) = StyleSchema(
        size = SizeSchema(width = width, height = height),
        background = color?.let { BackgroundSchema.SolidColor(color = ColorSchema.Hex(hexOf(it))) },
        align = align,
        matchParentSize = matchParentSize
    )

    private fun hexOf(color: Color): String {
        val argb = (color.value shr 32).toInt()
        return "#" + (argb and 0xFFFFFF).toString(16).padStart(6, '0')
    }

    private fun swatch(
        id: String,
        color: Color,
        align: AlignmentSchema? = null,
        matchParentSize: Boolean? = null,
        wrap: Boolean = false
    ) = BoxTileSchema(
        id = id,
        tiles = persistentListOf(),
        events = null,
        style = if (wrap) {
            style(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap, color, align, matchParentSize)
        } else {
            style(SizeSchema.Behavior.Horizontal.Fixed(20), SizeSchema.Behavior.Vertical.Fixed(20), color, align, matchParentSize)
        },
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun box(
        children: List<TileSchema>,
        alignment: AlignmentSchema.TwoDimensional = AlignmentSchema.TwoDimensional.TopStart,
        color: Color? = gray,
        side: Int? = 100
    ) = BoxTileSchema(
        id = "box",
        tiles = persistentListOf(*children.toTypedArray()),
        events = null,
        style = if (side != null) {
            style(SizeSchema.Behavior.Horizontal.Fixed(side), SizeSchema.Behavior.Vertical.Fixed(side), color)
        } else {
            style(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap, color)
        },
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        alignment = alignment
    )

    private fun column(
        children: List<TileSchema>,
        alignment: AlignmentSchema.Horizontal = AlignmentSchema.Horizontal.Start,
        color: Color? = gray,
        side: Int? = 100
    ) = ColumnTileSchema(
        id = "column",
        tiles = persistentListOf(*children.toTypedArray()),
        events = null,
        style = if (side != null) {
            style(SizeSchema.Behavior.Horizontal.Fixed(side), SizeSchema.Behavior.Vertical.Fixed(side), color)
        } else {
            style(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap, color)
        },
        searchableTerms = null,
        filterChildrenByTerm = null,
        visibility = TileSchema.Visibility.VISIBLE,
        arrangement = ArrangementSchema.Vertical.Top,
        alignment = alignment
    )

    private fun row(
        children: List<TileSchema>,
        alignment: AlignmentSchema.Vertical = AlignmentSchema.Vertical.Top
    ) = RowTileSchema(
        id = "row",
        tiles = persistentListOf(*children.toTypedArray()),
        events = null,
        style = style(SizeSchema.Behavior.Horizontal.Fixed(100), SizeSchema.Behavior.Vertical.Fixed(100), gray),
        searchableTerms = null,
        filterChildrenByTerm = null,
        visibility = TileSchema.Visibility.VISIBLE,
        arrangement = ArrangementSchema.Horizontal.Start,
        alignment = alignment
    )

    private suspend fun TileSwitcher<TileSchema>.pixels(tile: TileSchema) = withTile(tile) { onRoot().captureToImage().toPixelMap() }

    private fun positionTest(block: suspend TileSwitcher<TileSchema>.() -> Unit) =
        tileTest(anyTileRenderer, childRenderers = childRenderers, density = 1f, block = block)

    private fun PixelMap.parent(color: Color = gray) = boundsOf(color)!!

    @Test
    fun aChildAlignedToTheTopEndSitsInTheCornerWhileASiblingStaysAtTheBoxAlignment() = positionTest {
        val tile = box(
            children = listOf(
                swatch("corner", red, align = AlignmentSchema.TwoDimensional.TopEnd),
                swatch("plain", green)
            ),
            alignment = AlignmentSchema.TwoDimensional.BottomStart
        )

        with(pixels(tile)) {
            val box = parent()
            val corner = boundsOf(red)!!
            val plain = boundsOf(green)!!

            assertEquals(box.right, corner.right)
            assertEquals(box.top, corner.top)
            assertEquals(box.left, plain.left)
            assertEquals(box.bottom, plain.bottom)
        }
    }

    @Test
    fun anEndAlignedChildOfAColumnSitsAtTheEnd() = positionTest {
        val tile = column(
            children = listOf(
                swatch("end", red, align = AlignmentSchema.Horizontal.End),
                swatch("plain", green)
            )
        )

        with(pixels(tile)) {
            val column = parent()

            assertEquals(column.right, boundsOf(red)!!.right)
            assertEquals(column.left, boundsOf(green)!!.left)
        }
    }

    @Test
    fun aBottomAlignedChildOfARowSitsAtTheBottom() = positionTest {
        val tile = row(
            children = listOf(
                swatch("bottom", red, align = AlignmentSchema.Vertical.Bottom),
                swatch("plain", green)
            )
        )

        with(pixels(tile)) {
            val row = parent()

            assertEquals(row.bottom, boundsOf(red)!!.bottom)
            assertEquals(row.top, boundsOf(green)!!.top)
        }
    }

    @Test
    fun anAlignmentOfTheWrongKindIsIgnored() = positionTest {
        with(pixels(column(listOf(swatch("wrong", red, align = AlignmentSchema.TwoDimensional.TopEnd))))) {
            assertEquals(parent().left, boundsOf(red)!!.left)
        }
        with(pixels(column(listOf(swatch("wrong", red, align = AlignmentSchema.Vertical.Bottom))))) {
            assertEquals(parent().left, boundsOf(red)!!.left)
        }
        with(pixels(row(listOf(swatch("wrong", red, align = AlignmentSchema.Horizontal.End))))) {
            assertEquals(parent().top, boundsOf(red)!!.top)
        }
        with(pixels(box(listOf(swatch("wrong", red, align = AlignmentSchema.Horizontal.End))))) {
            assertEquals(parent().left, boundsOf(red)!!.left)
        }
    }

    @Test
    fun aColumnInsideABoxIgnoresTheTwoDimensionalAlignmentOfItsChild() = positionTest {
        val inner = column(
            children = listOf(swatch("corner", red, align = AlignmentSchema.TwoDimensional.BottomEnd)),
            color = orange,
            side = 60
        )

        with(pixels(box(listOf(inner)))) {
            val column = parent(orange)
            val child = boundsOf(red)!!

            assertEquals(column.left, child.left)
            assertEquals(column.top, child.top)
        }
    }

    @Test
    fun aRowInsideAColumnIgnoresTheHorizontalAlignmentOfItsChild() = positionTest {
        val inner = row(listOf(swatch("end", red, align = AlignmentSchema.Horizontal.End)))
        val outer = column(listOf(inner), side = 140, color = orange)

        with(pixels(outer)) {
            assertEquals(parent().left, boundsOf(red)!!.left)
        }
    }

    @Test
    fun matchParentSizeGivesTheChildTheSizeOfTheBoxWithoutEnlargingIt() = positionTest {
        val sibling = swatch("sibling", green).copy(
            style = style(SizeSchema.Behavior.Horizontal.Fixed(40), SizeSchema.Behavior.Vertical.Fixed(30))
        )
        val tile = box(
            children = listOf(sibling, swatch("scrim", red, matchParentSize = true, wrap = true)),
            color = null,
            side = null
        )

        with(pixels(tile)) {
            val scrim = boundsOf(red)!!

            assertEquals(40, scrim.width)
            assertEquals(30, scrim.height)
        }
    }

    @Test
    fun withoutMatchParentSizeAWrappingChildOfAnEmptyBoxHasNoSize() = positionTest {
        val tile = box(children = listOf(swatch("scrim", red, wrap = true)), color = null, side = null)

        with(pixels(tile)) { assertNull(boundsOf(red)) }
    }

    @Test
    fun matchParentSizeIsIgnoredInAColumn() = positionTest {
        val sibling = swatch("sibling", green).copy(
            style = style(SizeSchema.Behavior.Horizontal.Fixed(40), SizeSchema.Behavior.Vertical.Fixed(30))
        )
        val tile = column(
            children = listOf(sibling, swatch("scrim", red, matchParentSize = true, wrap = true)),
            color = null,
            side = null
        )

        with(pixels(tile)) { assertNull(boundsOf(red)) }
    }
}
