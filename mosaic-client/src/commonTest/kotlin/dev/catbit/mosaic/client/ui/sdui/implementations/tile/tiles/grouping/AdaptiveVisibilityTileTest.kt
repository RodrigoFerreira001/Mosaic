package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.corner
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.AdaptiveVisibilityTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.AdaptiveVisibilityTileSchema.HeightBreakpoint
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.AdaptiveVisibilityTileSchema.HeightVisibility
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.AdaptiveVisibilityTileSchema.WidthBreakpoint
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.AdaptiveVisibilityTileSchema.WidthVisibility
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.toPersistentList

class AdaptiveVisibilityTileTest : PlatformUiTest() {

    private val everyWidth = WidthVisibility.VisibleUntil(WidthBreakpoint.ExtraLarge)
    private val everyHeight = HeightVisibility.VisibleUntil(HeightBreakpoint.Expanded)

    private fun adaptive(base: Base, width: WidthVisibility = everyWidth, height: HeightVisibility = everyHeight) = AdaptiveVisibilityTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, visibility = base.visibility, widthVisibility = width, heightVisibility = height
    )

    @Test
    fun itIsAContainer() = tileScreenTest { isAContainer(Gestures.NONE) { adaptive(it) } }

    @Test
    fun itStacksItsChildrenLikeABox() = tileScreenTest {
        val corner = block("i1", 20, 20, style = fixedStyle(20, 20).copy(align = AlignmentSchema.TwoDimensional.BottomEnd))
        show(adaptive(Base(listOf(square("i0", 20), corner))))
        assertEquals(listOf("0,0 20x20", "80,80 20x20"), List(2) { place("i$it") })
    }

    @Test
    fun eachWidthBreakpointCoversItsClassAndEndsBeforeTheNext() = tileScreenTest {
        val firstWidthOf = listOf(WidthBreakpoint.Compact to 0, WidthBreakpoint.Medium to 600, WidthBreakpoint.Expanded to 840, WidthBreakpoint.Large to 1200, WidthBreakpoint.ExtraLarge to 1600)
        val widths = firstWidthOf.flatMap { (_, first) -> listOf(first - 1, first) }.filter { it > 0 } + 4000
        firstWidthOf.forEachIndexed { rank, (breakpoint, _) ->
            val next = firstWidthOf.getOrNull(rank + 1)?.second ?: Int.MAX_VALUE
            window = DpSize(300.dp, 300.dp)
            show(adaptive(Base(listOf(square("until", 20))), WidthVisibility.VisibleUntil(breakpoint)), adaptive(Base(listOf(square("from", 20))), WidthVisibility.VisibleFrom(breakpoint)).copy(id = "other"))
            widths.forEach { width ->
                window = DpSize(width.dp, 300.dp)
                waitForIdle()
                assertEquals(width < next, isShown("until"), "until $breakpoint in a window $width wide")
                assertEquals(width >= next, isShown("from"), "from $breakpoint in a window $width wide")
            }
        }
    }

    @Test
    fun eachHeightBreakpointCoversItsClassAndEndsBeforeTheNext() = tileScreenTest {
        val firstHeightOf = listOf(HeightBreakpoint.Compact to 0, HeightBreakpoint.Medium to 480, HeightBreakpoint.Expanded to 900)
        firstHeightOf.forEachIndexed { rank, (breakpoint, _) ->
            val next = firstHeightOf.getOrNull(rank + 1)?.second ?: Int.MAX_VALUE
            window = DpSize(300.dp, 300.dp)
            show(adaptive(Base(listOf(square("until", 20))), height = HeightVisibility.VisibleUntil(breakpoint)), adaptive(Base(listOf(square("from", 20))), height = HeightVisibility.VisibleFrom(breakpoint)).copy(id = "other"))
            listOf(1, 479, 480, 899, 900, 3000).forEach { height ->
                window = DpSize(300.dp, height.dp)
                waitForIdle()
                assertEquals(height < next, isShown("until"), "until $breakpoint in a window $height tall")
                assertEquals(height >= next, isShown("from"), "from $breakpoint in a window $height tall")
            }
        }
    }

    @Test
    fun itTellsEachConditionWhenItStartsAndWhenItChanges() = tileScreenTest {
        val events = listOf(
            listener("wide", EventTriggers.onWidthBreakpointSatisfied()), listener("narrow", EventTriggers.onWidthBreakpointNotSatisfied()),
            listener("tall", EventTriggers.onHeightBreakpointSatisfied()), listener("short", EventTriggers.onHeightBreakpointNotSatisfied()),
            listener("display", EventTriggers.onDisplay())
        )
        suspend fun told(width: Int, height: Int): Set<String> {
            val before = harness.received.size
            window = DpSize(width.dp, height.dp)
            waitForIdle()
            return harness.received.drop(before).map { (id, data) -> assertEquals(null, data); id }.also { assertEquals(it.size, it.toSet().size) }.toSet()
        }

        window = DpSize(500.dp, 1000.dp)
        show(adaptive(Base(listOf(square("i0", 20)), events), WidthVisibility.VisibleFrom(WidthBreakpoint.Compact), HeightVisibility.VisibleFrom(HeightBreakpoint.Compact)))
        assertEquals(setOf("display", "narrow", "tall"), harness.ran.toSet())
        assertEquals(3, harness.ran.size)
        assertEquals(false, isShown("i0"), "one of the two is not enough")
        assertEquals(false, isShown(TILE), "it leaves nothing on the screen")

        assertEquals(emptySet(), told(550, 950), "the same classes")
        assertEquals(setOf("wide"), told(700, 950))
        assertEquals(true, isShown("i0"))
        assertEquals(emptySet(), told(1300, 950), "another class that also satisfies it")
        assertEquals(setOf("short"), told(1300, 400))
        assertEquals(false, isShown("i0"))
        assertEquals(setOf("narrow", "tall"), told(500, 950))
    }
}
