package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PagerTileSchema.PageSizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.VerticalPagerTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.toPersistentList

@OptIn(ExperimentalTestApi::class)
class VerticalPagerTileTest : PlatformUiTest() {

    private fun pager(base: Base) = VerticalPagerTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, visibility = base.visibility
    )

    /** Three pages that fill theirs. */
    private val filling = Base(List(3) { block("i$it", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fill())) })

    @Test
    fun itIsAContainerThatIgnoresTaps() = tileScreenTest {
        isAContainer(Gestures.ONLY_LONG_PRESS) { pager(it) }
    }

    @Test
    fun itTellsEachPageItIsOn() = tileScreenTest {
        tellsEachPageItIsOn({ node().performTouchInput { swipeUp(startY = 80f, endY = 20f) } }, { (it as VerticalPagerTileSchema).copy(userScrollEnabled = false) }) { pager(it) }
    }

    @Test
    fun aPageFillsItUnlessItHasASizeOfItsOwn() = tileScreenTest {
        given {
            show(pager(filling))
            assertEquals("0,0 100x100", place("i0"))
            assertEquals(false, isShown("i1"), "only the page on the screen is composed")
        }

        whenever { show(pager(filling).copy(pageSize = PageSizeSchema.Fixed(40))) }

        then { assertEquals(listOf("0,0 100x40", "0,40 100x40", "0,80 100x40"), List(3) { place("i$it") }) }
    }

    @Test
    fun theSpacingSeparatesThePages() = tileScreenTest {
        whenever { show(pager(filling).copy(pageSize = PageSizeSchema.Fixed(40), pageSpacing = 10)) }

        then { assertEquals(listOf("0,0 100x40", "0,50 100x40"), List(2) { place("i$it") }) }
    }

    @Test
    fun theContentPaddingShrinksThePagesAndShowsTheNextOne() = tileScreenTest {
        whenever { show(pager(filling).copy(contentPadding = 15)) }

        then { assertEquals(listOf("0,15 100x70", "0,85 100x70"), List(2) { place("i$it") }) }
    }

    @Test
    fun pagesBeyondTheViewportStayComposed() = tileScreenTest {
        forEachCase(listOf(0, 1, 2)) { count ->
            whenever { show(pager(filling).copy(beyondViewportPageCount = count)) }

            then { assertEquals(List(3) { it <= count }, List(3) { isShown("i$it") }, "$count beyond") }
        }
    }

    @Test
    fun aNarrowerPageIsAlignedAcross() = tileScreenTest {
        forEachCase(mapOf(null to "40,0", AlignmentSchema.Horizontal.Start to "0,0", AlignmentSchema.Horizontal.Center to "40,0", AlignmentSchema.Horizontal.End to "80,0")) { (alignment, expected) ->
            whenever { show(pager(Base(listOf(square("i0", 20)))).copy(horizontalAlignment = alignment)) }

            then { assertEquals(expected, starts(1).single(), "$alignment") }
        }
    }

    @Test
    fun aReversedPagerStartsAtItsFirstPageOnTheOtherSide() = tileScreenTest {
        whenever { show(pager(filling).copy(pageSize = PageSizeSchema.Fixed(40), reverseLayout = true)) }

        then { assertEquals(listOf("0,60", "0,20"), starts(2)) }
    }
}
