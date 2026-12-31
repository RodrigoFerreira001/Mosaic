package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.graphics.Color
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.toPersistentList

class BoxTileTest : PlatformUiTest() {

    private fun box(base: Base, alignment: AlignmentSchema.TwoDimensional = AlignmentSchema.TwoDimensional.TopStart) = BoxTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, visibility = base.visibility, alignment = alignment
    )

    @Test
    fun itIsAContainer() = tileScreenTest {
        isAContainer { box(it) }
    }

    @Test
    fun theAlignmentPlacesEveryChild() = tileScreenTest {
        forEachCase(mapOf(
            AlignmentSchema.TwoDimensional.TopStart to listOf("0,0", "0,0"),
            AlignmentSchema.TwoDimensional.TopCenter to listOf("40,0", "30,0"),
            AlignmentSchema.TwoDimensional.TopEnd to listOf("80,0", "60,0"),
            AlignmentSchema.TwoDimensional.CenterStart to listOf("0,40", "0,30"),
            AlignmentSchema.TwoDimensional.Center to listOf("40,40", "30,30"),
            AlignmentSchema.TwoDimensional.CenterEnd to listOf("80,40", "60,30"),
            AlignmentSchema.TwoDimensional.BottomStart to listOf("0,80", "0,60"),
            AlignmentSchema.TwoDimensional.BottomCenter to listOf("40,80", "30,60"),
            AlignmentSchema.TwoDimensional.BottomEnd to listOf("80,80", "60,60")
        )) { (alignment, expected) ->
            whenever { show(box(Base(listOf(square("i0", 20), square("i1", 40))), alignment)) }

            then { assertEquals(expected, starts(2), "$alignment") }
        }
    }

    @Test
    fun aChildPlacesItselfRegardlessOfTheAlignmentOfTheBox() = tileScreenTest {
        val own = given { block("i0", 20, 20, style = fixedStyle(20, 20).copy(align = AlignmentSchema.TwoDimensional.TopEnd)) }

        whenever { show(box(Base(listOf(own, square("i1", 20))), AlignmentSchema.TwoDimensional.BottomStart)) }

        then { assertEquals(listOf("80,0", "0,80"), starts(2)) }
    }

    @Test
    fun aChildCannotPlaceItselfTheWayAnotherParentAllows() = tileScreenTest {
        forEachCase(listOf(AlignmentSchema.Horizontal.End, AlignmentSchema.Vertical.Bottom)) { align ->
            whenever { show(box(Base(listOf(block("i0", 20, 20, style = fixedStyle(20, 20).copy(align = align)))))) }

            then { assertEquals("0,0 20x20", place("i0"), "$align") }
        }
    }

    @Test
    fun aLaterChildCoversAnEarlierOne() = tileScreenTest {
        given {
            show(box(Base(listOf(square("i0", 40, "#FF0000"), square("i1", 20, "#0000FF")))))
            assertEquals(listOf(0, 0, 19, 19), pixels().boundsOf(Color.Blue))
            assertEquals(Color.Red, pixels()[30, 30])
        }

        whenever { show(box(Base(listOf(square("i1", 20, "#0000FF"), square("i0", 40, "#FF0000"))))) }

        then { assertEquals(null, pixels().boundsOf(Color.Blue)) }
    }

    @Test
    fun itWrapsItsLargestChildWhichAChildCanMatch() = tileScreenTest {
        val match = given { block("i0", 0, 0, style = sized().copy(matchParentSize = true)) }

        given {
            show(box(Base(listOf(match, block("i1", 70, 30), block("i2", 20, 50)), style = sized())))
            assertEquals("70x50", sizeOf(TILE))
            assertEquals("70x50", sizeOf("i0"))
        }

        whenever { show(box(Base(listOf(match), style = sized()))) }

        then { assertEquals("0x0", sizeOf(TILE), "a child that matches its box does not give it a size") }
    }
}
