package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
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
    fun itFiltersItsChildren() = tileScreenTest { filtersItsChildren { term, tiles -> row(Base(tiles), filter = term) } }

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
            ArrangementSchema.Horizontal.SpacedBy(10, AlignmentSchema.Horizontal.Center) to listOf("25,0", "55,0"),
            ArrangementSchema.Horizontal.SpacedBy(10, AlignmentSchema.Horizontal.End) to listOf("50,0", "80,0")
        ).forEach { (arrangement, expected) ->
            show(row(twoSquares, arrangement))
            assertEquals(expected, starts(2), "$arrangement")
        }
    }

    @Test
    fun theAlignmentPlacesTheChildrenDownUnlessOnePlacesItself() = tileScreenTest {
        mapOf(
            AlignmentSchema.Vertical.Top to "0,0",
            AlignmentSchema.Vertical.Center to "0,40",
            AlignmentSchema.Vertical.Bottom to "0,80"
        ).forEach { (alignment, expected) ->
            show(row(twoSquares, alignment = alignment))
            assertEquals(expected, starts(1).single(), "$alignment")
        }

        val own = block("i0", 20, 20, style = fixedStyle(20, 20).copy(align = AlignmentSchema.Vertical.Bottom))
        show(row(Base(listOf(own, square("i1", 20)))))
        assertEquals(listOf("0,80", "20,0"), starts(2))
    }

    @Test
    fun aChildCannotPlaceItselfTheWayAnotherParentAllows() = tileScreenTest {
        listOf(AlignmentSchema.Horizontal.End, AlignmentSchema.TwoDimensional.BottomEnd).forEach { align ->
            show(row(Base(listOf(block("i0", 20, 20, style = fixedStyle(20, 20).copy(align = align, matchParentSize = true))))))
            assertEquals("0,0 20x20", place("i0"), "$align")
        }
    }

    @Test
    fun weightsShareTheWidthTheOthersLeave() = tileScreenTest {
        fun weighted(id: String, weight: Float) = block(id, 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Weight(weight), SizeSchema.Behavior.Vertical.Fixed(10)))
        show(row(Base(listOf(square("i0", 20), weighted("i1", 1f), weighted("i2", 3f)))))
        assertEquals(listOf("0,0 20x20", "20,0 20x10", "40,0 60x10"), List(3) { place("i$it") })
    }

    @Test
    fun itDoesNotScrollUnlessTold() = tileScreenTest {
        val events = listOf(listener("end", EventTriggers.onScrolled(ScrollDirection.End)), listener("start", EventTriggers.onScrolled(ScrollDirection.Start)))
        show(row(Base(squares(6), events)))
        node().performTouchInput { swipeLeft() }
        waitForIdle()
        assertEquals("0,0", starts(1).single())
        assertEquals(emptyList(), harness.ran)

        update("scrollable" to true)
        node().performTouchInput { swipeLeft() }
        waitForIdle()
        assertTrue(0 !in visibleSquares(6), "a swipe scrolls it: ${visibleSquares(6)}")
        assertEquals<List<Pair<String, Any?>>>(listOf("end" to null), harness.received)

        node().performTouchInput { swipeRight() }
        waitForIdle()
        assertEquals("0,0", starts(1).single())
        assertEquals(listOf("end", "start"), harness.ran)
    }

    @Test
    fun aCommandToOneThatDoesNotScrollMovesNothingAndTellsNothing() = tileScreenTest {
        val events = ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) }
        show(row(Base(squares(6), events)))
        run(scroll(ScrollRowTileEventSchema.Where.End))
        assertEquals("0,0", starts(1).single())
        assertEquals(emptyList(), harness.ran)
        update("scrollable" to true)
        assertEquals("0,0", starts(1).single(), "it starts at its first child when it becomes scrollable")
    }

    @Test
    fun eachChangeOfDirectionIsToldOnceHoweverItScrolls() = tileScreenTest {
        val events = ScrollDirection.entries.map { listener("$it", EventTriggers.onScrolled(it)) }
        show(row(Base(squares(6), events)).copy(scrollable = true))
        run(scroll(ScrollRowTileEventSchema.Where.To(50)), scroll(ScrollRowTileEventSchema.Where.To(100), smoothly = true))
        node().performTouchInput { swipeLeft() }
        waitForIdle()
        assertEquals(listOf("End"), harness.ran, "three movements the same way")
        run(scroll(ScrollRowTileEventSchema.Where.End))
        assertEquals(listOf("End"), harness.ran, "a command to where it already is")
        run(scroll(ScrollRowTileEventSchema.Where.To(100)), scroll(ScrollRowTileEventSchema.Where.Start, smoothly = true))
        assertEquals(listOf("End", "Start"), harness.ran)
        run(scroll(ScrollRowTileEventSchema.Where.To(1)))
        assertEquals(listOf("End", "Start", "End"), harness.ran)
    }

    @Test
    fun aCommandSentWithTheUpdateThatMakesItScrollableIsObeyed() = tileScreenTest {
        show(row(Base(squares(6))))
        run(
            UpdateTilesEventSchema("update", EventTriggers.onClick(), null, persistentListOf(UpdateTilesEventSchema.Update(TILE, UpdateData.Inline(mapOf("scrollable" to true))))),
            scroll(ScrollRowTileEventSchema.Where.End)
        )
        assertEquals("-200,0", starts(1).single())
    }

    @Test
    fun aCommandScrollsItToAnEndOrToAnOffset() = tileScreenTest {
        listOf(false, true).forEach { smoothly ->
            show(row(Base(squares(6))).copy(scrollable = true))
            run(scroll(ScrollRowTileEventSchema.Where.End, smoothly))
            assertEquals("-200,0", starts(1).single(), "to the end, smoothly: $smoothly")
            run(scroll(ScrollRowTileEventSchema.Where.To(70), smoothly))
            assertEquals("-70,0", starts(1).single(), "to 70, smoothly: $smoothly")
            run(scroll(ScrollRowTileEventSchema.Where.Start, smoothly))
            assertEquals("0,0", starts(1).single(), "to the start, smoothly: $smoothly")
            run(scroll(ScrollRowTileEventSchema.Where.End, smoothly, tile = "another"))
            assertEquals("0,0", starts(1).single(), "a command to another tile")
        }
    }

    private fun scroll(where: ScrollRowTileEventSchema.Where, smoothly: Boolean = false, tile: String = TILE) =
        ScrollRowTileEventSchema("scroll", EventTriggers.onClick(), null, tile, where, smoothly)
}
