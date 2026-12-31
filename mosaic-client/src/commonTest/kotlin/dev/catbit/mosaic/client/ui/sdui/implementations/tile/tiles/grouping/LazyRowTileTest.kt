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
    fun itFiltersItsChildren() = tileScreenTest {
        filtersItsChildren { term, tiles -> list(Base(tiles), filter = term) }
    }

    @Test
    fun theArrangementSharesTheFreeWidth() = tileScreenTest {
        forEachCase(mapOf(
            ArrangementSchema.Horizontal.Start to listOf("0,0", "20,0"),
            ArrangementSchema.Horizontal.End to listOf("60,0", "80,0"),
            ArrangementSchema.HorizontalOrVertical.Center to listOf("30,0", "50,0"),
            ArrangementSchema.HorizontalOrVertical.SpaceEvenly to listOf("20,0", "60,0"),
            ArrangementSchema.HorizontalOrVertical.SpaceBetween to listOf("0,0", "80,0"),
            ArrangementSchema.HorizontalOrVertical.SpaceAround to listOf("15,0", "65,0"),
            ArrangementSchema.Horizontal.SpacedBy(10, AlignmentSchema.Horizontal.Start) to listOf("0,0", "30,0"),
            ArrangementSchema.Horizontal.SpacedBy(10, AlignmentSchema.Horizontal.End) to listOf("50,0", "80,0")
        )) { (arrangement, expected) ->
            whenever { show(list(twoSquares, arrangement)) }

            then { assertEquals(expected, starts(2), "$arrangement") }
        }
    }

    @Test
    fun theAlignmentPlacesTheChildrenDown() = tileScreenTest {
        forEachCase(mapOf(
            AlignmentSchema.Vertical.Top to "0,0",
            AlignmentSchema.Vertical.Center to "0,40",
            AlignmentSchema.Vertical.Bottom to "0,80"
        )) { (alignment, expected) ->
            whenever { show(list(twoSquares, alignment = alignment)) }

            then { assertEquals(expected, starts(1).single(), "$alignment") }
        }
    }

    @Test
    fun aWeightedItemIsThatFractionOfTheList() = tileScreenTest {
        val half = given { block("i0", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Weight(0.5f), SizeSchema.Behavior.Vertical.Fixed(10))) }

        whenever { show(list(Base(listOf(half, square("i1", 20))))) }

        then { assertEquals(listOf("0,0 50x10", "50,0 20x20"), List(2) { place("i$it") }) }
    }

    @Test
    fun theContentPaddingScrollsWithTheItems() = tileScreenTest {
        given {
            show(list(Base(squares(6))).copy(contentPadding = PaddingSchema(top = 4, end = 30, bottom = 20, start = 10)))
            assertEquals("10,4", starts(1).single())
        }

        whenever { run(scroll(ScrollRowTileEventSchema.Where.End)) }

        then { assertEquals("20,4 50x50", place("i5"), "the last item clears the padding after it") }
    }

    @Test
    fun aReversedListStartsAtTheEndWithItsFirstItem() = tileScreenTest {
        given {
            show(list(Base(squares(6))).copy(reverseLayout = true))
            assertEquals(listOf("50,0", "0,0"), starts(2))
        }

        whenever { run(scroll(ScrollRowTileEventSchema.Where.End)) }

        then { assertEquals("0,0", place("i5").substringBefore(" ")) }
    }

    @Test
    fun itComposesOnlyWhatIsNearTheScreen() = tileScreenTest {
        whenever { show(list(Base(squares(100)))) }

        then {
            assertEquals(true, isShown("i1"))
            assertEquals(false, isShown("i50"))
        }
    }

    @Test
    fun aSwipeScrollsItAndTellsEachChangeOfDirectionOnce() = tileScreenTest {
        val events = given {
            listOf(listener("end", EventTriggers.onScrolled(ScrollDirection.End)), listener("start", EventTriggers.onScrolled(ScrollDirection.Start)))
        }

        given {
            show(list(Base(squares(6), events)))
            node().performTouchInput { swipeLeft() }
            waitForIdle()
            assertTrue(0 !in visibleSquares(6))
            assertEquals<List<Pair<String, Any?>>>(listOf("end" to null), harness.received)
        }

        whenever {
            node().performTouchInput { swipeRight() }
            waitForIdle()
        }

        then {
            assertEquals("0,0", starts(1).single())
            assertEquals(listOf("end", "start"), harness.ran)
        }
    }

    @Test
    fun aChildAddedBeforeTheFirstIsNotAScroll() = tileScreenTest {
        given { show(list(Base(squares(12), scrollListeners))) }

        whenever { run(addAtTheStart("before")) }

        then { assertEquals(emptyList(), harness.ran) }
    }

    @Test
    fun childrenAddedOrRemovedBeforeTheOnesOnTheScreenAreNotAScroll() = tileScreenTest {
        given {
            show(list(Base(squares(12), scrollListeners)))
            run(scroll(ScrollRowTileEventSchema.Where.To(6)))
        }

        val shown = given { visibleSquares(12) }

        given {
            run(addAtTheStart("before"), addAtTheStart("another"))
            run(remove("before"), remove("i0"))
            assertEquals(shown, visibleSquares(12))
            assertEquals(listOf("End"), harness.ran)
        }

        whenever { run(scroll(ScrollRowTileEventSchema.Where.Start)) }

        then { assertEquals(listOf("End", "Start"), harness.ran, "a scroll after them is still told") }
    }

    private val scrollListeners = ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) }

    private fun addAtTheStart(id: String) = AddTilesEventSchema("add", EventTriggers.onClick(), null, TILE, persistentListOf(square(id, 50)), AddTilesEventSchema.InsertionPosition.Start)

    private fun remove(id: String) = RemoveTilesEventSchema("remove", EventTriggers.onClick(), null, TILE, persistentListOf(id))

    @Test
    fun aListTheUserCannotScrollStillObeysCommands() = tileScreenTest {
        given {
            show(list(Base(squares(6))).copy(userScrollEnabled = false))
            node().performTouchInput { swipeLeft() }
            waitForIdle()
            assertEquals("0,0", starts(1).single())
        }

        whenever { run(scroll(ScrollRowTileEventSchema.Where.To(3))) }

        then { assertEquals(listOf(3, 4), visibleSquares(6)) }
    }

    @Test
    fun aCommandScrollsItToAnEndOrToAnItem() = tileScreenTest {
        forEachCase(listOf(false, true)) { smoothly ->
            given { show(list(Base(squares(12)))) }

            val commands = given {
                listOf(
                    scroll(ScrollRowTileEventSchema.Where.End, smoothly) to listOf(10, 11),
                    scroll(ScrollRowTileEventSchema.Where.To(4), smoothly) to listOf(4, 5),
                    scroll(ScrollRowTileEventSchema.Where.Start, smoothly) to listOf(0, 1),
                    scroll(ScrollRowTileEventSchema.Where.End, smoothly, tile = "another") to listOf(0, 1)
                )
            }

            forEachCase(commands) { (command, expected) ->
                whenever { run(command) }

                then { assertEquals(expected, visibleSquares(12)) }
            }
        }
    }

    private fun scroll(where: ScrollRowTileEventSchema.Where, smoothly: Boolean = false, tile: String = TILE) =
        ScrollRowTileEventSchema("scroll", EventTriggers.onClick(), null, tile, where, smoothly)
}
