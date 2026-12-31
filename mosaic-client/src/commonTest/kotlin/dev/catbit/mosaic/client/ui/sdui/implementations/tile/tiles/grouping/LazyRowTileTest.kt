package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.row.ScrollRowTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.AddTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.RemoveTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnScrolledEventTrigger.ScrollDirection
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyRowTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

/** What only a list in a parent does is in [LazyListPlacementTest], and paging in [ScrollThresholdTest]. */
@OptIn(ExperimentalTestApi::class)
class LazyRowTileTest : PlatformUiTest() {

    private fun list(
        base: Base,
        arrangement: ArrangementSchema.Horizontal = ArrangementSchema.Horizontal.Start,
        alignment: AlignmentSchema.Vertical = AlignmentSchema.Vertical.Top,
        filter: String? = null
    ) = LazyRowTileSchema(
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
    fun theArrangementSharesTheFreeWidth() = tileScreenTest {
        mapOf(
            ArrangementSchema.Horizontal.Start to listOf("0,0", "20,0"),
            ArrangementSchema.Horizontal.End to listOf("60,0", "80,0"),
            ArrangementSchema.HorizontalOrVertical.Center to listOf("30,0", "50,0"),
            ArrangementSchema.HorizontalOrVertical.SpaceEvenly to listOf("20,0", "60,0"),
            ArrangementSchema.HorizontalOrVertical.SpaceBetween to listOf("0,0", "80,0"),
            ArrangementSchema.HorizontalOrVertical.SpaceAround to listOf("15,0", "65,0"),
            ArrangementSchema.Horizontal.SpacedBy(10, AlignmentSchema.Horizontal.Start) to listOf("0,0", "30,0"),
            ArrangementSchema.Horizontal.SpacedBy(10, AlignmentSchema.Horizontal.End) to listOf("50,0", "80,0")
        ).forEach { (arrangement, expected) ->
            show(list(twoSquares, arrangement))
            assertEquals(expected, starts(2), "$arrangement")
        }
    }

    @Test
    fun theAlignmentPlacesTheChildrenDown() = tileScreenTest {
        mapOf(
            AlignmentSchema.Vertical.Top to "0,0",
            AlignmentSchema.Vertical.Center to "0,40",
            AlignmentSchema.Vertical.Bottom to "0,80"
        ).forEach { (alignment, expected) ->
            show(list(twoSquares, alignment = alignment))
            assertEquals(expected, starts(1).single(), "$alignment")
        }
    }

    @Test
    fun aWeightedItemIsThatFractionOfTheList() = tileScreenTest {
        val half = block("i0", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Weight(0.5f), SizeSchema.Behavior.Vertical.Fixed(10)))
        show(list(Base(listOf(half, square("i1", 20)))))
        assertEquals(listOf("0,0 50x10", "50,0 20x20"), List(2) { place("i$it") })
    }

    @Test
    fun theContentPaddingScrollsWithTheItems() = tileScreenTest {
        show(list(Base(squares(6))).copy(contentPadding = PaddingSchema(top = 4, end = 30, bottom = 20, start = 10)))
        assertEquals("10,4", starts(1).single())
        run(scroll(ScrollRowTileEventSchema.Where.End))
        assertEquals("20,4 50x50", place("i5"), "the last item clears the padding after it")
    }

    @Test
    fun aReversedListStartsAtTheEndWithItsFirstItem() = tileScreenTest {
        show(list(Base(squares(6))).copy(reverseLayout = true))
        assertEquals(listOf("50,0", "0,0"), starts(2))
        run(scroll(ScrollRowTileEventSchema.Where.End))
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
        val events = listOf(listener("end", EventTriggers.onScrolled(ScrollDirection.End)), listener("start", EventTriggers.onScrolled(ScrollDirection.Start)))
        show(list(Base(squares(6), events)))
        node().performTouchInput { swipeLeft() }
        waitForIdle()
        assertTrue(0 !in visibleSquares(6))
        assertEquals<List<Pair<String, Any?>>>(listOf("end" to null), harness.received)
        node().performTouchInput { swipeRight() }
        waitForIdle()
        assertEquals("0,0", starts(1).single())
        assertEquals(listOf("end", "start"), harness.ran)
    }

    @Test
    fun childrenAddedOrRemovedBeforeTheOnesOnTheScreenAreNotAScroll() = tileScreenTest {
        val events = ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) }
        fun add(id: String) = AddTilesEventSchema("add", EventTriggers.onClick(), null, TILE, persistentListOf(square(id, 50)), AddTilesEventSchema.InsertionPosition.Start)
        fun remove(id: String) = RemoveTilesEventSchema("remove", EventTriggers.onClick(), null, TILE, persistentListOf(id))
        show(list(Base(squares(12), events)))
        run(add("before"))
        assertEquals(emptyList(), harness.ran, "added to a list that did not scroll")

        run(scroll(ScrollRowTileEventSchema.Where.To(6)))
        assertEquals(listOf("End"), harness.ran)
        val shown = visibleSquares(12)
        run(add("another"))
        run(remove("before"), remove("i0"))
        assertEquals(shown, visibleSquares(12))
        assertEquals(listOf("End"), harness.ran, "added to and removed from a list that did")

        run(scroll(ScrollRowTileEventSchema.Where.Start))
        assertEquals(listOf("End", "Start"), harness.ran)
    }

    @Test
    fun aListTheUserCannotScrollStillObeysCommands() = tileScreenTest {
        show(list(Base(squares(6))).copy(userScrollEnabled = false))
        node().performTouchInput { swipeLeft() }
        waitForIdle()
        assertEquals("0,0", starts(1).single())
        run(scroll(ScrollRowTileEventSchema.Where.To(3)))
        assertEquals(listOf(3, 4), visibleSquares(6))
    }

    @Test
    fun aCommandScrollsItToAnEndOrToAnItem() = tileScreenTest {
        listOf(false, true).forEach { smoothly ->
            show(list(Base(squares(12))))
            run(scroll(ScrollRowTileEventSchema.Where.End, smoothly))
            assertEquals(listOf(10, 11), visibleSquares(12), "to the end, smoothly: $smoothly")
            run(scroll(ScrollRowTileEventSchema.Where.To(4), smoothly))
            assertEquals(listOf(4, 5), visibleSquares(12), "to an item, smoothly: $smoothly")
            run(scroll(ScrollRowTileEventSchema.Where.Start, smoothly))
            assertEquals(listOf(0, 1), visibleSquares(12), "to the start, smoothly: $smoothly")
            run(scroll(ScrollRowTileEventSchema.Where.End, smoothly, tile = "another"))
            assertEquals(listOf(0, 1), visibleSquares(12), "a command to another tile")
        }
    }

    private fun scroll(where: ScrollRowTileEventSchema.Where, smoothly: Boolean = false, tile: String = TILE) =
        ScrollRowTileEventSchema("scroll", EventTriggers.onClick(), null, tile, where, smoothly)
}
