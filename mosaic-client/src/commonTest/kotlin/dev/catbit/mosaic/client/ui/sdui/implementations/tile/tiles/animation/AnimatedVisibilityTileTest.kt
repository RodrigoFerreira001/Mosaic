package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.Base
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.block
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.isAContainer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.isShown
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.place
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.sized
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.square
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.EasingType
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.OffsetType
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedVisibilityTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.collections.immutable.toPersistentList

class AnimatedVisibilityTileTest : PlatformUiTest() {

    private val fadesIn = listOf(EnterTransitionSchema.FadeIn(evenSecond))
    private val fadesOut = listOf(ExitTransitionSchema.FadeOut(evenSecond))

    private fun revealed(
        visible: Boolean = true,
        enter: List<EnterTransitionSchema> = fadesIn,
        exit: List<ExitTransitionSchema> = fadesOut,
        animateSize: AnimationSpecSchema? = null,
        base: Base = Base(listOf(red()), animationListeners, style = sized())
    ) = AnimatedVisibilityTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, visibility = base.visibility, visible = visible, enter = enter.toPersistentList(), exit = exit.toPersistentList(),
        animateSize = animateSize
    )

    /** The tile at the top of the room with a tile right below it. */
    private fun above(tile: TileSchema) = room(column("list", tile, block("below", 10, 10)))

    private fun TileScreen.topOfTheTileBelow() = place("below").substringBefore(" ").substringAfter(",").toInt()

    @Test
    fun itIsAContainer() = tileScreenTest { isAContainer { revealed(base = it) } }

    @Test
    fun itStacksItsChildren() = tileScreenTest {
        show(revealed(base = Base(listOf(square("i0", 20), square("i1", 40)), style = sized())))
        assertEquals(listOf("0,0 20x20", "0,0 40x40"), List(2) { place("i$it") })
    }

    @Test
    fun itStartsAsToldWithoutATransition() = tileScreenTest {
        showStill(room(revealed(visible = true)))
        assertNear(1f, opacityAt(20, 10))
        after(1500)
        assertEquals(emptyList(), harness.ran)

        showStill(room(revealed(visible = false)))
        after(1500)
        assertFalse(isShown("red"))
        assertEquals("0,0 0x0", place(TILE))
        assertEquals(emptyList(), harness.ran)
    }

    @Test
    fun theServerShowsAndHidesIt() = tileScreenTest {
        showStill(room(revealed(visible = false)))
        update("visible" to true)
        after(500)
        assertNear(0.5f, opacityAt(20, 10), 0.08f, "coming")
        assertEquals(listOf("start"), harness.ran)
        after(700)
        assertNear(1f, opacityAt(20, 10))

        update("visible" to false)
        after(300)
        assertNear(0.7f, opacityAt(20, 10), 0.08f, "leaving")
        after(900)
        assertFalse(isShown("red"))
        assertEquals<List<Pair<String, Any?>>>(listOf("start", "end", "start", "end").map { it to null }, harness.received)
    }

    @Test
    fun playShowsAndHidesItAndTheOtherCommandsDoNothing() = tileScreenTest {
        showStill(room(revealed(visible = false)))
        command(seek(1f), resume(), stop(reset = false), pause(), play("other"))
        after(1100)
        assertFalse(isShown("red"))
        assertEquals(emptyList(), harness.ran)

        command(play())
        after(300)
        command(seek(0f), pause(), stop())
        after(900)
        assertNear(1f, opacityAt(20, 10))
        command(play())
        after(1100)
        assertEquals(listOf("start", "end"), harness.ran, "it was already shown")

        command(play(reverse = true))
        after(1100)
        assertFalse(isShown("red"))

        update("visible" to true)
        after(1100)
        assertTrue(isShown("red"), "the server has the last word")
    }

    @Test
    fun aChangeHalfwayTellsItWasCancelledAndGoesBack() = tileScreenTest {
        showStill(room(revealed(visible = false)))
        command(play())
        after(500)
        command(play(reverse = true))
        val back = opacityAt(20, 10)
        assertNear(0.5f, back, 0.1f, "it goes back from where it was")
        assertTrue(harness.ran.take(2) == listOf("start", "cancel"), "${harness.ran}")
        after(1500)
        assertFalse(isShown("red"))
        assertEquals("cancel", harness.ran[1])
    }

    @Test
    fun leavingTheScreenHalfwayTellsItWasCancelled() = tileScreenTest {
        showStill(room(revealed(visible = false)))
        command(play())
        after(300)
        update("visibility" to "GONE")
        after(100)
        assertEquals(listOf("start", "cancel"), harness.ran)

        showStill(room(revealed(visible = true)))
        update("visibility" to "GONE")
        after(100)
        assertEquals(emptyList(), harness.ran)
    }

    @Test
    fun withNoTransitionItChangesAtOnce() = tileScreenTest {
        listOf<Pair<List<EnterTransitionSchema>, List<ExitTransitionSchema>>>(
            emptyList<EnterTransitionSchema>() to emptyList(),
            listOf(EnterTransitionSchema.None) to listOf(ExitTransitionSchema.None),
            listOf(EnterTransitionSchema.None) to listOf(ExitTransitionSchema.KeepUntilTransitionsFinished)
        ).forEach { (enter, exit) ->
            showStill(room(revealed(visible = false, enter = enter, exit = exit)))
            update("visible" to true)
            after(64)
            assertNear(1f, opacityAt(20, 10))
            update("visible" to false)
            after(64)
            assertFalse(isShown("red"))
            assertEquals(listOf("start", "end", "start", "end"), harness.ran)
        }
    }

    @Test
    fun eachWayToEnterHasItsOwnLooks() = tileScreenTest {
        suspend fun halfway(enter: EnterTransitionSchema, expected: List<Int>, tolerance: Int = 3) {
            showStill(middle(revealed(visible = false, enter = listOf(enter))))
            command(play())
            after(500)
            assertNear(expected, redInTheRoom(), tolerance, "$enter")
            after(700)
            assertNear(listOf(80, 40, 40, 20), redInTheRoom(), 0, "after $enter")
        }
        halfway(EnterTransitionSchema.SlideInHorizontally(evenSecond), listOf(100, 40, 40, 20))
        halfway(EnterTransitionSchema.SlideInHorizontally(evenSecond, OffsetType.NegativeFull), listOf(60, 40, 40, 20))
        halfway(EnterTransitionSchema.SlideInHorizontally(evenSecond, OffsetType.Fixed(-100)), listOf(30, 40, 40, 20), 5)
        halfway(EnterTransitionSchema.SlideInHorizontally(evenSecond, OffsetType.Fraction(1.5f)), listOf(110, 40, 40, 20))
        halfway(EnterTransitionSchema.SlideInVertically(evenSecond), listOf(80, 50, 40, 20))
        halfway(EnterTransitionSchema.SlideInVertically(evenSecond, OffsetType.NegativeFull), listOf(80, 30, 40, 20))
        halfway(EnterTransitionSchema.ScaleIn(evenSecond), listOf(90, 45, 20, 10))
        halfway(EnterTransitionSchema.ScaleIn(evenSecond, initialScale = 2f), listOf(70, 35, 60, 30))
        halfway(EnterTransitionSchema.ExpandIn(evenSecond), listOf(90, 45, 20, 10))
    }

    @Test
    fun eachWayToLeaveHasItsOwnLooks() = tileScreenTest {
        suspend fun halfway(exit: ExitTransitionSchema, expected: List<Int>, tolerance: Int = 3) {
            showStill(middle(revealed(exit = listOf(exit))))
            command(play(reverse = true))
            after(500)
            assertNear(expected, redInTheRoom(), tolerance, "$exit")
            after(700)
            assertFalse(isShown("red"), "after $exit")
        }
        halfway(ExitTransitionSchema.SlideOutHorizontally(evenSecond), listOf(60, 40, 40, 20))
        halfway(ExitTransitionSchema.SlideOutHorizontally(evenSecond, OffsetType.Full), listOf(100, 40, 40, 20))
        halfway(ExitTransitionSchema.SlideOutVertically(evenSecond), listOf(80, 30, 40, 20))
        halfway(ExitTransitionSchema.SlideOutVertically(evenSecond, OffsetType.Full), listOf(80, 50, 40, 20))
        halfway(ExitTransitionSchema.ScaleOut(evenSecond), listOf(90, 45, 20, 10))
        halfway(ExitTransitionSchema.ScaleOut(evenSecond, targetScale = 2f), listOf(70, 35, 60, 30))
        halfway(ExitTransitionSchema.ShrinkOut(evenSecond), listOf(90, 45, 20, 10))
    }

    @Test
    fun aFadeStartsAndEndsAtItsOwnOpacity() = tileScreenTest {
        showStill(room(revealed(visible = false, enter = listOf(EnterTransitionSchema.FadeIn(evenSecond, 0.6f)), exit = listOf(ExitTransitionSchema.FadeOut(evenSecond, 0.4f)))))
        command(play())
        after(500)
        assertNear(0.8f, opacityAt(20, 10))
        after(700)
        command(play(reverse = true))
        after(500)
        assertNear(0.7f, opacityAt(20, 10))
    }

    @Test
    fun theTilesBelowMoveAtOnceOrAlongTheAnimatedSize() = tileScreenTest {
        suspend fun tops(animateSize: AnimationSpecSchema?): List<Int> {
            showStill(above(revealed(visible = false, animateSize = animateSize)))
            val tops = mutableListOf(topOfTheTileBelow())
            command(play())
            after(500)
            tops += topOfTheTileBelow()
            after(700)
            tops += topOfTheTileBelow()
            command(play(reverse = true))
            after(500)
            tops += topOfTheTileBelow()
            after(700)
            return tops + topOfTheTileBelow()
        }
        assertEquals(listOf(0, 20, 20, 20, 0), tops(null))
        assertNear(listOf(0, 10, 20, 10, 0), tops(evenSecond), 1)
    }

    @Test
    fun aTransitionThatAlreadyChangesTheSizeKeepsItsPace() = tileScreenTest {
        val quick = AnimationSpecSchema.Tween(200, 0, EasingType.LINEAR)
        showStill(above(revealed(visible = false, enter = listOf(EnterTransitionSchema.ExpandIn(evenSecond)), exit = listOf(ExitTransitionSchema.ShrinkOut(evenSecond)), animateSize = quick)))
        command(play())
        after(500)
        assertNear(listOf(10), listOf(topOfTheTileBelow()), 1, "coming")
        after(700)
        command(play(reverse = true))
        after(500)
        assertNear(listOf(10), listOf(topOfTheTileBelow()), 1, "leaving")
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        val tile = decodeTile("""{"type":"AnimatedVisibility",$REQUIRED,"enter":[],"exit":[],"tiles":[]}""")
        assertEquals(revealed(enter = emptyList(), exit = emptyList(), base = Base(emptyList(), style = tile.style)).copy(events = null), tile)
        show(tile)
        node().assertExists()
    }
}
