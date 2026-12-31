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
    fun itFiltersItsChildren() = tileScreenTest {
        filtersItsChildren { term, tiles -> list(Base(tiles), filter = term) }
    }

    @Test
    fun theArrangementSharesTheFreeHeight() = tileScreenTest {
        forEachCase(mapOf(
            ArrangementSchema.Vertical.Top to listOf("0,0", "0,20"),
            ArrangementSchema.Vertical.Bottom to listOf("0,60", "0,80"),
            ArrangementSchema.HorizontalOrVertical.Center to listOf("0,30", "0,50"),
            ArrangementSchema.HorizontalOrVertical.SpaceEvenly to listOf("0,20", "0,60"),
            ArrangementSchema.HorizontalOrVertical.SpaceBetween to listOf("0,0", "0,80"),
            ArrangementSchema.HorizontalOrVertical.SpaceAround to listOf("0,15", "0,65"),
            ArrangementSchema.Vertical.SpacedBy(10, AlignmentSchema.Vertical.Top) to listOf("0,0", "0,30"),
            ArrangementSchema.Vertical.SpacedBy(10, AlignmentSchema.Vertical.Bottom) to listOf("0,50", "0,80")
        )) { (arrangement, expected) ->
            whenever { show(list(twoSquares, arrangement)) }

            then { assertEquals(expected, starts(2), "$arrangement") }
        }
    }

    @Test
    fun theAlignmentPlacesTheChildrenAcross() = tileScreenTest {
        forEachCase(mapOf(
            AlignmentSchema.Horizontal.Start to "0,0",
            AlignmentSchema.Horizontal.Center to "40,0",
            AlignmentSchema.Horizontal.End to "80,0"
        )) { (alignment, expected) ->
            whenever { show(list(twoSquares, alignment = alignment)) }

            then { assertEquals(expected, starts(1).single(), "$alignment") }
        }
    }

    @Test
    fun aWeightedItemIsThatFractionOfTheList() = tileScreenTest {
        val half = given { block("i0", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Fixed(10), SizeSchema.Behavior.Vertical.Weight(0.5f))) }

        whenever { show(list(Base(listOf(half, square("i1", 20))))) }

        then { assertEquals(listOf("0,0 10x50", "0,50 20x20"), List(2) { place("i$it") }) }
    }

    @Test
    fun theContentPaddingScrollsWithTheItems() = tileScreenTest {
        given {
            show(list(Base(squares(6))).copy(contentPadding = PaddingSchema(top = 10, end = 20, bottom = 30, start = 4)))
            assertEquals("4,10", starts(1).single())
        }

        whenever { run(scroll(ScrollColumnTileEventSchema.Where.Bottom)) }

        then { assertEquals("4,20 50x50", place("i5"), "the last item clears the padding below it") }
    }

    @Test
    fun aReversedListStartsAtTheBottomWithItsFirstItem() = tileScreenTest {
        given {
            show(list(Base(squares(6))).copy(reverseLayout = true))
            assertEquals(listOf("0,50", "0,0"), starts(2))
        }

        whenever { run(scroll(ScrollColumnTileEventSchema.Where.Bottom)) }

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
            listOf(listener("bottom", EventTriggers.onScrolled(ScrollDirection.Bottom)), listener("top", EventTriggers.onScrolled(ScrollDirection.Top)))
        }

        given {
            show(list(Base(squares(6), events)))
            node().performTouchInput { swipeUp() }
            waitForIdle()
            assertTrue(0 !in visibleSquares(6))
            assertEquals<List<Pair<String, Any?>>>(listOf("bottom" to null), harness.received)
        }

        whenever {
            node().performTouchInput { swipeDown() }
            waitForIdle()
        }

        then {
            assertEquals("0,0", starts(1).single())
            assertEquals(listOf("bottom", "top"), harness.ran)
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
            run(scroll(ScrollColumnTileEventSchema.Where.To(6)))
        }

        val shown = given { visibleSquares(12) }

        given {
            run(addAtTheStart("before"), addAtTheStart("another"))
            run(remove("before"), remove("i0"))
            assertEquals(shown, visibleSquares(12))
            assertEquals(listOf("Bottom"), harness.ran)
        }

        whenever { run(scroll(ScrollColumnTileEventSchema.Where.Top)) }

        then { assertEquals(listOf("Bottom", "Top"), harness.ran, "a scroll after them is still told") }
    }

    private val scrollListeners = ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) }

    private fun addAtTheStart(id: String) = AddTilesEventSchema("add", EventTriggers.onClick(), null, TILE, persistentListOf(square(id, 50)), AddTilesEventSchema.InsertionPosition.Start)

    private fun remove(id: String) = RemoveTilesEventSchema("remove", EventTriggers.onClick(), null, TILE, persistentListOf(id))

    @Test
    fun aListTheUserCannotScrollStillObeysCommands() = tileScreenTest {
        given {
            show(list(Base(squares(6))).copy(userScrollEnabled = false))
            node().performTouchInput { swipeUp() }
            waitForIdle()
            assertEquals("0,0", starts(1).single())
        }

        whenever { run(scroll(ScrollColumnTileEventSchema.Where.To(3))) }

        then { assertEquals(listOf(3, 4), visibleSquares(6)) }
    }

    @Test
    fun aCommandScrollsItToAnEndOrToAnItem() = tileScreenTest {
        forEachCase(listOf(false, true)) { smoothly ->
            given { show(list(Base(squares(12)))) }

            val commands = given {
                listOf(
                    scroll(ScrollColumnTileEventSchema.Where.Bottom, smoothly) to listOf(10, 11),
                    scroll(ScrollColumnTileEventSchema.Where.To(4), smoothly) to listOf(4, 5),
                    scroll(ScrollColumnTileEventSchema.Where.Top, smoothly) to listOf(0, 1),
                    scroll(ScrollColumnTileEventSchema.Where.Bottom, smoothly, tile = "another") to listOf(0, 1)
                )
            }

            forEachCase(commands) { (command, expected) ->
                whenever { run(command) }

                then { assertEquals(expected, visibleSquares(12)) }
            }
        }
    }

    private fun scroll(where: ScrollColumnTileEventSchema.Where, smoothly: Boolean = false, tile: String = TILE) =
        ScrollColumnTileEventSchema("scroll", EventTriggers.onClick(), null, tile, where, smoothly)
}
