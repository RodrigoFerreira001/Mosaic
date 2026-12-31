package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.column.ScrollColumnTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update.UpdateData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnScrolledEventTrigger.ScrollDirection
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@OptIn(ExperimentalTestApi::class)
class ColumnTileTest : PlatformUiTest() {

    private fun column(
        base: Base,
        arrangement: ArrangementSchema.Vertical = ArrangementSchema.Vertical.Top,
        alignment: AlignmentSchema.Horizontal = AlignmentSchema.Horizontal.Start,
        filter: String? = null
    ) = ColumnTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, filterChildrenByTerm = filter, visibility = base.visibility, arrangement = arrangement, alignment = alignment
    )

    private val twoSquares = Base(listOf(square("i0", 20), square("i1", 20)))

    @Test
    fun itIsAContainer() = tileScreenTest {
        isAContainer { column(it) }

        isAContainer { column(it).copy(scrollable = true) }
    }

    @Test
    fun itFiltersItsChildren() = tileScreenTest {
        filtersItsChildren { term, tiles -> column(Base(tiles), filter = term) }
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
            ArrangementSchema.Vertical.SpacedBy(10, AlignmentSchema.Vertical.Center) to listOf("0,25", "0,55"),
            ArrangementSchema.Vertical.SpacedBy(10, AlignmentSchema.Vertical.Bottom) to listOf("0,50", "0,80")
        )) { (arrangement, expected) ->
            whenever { show(column(twoSquares, arrangement)) }

            then { assertEquals(expected, starts(2), "$arrangement") }
        }
    }

    @Test
    fun theAlignmentPlacesTheChildrenAcrossUnlessOnePlacesItself() = tileScreenTest {
        val table = given {
            mapOf(
                AlignmentSchema.Horizontal.Start to "0,0",
                AlignmentSchema.Horizontal.Center to "40,0",
                AlignmentSchema.Horizontal.End to "80,0"
            )
        }

        forEachCase(table) { (alignment, expected) ->
            whenever { show(column(twoSquares, alignment = alignment)) }

            then { assertEquals(expected, starts(1).single()) }
        }

        case("a child that places itself") {
            val own = given { block("i0", 20, 20, style = fixedStyle(20, 20).copy(align = AlignmentSchema.Horizontal.End)) }

            whenever { show(column(Base(listOf(own, square("i1", 20))))) }

            then { assertEquals(listOf("80,0", "0,20"), starts(2)) }
        }
    }

    @Test
    fun aChildCannotPlaceItselfTheWayAnotherParentAllows() = tileScreenTest {
        forEachCase(listOf(AlignmentSchema.Vertical.Bottom, AlignmentSchema.TwoDimensional.BottomEnd)) { align ->
            whenever { show(column(Base(listOf(block("i0", 20, 20, style = fixedStyle(20, 20).copy(align = align, matchParentSize = true)))))) }

            then { assertEquals("0,0 20x20", place("i0"), "$align") }
        }
    }

    @Test
    fun weightsShareTheHeightTheOthersLeave() = tileScreenTest {
        fun TileScreen.weighted(id: String, weight: Float) = block(id, 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Fixed(10), SizeSchema.Behavior.Vertical.Weight(weight)))

        whenever { show(column(Base(listOf(square("i0", 20), weighted("i1", 1f), weighted("i2", 3f))))) }

        then { assertEquals(listOf("0,0 20x20", "0,20 10x20", "0,40 10x60"), List(3) { place("i$it") }) }
    }

    @Test
    fun itDoesNotScrollUnlessTold() = tileScreenTest {
        val events = given {
            listOf(listener("bottom", EventTriggers.onScrolled(ScrollDirection.Bottom)), listener("top", EventTriggers.onScrolled(ScrollDirection.Top)))
        }

        given { show(column(Base(squares(6), events))) }

        whenever {
            node().performTouchInput { swipeUp() }
            waitForIdle()
        }

        then {
            assertEquals("0,0", starts(1).single())
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun onceToldItScrollsAndTellsTheDirection() = tileScreenTest {
        val events = given {
            listOf(listener("bottom", EventTriggers.onScrolled(ScrollDirection.Bottom)), listener("top", EventTriggers.onScrolled(ScrollDirection.Top)))
        }

        given {
            show(column(Base(squares(6), events)))
            node().performTouchInput { swipeUp() }
            waitForIdle()
        }

        whenever {
            update("scrollable" to true)
            node().performTouchInput { swipeUp() }
            waitForIdle()
        }

        then {
            assertTrue(0 !in visibleSquares(6), "a swipe scrolls it: ${visibleSquares(6)}")
            assertEquals<List<Pair<String, Any?>>>(listOf("bottom" to null), harness.received)
        }
    }

    @Test
    fun scrollingBackTellsTheOtherDirection() = tileScreenTest {
        val events = given {
            listOf(listener("bottom", EventTriggers.onScrolled(ScrollDirection.Bottom)), listener("top", EventTriggers.onScrolled(ScrollDirection.Top)))
        }

        given {
            show(column(Base(squares(6), events)))
            node().performTouchInput { swipeUp() }
            waitForIdle()
            update("scrollable" to true)
            node().performTouchInput { swipeUp() }
            waitForIdle()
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
    fun aCommandToOneThatDoesNotScrollMovesNothingAndTellsNothing() = tileScreenTest {
        val events = given { ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) } }

        given {
            show(column(Base(squares(6), events)))
            run(scroll(ScrollColumnTileEventSchema.Where.Bottom))
            assertEquals("0,0", starts(1).single())
            assertEquals(emptyList(), harness.ran)
        }

        whenever { update("scrollable" to true) }

        then { assertEquals("0,0", starts(1).single(), "it starts at its first child when it becomes scrollable") }
    }

    @Test
    fun movementsTheSameWayAreToldOnce() = tileScreenTest {
        val events = given { ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) } }

        given { show(column(Base(squares(6), events)).copy(scrollable = true)) }

        whenever {
            run(scroll(ScrollColumnTileEventSchema.Where.To(50)), scroll(ScrollColumnTileEventSchema.Where.To(100), smoothly = true))
            node().performTouchInput { swipeUp() }
            waitForIdle()
        }

        then { assertEquals(listOf("Bottom"), harness.ran, "three movements the same way") }
    }

    @Test
    fun aCommandToWhereItAlreadyIsTellsNothing() = tileScreenTest {
        val events = given { ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) } }

        given {
            show(column(Base(squares(6), events)).copy(scrollable = true))
            run(scroll(ScrollColumnTileEventSchema.Where.To(50)), scroll(ScrollColumnTileEventSchema.Where.To(100), smoothly = true))
            node().performTouchInput { swipeUp() }
            waitForIdle()
        }

        whenever { run(scroll(ScrollColumnTileEventSchema.Where.Bottom)) }

        then { assertEquals(listOf("Bottom"), harness.ran, "a command to where it already is") }
    }

    @Test
    fun aChangeOfDirectionIsTold() = tileScreenTest {
        val events = given { ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) } }

        given {
            show(column(Base(squares(6), events)).copy(scrollable = true))
            run(scroll(ScrollColumnTileEventSchema.Where.To(50)), scroll(ScrollColumnTileEventSchema.Where.To(100), smoothly = true))
            node().performTouchInput { swipeUp() }
            waitForIdle()
            run(scroll(ScrollColumnTileEventSchema.Where.Bottom))
        }

        whenever { run(scroll(ScrollColumnTileEventSchema.Where.To(100)), scroll(ScrollColumnTileEventSchema.Where.Top, smoothly = true)) }

        then { assertEquals(listOf("Bottom", "Top"), harness.ran) }
    }

    @Test
    fun goingBackToTheFirstDirectionIsToldAgain() = tileScreenTest {
        val events = given { ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) } }

        given {
            show(column(Base(squares(6), events)).copy(scrollable = true))
            run(scroll(ScrollColumnTileEventSchema.Where.To(50)), scroll(ScrollColumnTileEventSchema.Where.To(100), smoothly = true))
            node().performTouchInput { swipeUp() }
            waitForIdle()
            run(scroll(ScrollColumnTileEventSchema.Where.Bottom))
            run(scroll(ScrollColumnTileEventSchema.Where.To(100)), scroll(ScrollColumnTileEventSchema.Where.Top, smoothly = true))
        }

        whenever { run(scroll(ScrollColumnTileEventSchema.Where.To(1))) }

        then { assertEquals(listOf("Bottom", "Top", "Bottom"), harness.ran) }
    }

    @Test
    fun aCommandSentWithTheUpdateThatMakesItScrollableIsObeyed() = tileScreenTest {
        given { show(column(Base(squares(6)))) }

        whenever {
            run(
                UpdateTilesEventSchema("update", EventTriggers.onClick(), null, persistentListOf(UpdateTilesEventSchema.Update(TILE, UpdateData.Inline(mapOf("scrollable" to true))))),
                scroll(ScrollColumnTileEventSchema.Where.Bottom)
            )
        }

        then { assertEquals("0,-200", starts(1).single()) }
    }

    @Test
    fun aCommandScrollsItToAnEndOrToAnOffset() = tileScreenTest {
        forEachCase(listOf(false, true)) { smoothly ->
            given { show(column(Base(squares(6))).copy(scrollable = true)) }

            val commands = given {
                listOf(
                    scroll(ScrollColumnTileEventSchema.Where.Bottom, smoothly) to "0,-200",
                    scroll(ScrollColumnTileEventSchema.Where.To(70), smoothly) to "0,-70",
                    scroll(ScrollColumnTileEventSchema.Where.Top, smoothly) to "0,0",
                    scroll(ScrollColumnTileEventSchema.Where.Bottom, smoothly, tile = "another") to "0,0"
                )
            }

            forEachCase(commands) { (command, expected) ->
                whenever { run(command) }

                then { assertEquals(expected, starts(1).single()) }
            }
        }
    }

    private fun scroll(where: ScrollColumnTileEventSchema.Where, smoothly: Boolean = false, tile: String = TILE) =
        ScrollColumnTileEventSchema("scroll", EventTriggers.onClick(), null, tile, where, smoothly)
}
