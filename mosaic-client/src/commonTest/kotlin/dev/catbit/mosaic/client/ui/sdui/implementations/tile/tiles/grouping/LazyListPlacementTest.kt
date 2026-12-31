package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.test.TestCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** A lazy list obeys its own style in its parent like any other container, with a scrollbar and without. */
class LazyListPlacementTest : PlatformUiTest() {

    @Test
    fun aWeightedListLeavesTheRestOfTheParentToItsSiblings() = eachList { list ->
        given {
            show(inColumn(list.weighted(vertical = true), square("after")))
            assertEquals("0,0 200x150", place(TILE))
            assertEquals("0,150 50x50", place("after"))
        }

        whenever { show(inRow(list.weighted(vertical = false), square("after"))) }

        then {
            assertEquals("0,0 150x200", place(TILE))
            assertEquals("150,0 50x50", place("after"))
        }
    }

    @Test
    fun aListAlignsItselfInsideABox() = eachList { list ->
        val aligned = given { { align: AlignmentSchema -> list(fixedStyle(80, 80).copy(align = align), squares(2)) } }

        whenever { show(inBox(aligned(AlignmentSchema.TwoDimensional.BottomEnd))) }

        then { assertEquals("120,120 80x80", place(TILE)) }
    }

    @Test
    fun aListAlignsItselfInsideAColumn() = eachList { list ->
        val aligned = given { { align: AlignmentSchema -> list(fixedStyle(80, 80).copy(align = align), squares(2)) } }

        whenever { show(inColumn(aligned(AlignmentSchema.Horizontal.End))) }

        then { assertEquals("120,0 80x80", place(TILE)) }
    }

    @Test
    fun aListAlignsItselfInsideARow() = eachList { list ->
        val aligned = given { { align: AlignmentSchema -> list(fixedStyle(80, 80).copy(align = align), squares(2)) } }

        whenever { show(inRow(aligned(AlignmentSchema.Vertical.Bottom))) }

        then { assertEquals("0,120 80x80", place(TILE)) }
    }

    @Test
    fun aListMatchesTheSizeOfItsBoxWithoutChangingIt() = eachList { list ->
        val wrap = given { StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)) }

        whenever {
            show(inBox(inBox(square("sibling", side = 90), list(fixedStyle(10, 10).copy(matchParentSize = true), squares(5)), id = "inner", style = wrap)))
        }

        then {
            assertEquals("0,0 90x90", place("inner"))
            assertEquals("0,0 90x90", place(TILE))
        }
    }

    @Test
    fun aListIsDrawnInTheOrderOfItsZIndex() = eachList { list ->
        val red = given { fixedStyle(100, 100).copy(background = BackgroundSchema.SolidColor(ColorSchema.Hex("#FF0000"))) }
        val over = given { square("over", side = 100, color = "#0000FF") }

        given {
            show(inBox(list(red, emptyList()), over))
            assertEquals(Color.Blue, pixels("root").at(50, 50))
        }

        whenever { show(inBox(list(red.copy(zIndex = 1f), emptyList()), over)) }

        then { assertEquals(Color.Red, pixels("root").at(50, 50)) }
    }

    @Test
    fun aWrappingListIsAsBigAsItsItems() = eachList { list ->
        val wrap = given { StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)) }

        whenever { show(inColumn(list(wrap, squares(1)), square("after"))) }

        then {
            assertEquals("0,0 50x50", place(TILE))
            assertEquals("0,50 50x50", place("after"))
        }
    }

    @Test
    fun theScrollbarOfAColumnIsAtItsEndInsideTheMarginAndOverThePadding() = tileScreenTest {
        whenever { show(inBox(column(spaced, squares(10, color = null), scrollbar = true))) }

        then {
            assertEquals("30,30 50x50", place("i0"))
            assertEquals(112..119, pixels("root").inkColumns())
        }
    }

    @Test
    fun theScrollbarOfARowIsAtItsBottomInsideTheMarginAndOverThePadding() = tileScreenTest {
        whenever { show(inBox(row(spaced, squares(10, color = null), scrollbar = true))) }

        then {
            assertEquals("30,30 50x50", place("i0"))
            assertEquals(112..119, pixels("root").inkRows())
        }
    }

    private val spaced = fixedStyle(100, 100).copy(margin = MarginSchema(20, 20, 20, 20), padding = PaddingSchema(10, 10, 10, 10))

    @Test
    fun theScrollbarHidesWithTheList() = tileScreenTest {
        forEachCase(mapOf("column" to ::column, "row" to ::row)) { (_, list) ->
            fun screen(visibility: TileSchema.Visibility) = inBox(list(fixedStyle(100, 100), squares(10, color = null), true, visibility, null, null, null, null))

            given {
                show(screen(TileSchema.Visibility.VISIBLE))
                assertNotEquals(IntRange.EMPTY, pixels("root").inkRows())
            }

            forEachCase(listOf(TileSchema.Visibility.INVISIBLE, TileSchema.Visibility.GONE)) { hidden ->
                whenever { show(screen(hidden)) }

                then { assertEquals(IntRange.EMPTY, pixels("root").inkRows()) }
            }
        }
    }

    @Test
    fun theThumbOfAReversedColumnStartsAtTheBottom() = tileScreenTest {
        given {
            show(inBox(column(fixedStyle(100, 100), squares(10, color = null), scrollbar = true)))
            assertEquals(0, pixels("root").inkRows().first)
        }

        whenever { show(inBox(column(fixedStyle(100, 100), squares(10, color = null), scrollbar = true, reverse = true))) }

        then {
            assertEquals(99, pixels("root").inkRows().last)
            assertTrue(pixels("root").inkRows().first > 0)
        }
    }

    @Test
    fun theThumbOfAReversedRowStartsAtTheEnd() = tileScreenTest {
        given {
            show(inBox(row(fixedStyle(100, 100), squares(10, color = null), scrollbar = true)))
            assertEquals(0, pixels("root").inkColumns().first)
        }

        whenever { show(inBox(row(fixedStyle(100, 100), squares(10, color = null), scrollbar = true, reverse = true))) }

        then {
            assertEquals(99, pixels("root").inkColumns().last)
            assertTrue(pixels("root").inkColumns().first > 0)
        }
    }

    private fun PixelMap.isInk(x: Int, y: Int) = this[x, y] != this[width - 1, height - 1]

    private fun PixelMap.inkColumns() = (0 until width).filter { x -> (0 until height).any { y -> isInk(x, y) } }.range()

    private fun PixelMap.inkRows() = (0 until height).filter { y -> (0 until width).any { x -> isInk(x, y) } }.range()

    private fun List<Int>.range() = if (isEmpty()) IntRange.EMPTY else first()..last()

    private fun ((StyleSchema, List<TileSchema>) -> TileSchema).weighted(vertical: Boolean) = this(
        if (vertical) StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Weight(1f)))
        else StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Weight(1f), SizeSchema.Behavior.Vertical.Fill())),
        squares(20)
    )

    private fun eachList(check: suspend TestCase<TileScreen>.((StyleSchema, List<TileSchema>) -> TileSchema) -> Unit) = tileScreenTest {
        forEachCase(listOf("column" to false, "row" to false, "column" to true, "row" to true)) { (list, scrollbar) ->
            check { style, tiles -> if (list == "column") column(style, tiles, scrollbar) else row(style, tiles, scrollbar) }
        }
    }
}
