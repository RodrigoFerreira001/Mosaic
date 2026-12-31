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
    fun itIsAContainer() = tileScreenTest {
        isAContainer(Gestures.NONE) { adaptive(it) }
    }

    @Test
    fun itStacksItsChildrenLikeABox() = tileScreenTest {
        val corner = given { block("i1", 20, 20, style = fixedStyle(20, 20).copy(align = AlignmentSchema.TwoDimensional.BottomEnd)) }

        whenever { show(adaptive(Base(listOf(square("i0", 20), corner)))) }

        then { assertEquals(listOf("0,0 20x20", "80,80 20x20"), List(2) { place("i$it") }) }
    }

    @Test
    fun eachWidthBreakpointCoversItsClassAndEndsBeforeTheNext() = tileScreenTest {
        val starts = given {
            listOf(WidthBreakpoint.Compact to 0, WidthBreakpoint.Medium to 600, WidthBreakpoint.Expanded to 840, WidthBreakpoint.Large to 1200, WidthBreakpoint.ExtraLarge to 1600)
        }

        val sides = given { starts.map { it.second }.flatMap { listOf(it - 1, it) }.filter { it > 0 } + 4000 }

        forEachCase(starts.map { it.first }.zip(starts.drop(1).map { it.second } + Int.MAX_VALUE)) { (breakpoint, next) ->
            given {
                window = DpSize(300.dp, 300.dp)
                show(
                    adaptive(Base(listOf(square("until", 20))), WidthVisibility.VisibleUntil(breakpoint)),
                    adaptive(Base(listOf(square("from", 20))), WidthVisibility.VisibleFrom(breakpoint)).copy(id = "other")
                )
            }

            forEachCase(sides) { side ->
                whenever {
                    window = DpSize(side.dp, 300.dp)
                    waitForIdle()
                }

                then { assertEquals((side < next) to (side >= next), isShown("until") to isShown("from"), "$breakpoint in a window of $side") }
            }
        }
    }

    @Test
    fun eachHeightBreakpointCoversItsClassAndEndsBeforeTheNext() = tileScreenTest {
        val starts = given {
            listOf(HeightBreakpoint.Compact to 0, HeightBreakpoint.Medium to 480, HeightBreakpoint.Expanded to 900)
        }

        val sides = given { listOf(1, 479, 480, 899, 900, 3000) }

        forEachCase(starts.map { it.first }.zip(starts.drop(1).map { it.second } + Int.MAX_VALUE)) { (breakpoint, next) ->
            given {
                window = DpSize(300.dp, 300.dp)
                show(
                    adaptive(Base(listOf(square("until", 20))), height = HeightVisibility.VisibleUntil(breakpoint)),
                    adaptive(Base(listOf(square("from", 20))), height = HeightVisibility.VisibleFrom(breakpoint)).copy(id = "other")
                )
            }

            forEachCase(sides) { side ->
                whenever {
                    window = DpSize(300.dp, side.dp)
                    waitForIdle()
                }

                then { assertEquals((side < next) to (side >= next), isShown("until") to isShown("from"), "$breakpoint in a window of $side") }
            }
        }
    }

    @Test
    fun itTellsEachConditionWhenItStartsAndWhenItChanges() = tileScreenTest {
        val events = given {
            listOf(
                listener("wide", EventTriggers.onWidthBreakpointSatisfied()), listener("narrow", EventTriggers.onWidthBreakpointNotSatisfied()),
                listener("tall", EventTriggers.onHeightBreakpointSatisfied()), listener("short", EventTriggers.onHeightBreakpointNotSatisfied()),
                listener("display", EventTriggers.onDisplay())
            )
        }

        case("it starts in a window tall enough and not wide enough") {
            whenever {
                window = DpSize(500.dp, 1000.dp)
                show(adaptive(Base(listOf(square("i0", 20)), events), WidthVisibility.VisibleFrom(WidthBreakpoint.Compact), HeightVisibility.VisibleFrom(HeightBreakpoint.Compact)))
            }

            then {
                assertEquals(listOf("display", "narrow", "tall"), harness.ran.sorted())
                assertEquals(false, isShown("i0"), "one of the two is not enough")
                assertEquals(false, isShown(TILE), "it leaves nothing on the screen")
            }
        }

        val table = given {
            listOf(
                Triple(DpSize(550.dp, 950.dp), emptyList<String>(), false),
                Triple(DpSize(700.dp, 950.dp), listOf("wide"), true),
                Triple(DpSize(1300.dp, 950.dp), emptyList(), true),
                Triple(DpSize(1300.dp, 400.dp), listOf("short"), false),
                Triple(DpSize(500.dp, 950.dp), listOf("narrow", "tall"), false)
            )
        }

        forEachCase(table) { (size, told, shown) ->
            given { harness.received.clear() }

            whenever {
                window = size
                waitForIdle()
            }

            then {
                assertEquals<List<Pair<String, Any?>>>(told.map { it to null }, harness.received.sortedBy { it.first })
                assertEquals(shown, isShown("i0"))
            }
        }
    }
}
