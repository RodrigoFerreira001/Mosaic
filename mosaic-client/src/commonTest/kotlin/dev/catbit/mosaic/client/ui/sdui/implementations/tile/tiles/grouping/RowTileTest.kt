package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.row.ScrollRowTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update.UpdateData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnScrolledEventTrigger.ScrollDirection
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.RowTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

@OptIn(ExperimentalTestApi::class)
class RowTileTest : PlatformUiTest() {

    private fun row(
        base: Base,
        arrangement: ArrangementSchema.Horizontal = ArrangementSchema.Horizontal.Start,
        alignment: AlignmentSchema.Vertical = AlignmentSchema.Vertical.Top,
        filter: String? = null
    ) = RowTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, filterChildrenByTerm = filter, visibility = base.visibility, arrangement = arrangement, alignment = alignment
    )

    private val twoSquares = Base(listOf(square("i0", 20), square("i1", 20)))

    @Test
    fun itIsAContainer() = tileScreenTest {
        isAContainer { row(it) }

        isAContainer { row(it).copy(scrollable = true) }
    }

    @Test
    fun itFiltersItsChildren() = tileScreenTest {
        filtersItsChildren { term, tiles -> row(Base(tiles), filter = term) }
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
            ArrangementSchema.Horizontal.SpacedBy(10, AlignmentSchema.Horizontal.Center) to listOf("25,0", "55,0"),
            ArrangementSchema.Horizontal.SpacedBy(10, AlignmentSchema.Horizontal.End) to listOf("50,0", "80,0")
        )) { (arrangement, expected) ->
            whenever { show(row(twoSquares, arrangement)) }

            then { assertEquals(expected, starts(2), "$arrangement") }
        }
    }

    @Test
    fun theAlignmentPlacesTheChildrenDownUnlessOnePlacesItself() = tileScreenTest {
        val table = given {
            mapOf(
                AlignmentSchema.Vertical.Top to "0,0",
                AlignmentSchema.Vertical.Center to "0,40",
                AlignmentSchema.Vertical.Bottom to "0,80"
            )
        }

        forEachCase(table) { (alignment, expected) ->
            whenever { show(row(twoSquares, alignment = alignment)) }

            then { assertEquals(expected, starts(1).single()) }
        }

        case("a child that places itself") {
            val own = given { block("i0", 20, 20, style = fixedStyle(20, 20).copy(align = AlignmentSchema.Vertical.Bottom)) }

            whenever { show(row(Base(listOf(own, square("i1", 20))))) }

            then { assertEquals(listOf("0,80", "20,0"), starts(2)) }
        }
    }

    @Test
    fun aChildCannotPlaceItselfTheWayAnotherParentAllows() = tileScreenTest {
        forEachCase(listOf(AlignmentSchema.Horizontal.End, AlignmentSchema.TwoDimensional.BottomEnd)) { align ->
            whenever { show(row(Base(listOf(block("i0", 20, 20, style = fixedStyle(20, 20).copy(align = align, matchParentSize = true)))))) }

            then { assertEquals("0,0 20x20", place("i0"), "$align") }
        }
    }

    @Test
    fun weightsShareTheWidthTheOthersLeave() = tileScreenTest {
        fun TileScreen.weighted(id: String, weight: Float) = block(id, 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Weight(weight), SizeSchema.Behavior.Vertical.Fixed(10)))

        whenever { show(row(Base(listOf(square("i0", 20), weighted("i1", 1f), weighted("i2", 3f))))) }

        then { assertEquals(listOf("0,0 20x20", "20,0 20x10", "40,0 60x10"), List(3) { place("i$it") }) }
    }

    @Test
    fun itDoesNotScrollUnlessTold() = tileScreenTest {
        val events = given {
            listOf(listener("end", EventTriggers.onScrolled(ScrollDirection.End)), listener("start", EventTriggers.onScrolled(ScrollDirection.Start)))
        }

        given { show(row(Base(squares(6), events))) }

        whenever {
            node().performTouchInput { swipeLeft() }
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
            listOf(listener("end", EventTriggers.onScrolled(ScrollDirection.End)), listener("start", EventTriggers.onScrolled(ScrollDirection.Start)))
        }

        given {
            show(row(Base(squares(6), events)))
            node().performTouchInput { swipeLeft() }
            waitForIdle()
        }

        whenever {
            update("scrollable" to true)
            node().performTouchInput { swipeLeft() }
            waitForIdle()
        }

        then {
            assertTrue(0 !in visibleSquares(6), "a swipe scrolls it: ${visibleSquares(6)}")
            assertEquals<List<Pair<String, Any?>>>(listOf("end" to null), harness.received)
        }
    }

    @Test
    fun scrollingBackTellsTheOtherDirection() = tileScreenTest {
        val events = given {
            listOf(listener("end", EventTriggers.onScrolled(ScrollDirection.End)), listener("start", EventTriggers.onScrolled(ScrollDirection.Start)))
        }

        given {
            show(row(Base(squares(6), events)))
            node().performTouchInput { swipeLeft() }
            waitForIdle()
            update("scrollable" to true)
            node().performTouchInput { swipeLeft() }
            waitForIdle()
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
    fun aCommandToOneThatDoesNotScrollMovesNothingAndTellsNothing() = tileScreenTest {
        val events = given { ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) } }

        given {
            show(row(Base(squares(6), events)))
            run(scroll(ScrollRowTileEventSchema.Where.End))
            assertEquals("0,0", starts(1).single())
            assertEquals(emptyList(), harness.ran)
        }

        whenever { update("scrollable" to true) }

        then { assertEquals("0,0", starts(1).single(), "it starts at its first child when it becomes scrollable") }
    }

    @Test
    fun movementsTheSameWayAreToldOnce() = tileScreenTest {
        val events = given { ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) } }

        given { show(row(Base(squares(6), events)).copy(scrollable = true)) }

        whenever {
            run(scroll(ScrollRowTileEventSchema.Where.To(50)), scroll(ScrollRowTileEventSchema.Where.To(100), smoothly = true))
            node().performTouchInput { swipeLeft() }
            waitForIdle()
        }

        then { assertEquals(listOf("End"), harness.ran, "three movements the same way") }
    }

    @Test
    fun aCommandToWhereItAlreadyIsTellsNothing() = tileScreenTest {
        val events = given { ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) } }

        given {
            show(row(Base(squares(6), events)).copy(scrollable = true))
            run(scroll(ScrollRowTileEventSchema.Where.To(50)), scroll(ScrollRowTileEventSchema.Where.To(100), smoothly = true))
            node().performTouchInput { swipeLeft() }
            waitForIdle()
        }

        whenever { run(scroll(ScrollRowTileEventSchema.Where.End)) }

        then { assertEquals(listOf("End"), harness.ran, "a command to where it already is") }
    }

    @Test
    fun aChangeOfDirectionIsTold() = tileScreenTest {
        val events = given { ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) } }

        given {
            show(row(Base(squares(6), events)).copy(scrollable = true))
            run(scroll(ScrollRowTileEventSchema.Where.To(50)), scroll(ScrollRowTileEventSchema.Where.To(100), smoothly = true))
            node().performTouchInput { swipeLeft() }
            waitForIdle()
            run(scroll(ScrollRowTileEventSchema.Where.End))
        }

        whenever { run(scroll(ScrollRowTileEventSchema.Where.To(100)), scroll(ScrollRowTileEventSchema.Where.Start, smoothly = true)) }

        then { assertEquals(listOf("End", "Start"), harness.ran) }
    }

    @Test
    fun goingBackToTheFirstDirectionIsToldAgain() = tileScreenTest {
        val events = given { ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) } }

        given {
            show(row(Base(squares(6), events)).copy(scrollable = true))
            run(scroll(ScrollRowTileEventSchema.Where.To(50)), scroll(ScrollRowTileEventSchema.Where.To(100), smoothly = true))
            node().performTouchInput { swipeLeft() }
            waitForIdle()
            run(scroll(ScrollRowTileEventSchema.Where.End))
            run(scroll(ScrollRowTileEventSchema.Where.To(100)), scroll(ScrollRowTileEventSchema.Where.Start, smoothly = true))
        }

        whenever { run(scroll(ScrollRowTileEventSchema.Where.To(1))) }

        then { assertEquals(listOf("End", "Start", "End"), harness.ran) }
    }

    @Test
    fun aCommandSentWithTheUpdateThatMakesItScrollableIsObeyed() = tileScreenTest {
        given { show(row(Base(squares(6)))) }

        whenever {
            run(
                UpdateTilesEventSchema("update", EventTriggers.onClick(), null, persistentListOf(UpdateTilesEventSchema.Update(TILE, UpdateData.Inline(mapOf("scrollable" to true))))),
                scroll(ScrollRowTileEventSchema.Where.End)
            )
        }

        then { assertEquals("-200,0", starts(1).single()) }
    }

    @Test
    fun aCommandScrollsItToAnEndOrToAnOffset() = tileScreenTest {
        forEachCase(listOf(false, true)) { smoothly ->
            given { show(row(Base(squares(6))).copy(scrollable = true)) }

            val commands = given {
                listOf(
                    scroll(ScrollRowTileEventSchema.Where.End, smoothly) to "-200,0",
                    scroll(ScrollRowTileEventSchema.Where.To(70), smoothly) to "-70,0",
                    scroll(ScrollRowTileEventSchema.Where.Start, smoothly) to "0,0",
                    scroll(ScrollRowTileEventSchema.Where.End, smoothly, tile = "another") to "0,0"
                )
            }

            forEachCase(commands) { (command, expected) ->
                whenever { run(command) }

                then { assertEquals(expected, starts(1).single()) }
            }
        }
    }

    private fun scroll(where: ScrollRowTileEventSchema.Where, smoothly: Boolean = false, tile: String = TILE) =
        ScrollRowTileEventSchema("scroll", EventTriggers.onClick(), null, tile, where, smoothly)
}
