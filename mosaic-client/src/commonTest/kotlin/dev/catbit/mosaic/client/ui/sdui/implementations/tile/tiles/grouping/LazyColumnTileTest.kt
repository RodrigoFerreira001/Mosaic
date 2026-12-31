package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.column.ScrollColumnTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.AddTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.RemoveTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnScrolledEventTrigger.ScrollDirection
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyColumnTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

/** What only a list in a parent does is in [LazyListPlacementTest], and paging in [ScrollThresholdTest]. */
@OptIn(ExperimentalTestApi::class)
class LazyColumnTileTest : PlatformUiTest() {

    private fun list(
        base: Base,
        arrangement: ArrangementSchema.Vertical = ArrangementSchema.Vertical.Top,
        alignment: AlignmentSchema.Horizontal = AlignmentSchema.Horizontal.Start,
        filter: String? = null
    ) = LazyColumnTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, filterChildrenByTerm = filter, visibility = base.visibility, arrangement = arrangement, alignment = alignment
    )

    private val twoSquares = Base(listOf(square("i0", 20), square("i1", 20)))

    @Test
    fun itIsAContainerWithOrWithoutAScrollbar() = tileScreenTest {
        isAContainer { list(it) }
        isAContainer { list(it).copy(displayScrollbar = true) }
    }

    @Test
    fun itFiltersItsChildren() = tileScreenTest { filtersItsChildren { term, tiles -> list(Base(tiles), filter = term) } }

    @Test
    fun theArrangementSharesTheFreeHeight() = tileScreenTest {
        mapOf(
            ArrangementSchema.Vertical.Top to listOf("0,0", "0,20"),
            ArrangementSchema.Vertical.Bottom to listOf("0,60", "0,80"),
            ArrangementSchema.HorizontalOrVertical.Center to listOf("0,30", "0,50"),
            ArrangementSchema.HorizontalOrVertical.SpaceEvenly to listOf("0,20", "0,60"),
            ArrangementSchema.HorizontalOrVertical.SpaceBetween to listOf("0,0", "0,80"),
            ArrangementSchema.HorizontalOrVertical.SpaceAround to listOf("0,15", "0,65"),
            ArrangementSchema.Vertical.SpacedBy(10, AlignmentSchema.Vertical.Top) to listOf("0,0", "0,30"),
            ArrangementSchema.Vertical.SpacedBy(10, AlignmentSchema.Vertical.Bottom) to listOf("0,50", "0,80")
        ).forEach { (arrangement, expected) ->
            show(list(twoSquares, arrangement))
            assertEquals(expected, starts(2), "$arrangement")
        }
    }

    @Test
    fun theAlignmentPlacesTheChildrenAcross() = tileScreenTest {
        mapOf(
            AlignmentSchema.Horizontal.Start to "0,0",
            AlignmentSchema.Horizontal.Center to "40,0",
            AlignmentSchema.Horizontal.End to "80,0"
        ).forEach { (alignment, expected) ->
            show(list(twoSquares, alignment = alignment))
            assertEquals(expected, starts(1).single(), "$alignment")
        }
    }

    @Test
    fun aWeightedItemIsThatFractionOfTheList() = tileScreenTest {
        val half = block("i0", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Fixed(10), SizeSchema.Behavior.Vertical.Weight(0.5f)))
        show(list(Base(listOf(half, square("i1", 20)))))
        assertEquals(listOf("0,0 10x50", "0,50 20x20"), List(2) { place("i$it") })
    }

    @Test
    fun theContentPaddingScrollsWithTheItems() = tileScreenTest {
        show(list(Base(squares(6))).copy(contentPadding = PaddingSchema(top = 10, end = 20, bottom = 30, start = 4)))
        assertEquals("4,10", starts(1).single())
        run(scroll(ScrollColumnTileEventSchema.Where.Bottom))
        assertEquals("4,20 50x50", place("i5"), "the last item clears the padding below it")
    }

    @Test
    fun aReversedListStartsAtTheBottomWithItsFirstItem() = tileScreenTest {
        show(list(Base(squares(6))).copy(reverseLayout = true))
        assertEquals(listOf("0,50", "0,0"), starts(2))
        run(scroll(ScrollColumnTileEventSchema.Where.Bottom))
        assertEquals("0,0", place("i5").substringBefore(" "))
    }

    @Test
    fun itComposesOnlyWhatIsNearTheScreen() = tileScreenTest {
        show(list(Base(squares(100))))
        assertEquals(true, isShown("i1"))
        assertEquals(false, isShown("i50"))
    }

    @Test
    fun aSwipeScrollsItAndTellsEachChangeOfDirectionOnce() = tileScreenTest {
        val events = listOf(listener("bottom", EventTriggers.onScrolled(ScrollDirection.Bottom)), listener("top", EventTriggers.onScrolled(ScrollDirection.Top)))
        show(list(Base(squares(6), events)))
        node().performTouchInput { swipeUp() }
        waitForIdle()
        assertTrue(0 !in visibleSquares(6))
        assertEquals<List<Pair<String, Any?>>>(listOf("bottom" to null), harness.received)
        node().performTouchInput { swipeDown() }
        waitForIdle()
        assertEquals("0,0", starts(1).single())
        assertEquals(listOf("bottom", "top"), harness.ran)
    }

    @Test
    fun childrenAddedOrRemovedBeforeTheOnesOnTheScreenAreNotAScroll() = tileScreenTest {
        val events = ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) }
        fun add(id: String) = AddTilesEventSchema("add", EventTriggers.onClick(), null, TILE, persistentListOf(square(id, 50)), AddTilesEventSchema.InsertionPosition.Start)
        fun remove(id: String) = RemoveTilesEventSchema("remove", EventTriggers.onClick(), null, TILE, persistentListOf(id))
        show(list(Base(squares(12), events)))
        run(add("before"))
        assertEquals(emptyList(), harness.ran, "added to a list that did not scroll")

        run(scroll(ScrollColumnTileEventSchema.Where.To(6)))
        assertEquals(listOf("Bottom"), harness.ran)
        val shown = visibleSquares(12)
        run(add("another"))
        run(remove("before"), remove("i0"))
        assertEquals(shown, visibleSquares(12))
        assertEquals(listOf("Bottom"), harness.ran, "added to and removed from a list that did")

        run(scroll(ScrollColumnTileEventSchema.Where.Top))
        assertEquals(listOf("Bottom", "Top"), harness.ran)
    }

    @Test
    fun aListTheUserCannotScrollStillObeysCommands() = tileScreenTest {
        show(list(Base(squares(6))).copy(userScrollEnabled = false))
        node().performTouchInput { swipeUp() }
        waitForIdle()
        assertEquals("0,0", starts(1).single())
        run(scroll(ScrollColumnTileEventSchema.Where.To(3)))
        assertEquals(listOf(3, 4), visibleSquares(6))
    }

    @Test
    fun aCommandScrollsItToAnEndOrToAnItem() = tileScreenTest {
        listOf(false, true).forEach { smoothly ->
            show(list(Base(squares(12))))
            run(scroll(ScrollColumnTileEventSchema.Where.Bottom, smoothly))
            assertEquals(listOf(10, 11), visibleSquares(12), "to the bottom, smoothly: $smoothly")
            run(scroll(ScrollColumnTileEventSchema.Where.To(4), smoothly))
            assertEquals(listOf(4, 5), visibleSquares(12), "to an item, smoothly: $smoothly")
            run(scroll(ScrollColumnTileEventSchema.Where.Top, smoothly))
            assertEquals(listOf(0, 1), visibleSquares(12), "to the top, smoothly: $smoothly")
            run(scroll(ScrollColumnTileEventSchema.Where.Bottom, smoothly, tile = "another"))
            assertEquals(listOf(0, 1), visibleSquares(12), "a command to another tile")
        }
    }

    private fun scroll(where: ScrollColumnTileEventSchema.Where, smoothly: Boolean = false, tile: String = TILE) =
        ScrollColumnTileEventSchema("scroll", EventTriggers.onClick(), null, tile, where, smoothly)
}
