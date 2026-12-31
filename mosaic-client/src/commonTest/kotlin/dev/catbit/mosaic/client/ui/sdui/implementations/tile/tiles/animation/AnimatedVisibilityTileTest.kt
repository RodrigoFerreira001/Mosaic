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
    fun itIsAContainer() = tileScreenTest {
        isAContainer { revealed(base = it) }
    }

    @Test
    fun itStacksItsChildren() = tileScreenTest {
        whenever { show(revealed(base = Base(listOf(square("i0", 20), square("i1", 40)), style = sized()))) }

        then { assertEquals(listOf("0,0 20x20", "0,0 40x40"), List(2) { place("i$it") }) }
    }

    @Test
    fun itStartsVisibleWithoutATransition() = tileScreenTest {
        given { showStill(room(revealed(visible = true))) }

        given { assertNear(1f, opacityAt(20, 10)) }

        whenever { after(1500) }

        then { assertEquals(emptyList(), harness.ran) }
    }

    @Test
    fun itStartsHiddenWithoutATransition() = tileScreenTest {
        whenever {
            showStill(room(revealed(visible = false)))
            after(1500)
        }

        then {
            assertFalse(isShown("red"))
            assertEquals("0,0 0x0", place(TILE))
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun theServerShowsIt() = tileScreenTest {
        given {
            showStill(room(revealed(visible = false)))
            update("visible" to true)
            after(500)
            assertNear(0.5f, opacityAt(20, 10), 0.08f, "on the way")
        }

        given { assertEquals(listOf("start"), harness.ran) }

        whenever { after(700) }

        then {
            assertNear(1f, opacityAt(20, 10))
            assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "end" to null), harness.received)
        }
    }

    @Test
    fun theServerHidesIt() = tileScreenTest {
        given { showStill(room(revealed(visible = true))) }

        given {
            update("visible" to false)
            after(300)
            assertNear(0.7f, opacityAt(20, 10), 0.08f, "on the way")
        }

        whenever { after(900) }

        then {
            assertFalse(isShown("red"))
            assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "end" to null), harness.received)
        }
    }

    @Test
    fun playShowsItAndDoesNothingOnceItIsShown() = tileScreenTest {
        given {
            showStill(room(revealed(visible = false)))
            command(play())
            after(1200)
            assertNear(1f, opacityAt(20, 10))
        }

        whenever {
            command(play())
            after(1100)
        }

        then { assertEquals(listOf("start", "end"), harness.ran) }
    }

    @Test
    fun playInReverseHidesIt() = tileScreenTest {
        given {
            showStill(room(revealed(visible = true)))
            assertTrue(isShown("red"))
        }

        whenever {
            command(play(reverse = true))
            after(1100)
        }

        then { assertFalse(isShown("red")) }
    }

    @Test
    fun theOtherCommandsDoNothingWhileItIsHiddenOrOnItsWay() = tileScreenTest {
        given {
            showStill(room(revealed(visible = false)))
            command(seek(1f), resume(), stop(reset = false), pause(), play("other"))
            after(1100)
            assertFalse(isShown("red"))
            assertEquals(emptyList(), harness.ran)
        }

        whenever {
            command(play())
            after(300)
            command(seek(0f), pause(), stop())
            after(900)
        }

        then {
            assertNear(1f, opacityAt(20, 10))
            assertEquals(listOf("start", "end"), harness.ran)
        }
    }

    @Test
    fun anUpdateFromTheServerReplacesWhatPlayLeft() = tileScreenTest {
        given {
            showStill(room(revealed(visible = false)))
            command(play())
            after(1100)
            command(play(reverse = true))
            after(1100)
            assertFalse(isShown("red"))
        }

        whenever {
            update("visible" to true)
            after(1100)
        }

        then { assertTrue(isShown("red")) }
    }

    @Test
    fun aChangeHalfwayTellsItWasCancelledAndGoesBack() = tileScreenTest {
        given {
            showStill(room(revealed(visible = false)))
            command(play())
            after(500)
            command(play(reverse = true))
        }

        val back = given { opacityAt(20, 10) }

        given { assertNear(0.5f, back, 0.1f, "it goes back from where it was") }

        given { assertTrue(harness.ran.take(2) == listOf("start", "cancel"), "${harness.ran}") }

        whenever { after(1500) }

        then {
            assertFalse(isShown("red"))
            assertEquals("cancel", harness.ran[1])
        }
    }

    @Test
    fun leavingTheScreenHalfwayTellsItWasCancelled() = tileScreenTest {
        given {
            showStill(room(revealed(visible = false)))
            command(play())
            after(300)
            update("visibility" to "GONE")
            after(100)
            assertEquals(listOf("start", "cancel"), harness.ran)
            showStill(room(revealed(visible = true)))
        }

        whenever {
            update("visibility" to "GONE")
            after(100)
        }

        then { assertEquals(emptyList(), harness.ran) }
    }

    @Test
    fun withNoTransitionItChangesAtOnce() = tileScreenTest {
        forEachCase(listOf<Pair<List<EnterTransitionSchema>, List<ExitTransitionSchema>>>(
            emptyList<EnterTransitionSchema>() to emptyList(),
            listOf(EnterTransitionSchema.None) to listOf(ExitTransitionSchema.None),
            listOf(EnterTransitionSchema.None) to listOf(ExitTransitionSchema.KeepUntilTransitionsFinished)
        )) { (enter, exit) ->
            given {
                showStill(room(revealed(visible = false, enter = enter, exit = exit)))
                update("visible" to true)
                after(64)
                assertNear(1f, opacityAt(20, 10))
            }

            whenever {
                update("visible" to false)
                after(64)
            }

            then {
                assertFalse(isShown("red"), "$enter")
                assertEquals(listOf("start", "end", "start", "end"), harness.ran, "$enter")
            }
        }
    }

    @Test
    fun eachWayToEnterHasItsOwnLooks() = tileScreenTest {
        val table = given {
            mapOf(
                EnterTransitionSchema.SlideInHorizontally(evenSecond) to listOf(100, 40, 40, 20),
                EnterTransitionSchema.SlideInHorizontally(evenSecond, OffsetType.NegativeFull) to listOf(60, 40, 40, 20),
                EnterTransitionSchema.SlideInHorizontally(evenSecond, OffsetType.Fixed(-100)) to listOf(30, 40, 40, 20),
                EnterTransitionSchema.SlideInHorizontally(evenSecond, OffsetType.Fraction(1.5f)) to listOf(110, 40, 40, 20),
                EnterTransitionSchema.SlideInVertically(evenSecond) to listOf(80, 50, 40, 20),
                EnterTransitionSchema.SlideInVertically(evenSecond, OffsetType.NegativeFull) to listOf(80, 30, 40, 20),
                EnterTransitionSchema.ScaleIn(evenSecond) to listOf(90, 45, 20, 10),
                EnterTransitionSchema.ScaleIn(evenSecond, initialScale = 2f) to listOf(70, 35, 60, 30),
                EnterTransitionSchema.ExpandIn(evenSecond) to listOf(90, 45, 20, 10)
            )
        }

        forEachCase(table) { (enter, expected) ->
            given { showStill(middle(revealed(visible = false, enter = listOf(enter)))) }

            val halfway = whenever {
                command(play())
                after(500)
                redInTheRoom().also { after(700) }
            }

            then {
                assertNear(expected, halfway, 5)
                assertNear(listOf(80, 40, 40, 20), redInTheRoom(), 0, "at the end")
            }
        }
    }

    @Test
    fun eachWayToLeaveHasItsOwnLooks() = tileScreenTest {
        val table = given {
            mapOf(
                ExitTransitionSchema.SlideOutHorizontally(evenSecond) to listOf(60, 40, 40, 20),
                ExitTransitionSchema.SlideOutHorizontally(evenSecond, OffsetType.Full) to listOf(100, 40, 40, 20),
                ExitTransitionSchema.SlideOutVertically(evenSecond) to listOf(80, 30, 40, 20),
                ExitTransitionSchema.SlideOutVertically(evenSecond, OffsetType.Full) to listOf(80, 50, 40, 20),
                ExitTransitionSchema.ScaleOut(evenSecond) to listOf(90, 45, 20, 10),
                ExitTransitionSchema.ScaleOut(evenSecond, targetScale = 2f) to listOf(70, 35, 60, 30),
                ExitTransitionSchema.ShrinkOut(evenSecond) to listOf(90, 45, 20, 10)
            )
        }

        forEachCase(table) { (exit, expected) ->
            given { showStill(middle(revealed(exit = listOf(exit)))) }

            val halfway = whenever {
                command(play(reverse = true))
                after(500)
                redInTheRoom().also { after(700) }
            }

            then {
                assertNear(expected, halfway, 3)
                assertFalse(isShown("red"), "at the end")
            }
        }
    }

    @Test
    fun aFadeStartsAndEndsAtItsOwnOpacity() = tileScreenTest {
        given {
            showStill(room(revealed(visible = false, enter = listOf(EnterTransitionSchema.FadeIn(evenSecond, 0.6f)), exit = listOf(ExitTransitionSchema.FadeOut(evenSecond, 0.4f)))))
            command(play())
            after(500)
            assertNear(0.8f, opacityAt(20, 10))
        }

        whenever {
            after(700)
            command(play(reverse = true))
            after(500)
        }

        then { assertNear(0.7f, opacityAt(20, 10)) }
    }

    @Test
    fun theTilesBelowMoveAtOnceOrAlongTheAnimatedSize() = tileScreenTest {
        forEachCase(listOf(Triple(null, listOf(0, 20, 20, 20, 0), 0), Triple(evenSecond, listOf(0, 10, 20, 10, 0), 1))) { (animateSize, expected, tolerance) ->
            given { showStill(above(revealed(visible = false, animateSize = animateSize))) }

            val tops = whenever {
                val tops = mutableListOf(topOfTheTileBelow())
                listOf(false, true).forEach { reverse ->
                    command(play(reverse = reverse))
                    after(500)
                    tops += topOfTheTileBelow()
                    after(700)
                    tops += topOfTheTileBelow()
                }
                tops
            }

            then { assertNear(expected, tops, tolerance) }
        }
    }

    @Test
    fun aTransitionThatAlreadyChangesTheSizeKeepsItsPace() = tileScreenTest {
        val quick = given { AnimationSpecSchema.Tween(200, 0, EasingType.LINEAR) }

        given {
            showStill(above(revealed(visible = false, enter = listOf(EnterTransitionSchema.ExpandIn(evenSecond)), exit = listOf(ExitTransitionSchema.ShrinkOut(evenSecond)), animateSize = quick)))
            command(play())
            after(500)
            assertNear(listOf(10), listOf(topOfTheTileBelow()), 1, "coming")
        }

        whenever {
            after(700)
            command(play(reverse = true))
            after(500)
        }

        then { assertNear(listOf(10), listOf(topOfTheTileBelow()), 1, "leaving") }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        val tile = given { decodeTile("""{"type":"AnimatedVisibility",$REQUIRED,"enter":[],"exit":[],"tiles":[]}""") }

        given {
            assertEquals(revealed(enter = emptyList(), exit = emptyList(), base = Base(emptyList(), style = tile.style)).copy(events = null), tile)
        }

        whenever { show(tile) }

        then { node().assertExists() }
    }
}
