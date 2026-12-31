package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.graphics.Color
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlowRowTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.toPersistentList

class FlowRowTileTest : PlatformUiTest() {

    private fun flowRow(base: Base, filter: String? = null) = FlowRowTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, filterChildrenByTerm = filter, visibility = base.visibility
    )

    /** Three children of 40 by 20: two in the first line of a tile of 100, one in the second. */
    private val threeInTwoLines = Base(List(3) { block("i$it", 40, 20) })

    @Test
    fun itIsAContainer() = tileScreenTest {
        isAContainer { flowRow(it) }
    }

    @Test
    fun itFiltersItsChildren() = tileScreenTest {
        filtersItsChildren { term, tiles -> flowRow(Base(tiles), term) }
    }

    @Test
    fun aChildThatDoesNotFitStartsALine() = tileScreenTest {
        whenever { show(flowRow(threeInTwoLines)) }

        then { assertEquals(listOf("0,0", "40,0", "0,20"), starts(3)) }
    }

    @Test
    fun theHorizontalArrangementSharesTheWidthEachLineLeaves() = tileScreenTest {
        forEachCase(mapOf(
            ArrangementSchema.Horizontal.Start to listOf("0,0", "40,0", "0,20"),
            ArrangementSchema.Horizontal.End to listOf("20,0", "60,0", "60,20"),
            ArrangementSchema.HorizontalOrVertical.Center to listOf("10,0", "50,0", "30,20"),
            ArrangementSchema.HorizontalOrVertical.SpaceBetween to listOf("0,0", "60,0", "0,20"),
            ArrangementSchema.HorizontalOrVertical.SpaceAround to listOf("5,0", "55,0", "30,20"),
            ArrangementSchema.HorizontalOrVertical.SpaceEvenly to listOf("7,0", "53,0", "30,20"),
            ArrangementSchema.Horizontal.SpacedBy(10, AlignmentSchema.Horizontal.Start) to listOf("0,0", "50,0", "0,20"),
            ArrangementSchema.Horizontal.SpacedBy(10, AlignmentSchema.Horizontal.End) to listOf("10,0", "60,0", "60,20"),
            ArrangementSchema.Horizontal.SpacedBy(30, AlignmentSchema.Horizontal.Start) to listOf("0,0", "0,20", "0,40")
        )) { (arrangement, expected) ->
            whenever { show(flowRow(threeInTwoLines).copy(horizontalArrangement = arrangement)) }

            then { assertEquals(expected, starts(3), "$arrangement") }
        }
    }

    @Test
    fun theVerticalArrangementSharesTheHeightTheLinesLeave() = tileScreenTest {
        forEachCase(mapOf(
            ArrangementSchema.Vertical.Top to listOf("0,0", "40,0", "0,20"),
            ArrangementSchema.Vertical.Bottom to listOf("0,60", "40,60", "0,80"),
            ArrangementSchema.HorizontalOrVertical.Center to listOf("0,30", "40,30", "0,50"),
            ArrangementSchema.HorizontalOrVertical.SpaceBetween to listOf("0,0", "40,0", "0,80"),
            ArrangementSchema.Vertical.SpacedBy(10, AlignmentSchema.Vertical.Top) to listOf("0,0", "40,0", "0,30"),
            ArrangementSchema.Vertical.SpacedBy(10, AlignmentSchema.Vertical.Bottom) to listOf("0,50", "40,50", "0,80")
        )) { (arrangement, expected) ->
            whenever { show(flowRow(threeInTwoLines).copy(verticalArrangement = arrangement)) }

            then { assertEquals(expected, starts(3), "$arrangement") }
        }
    }

    @Test
    fun aLineHoldsNoMoreThanItsMaximumOfChildren() = tileScreenTest {
        given {
            show(flowRow(Base(List(4) { square("i$it", 20) })))
            assertEquals(listOf("0,0", "20,0", "40,0", "60,0"), starts(4), "without a maximum")
        }

        whenever { show(flowRow(Base(List(4) { square("i$it", 20) })).copy(maxItemsInEachRow = 3)) }

        then { assertEquals(listOf("0,0", "20,0", "40,0", "0,20"), starts(4)) }
    }

    @Test
    fun aShorterChildIsAlignedWithinItsLine() = tileScreenTest {
        forEachCase(mapOf(
            null to "40,0",
            AlignmentSchema.Vertical.Top to "40,0",
            AlignmentSchema.Vertical.Center to "40,15",
            AlignmentSchema.Vertical.Bottom to "40,30"
        )) { (alignment, expected) ->
            whenever { show(flowRow(Base(listOf(block("i0", 40, 50), block("i1", 40, 20)))).copy(itemVerticalAlignment = alignment)) }

            then { assertEquals(expected, starts(2).last(), "$alignment") }
        }
    }

    @Test
    fun theOverflowSaysWhatHappensToTheLinesPastTheMaximum() = tileScreenTest {
        val lines = given { List(3) { block("i$it", 100, 20, listOf("#FF0000", "#00FF00", "#0000FF")[it]) } }

        val style = given { sized(SizeSchema.Behavior.Horizontal.Fixed(100), SizeSchema.Behavior.Vertical.Fixed(20)) }

        forEachCase(mapOf(null to false, FlowRowTileSchema.FlowOverflowSchema.Clip to false, FlowRowTileSchema.FlowOverflowSchema.Visible to true)) { (overflow, drawn) ->
            whenever { show(inBox(flowRow(Base(lines, style = style)).copy(maxLines = 1, overflow = overflow))) }

            then { assertEquals(drawn, pixels("root").boundsOf(Color.Blue) != null) }
        }

        case("up to the maximum") {
            whenever { show(flowRow(Base(lines)).copy(maxLines = 2)) }

            then {
                assertEquals(null, pixels().boundsOf(Color.Blue), "the third line")
                assertEquals(listOf(0, 20, 99, 39), pixels().boundsOf(Color.Green), "the second line")
            }
        }
    }

    @Test
    fun aWeightSharesTheLineAndAFilledRowTakesItsHeight() = tileScreenTest {
        val weighted = given { block("i1", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Weight(1f), SizeSchema.Behavior.Vertical.FillRow())) }
        val half = given { block("i2", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Fixed(20), SizeSchema.Behavior.Vertical.FillRow(0.5f))) }

        whenever { show(flowRow(Base(listOf(block("i0", 30, 40), weighted, half))).copy(maxItemsInEachRow = 3)) }

        then { assertEquals(listOf("30x40", "50x40", "20x20"), List(3) { sizeOf("i$it") }) }
    }
}
