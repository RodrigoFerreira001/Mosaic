package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation

import androidx.compose.ui.graphics.Color
import dev.catbit.mosaic.client.logger.Level
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.Base
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.block
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.isAContainer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.isShown
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.place
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.sizeOf
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.sized
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.square
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.ContentTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.OffsetType
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedContentTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

class AnimatedContentTileTest : PlatformUiTest() {

    private val crossfade = ContentTransitionSchema(
        enter = persistentListOf(EnterTransitionSchema.FadeIn(evenSecond)), exit = persistentListOf(ExitTransitionSchema.FadeOut(evenSecond))
    )

    private fun entry(key: String, vararg tiles: TileSchema) = AnimatedContentTileSchema.Entry(key, tiles.toList().toPersistentList())

    /** A red tile, a taller and wider green one, and nothing. */
    private val entries = listOf(entry("red", red()), entry("green", block("green", 80, 60, "#00FF00")), entry("empty"))

    private fun swapping(
        currentKey: String = "red",
        contents: List<AnimatedContentTileSchema.Entry> = entries,
        transition: ContentTransitionSchema = crossfade,
        animateSize: AnimationSpecSchema? = null,
        base: Base = Base(emptyList(), animationListeners, style = sized())
    ) = AnimatedContentTileSchema(
        id = TILE, events = base.events.toPersistentList(), style = base.style, searchableTerms = null, visibility = base.visibility,
        currentKey = currentKey, contents = contents.toPersistentList(), transition = transition, animateSize = animateSize
    )

    private fun TileScreen.shown() = listOf("red", "green").filter { isShown(it) }

    @Test
    fun itIsAContainer() = tileScreenTest {
        isAContainer { swapping("a", listOf(entry("a", *it.tiles.toTypedArray())), base = it) }
    }

    @Test
    fun theTilesOfAnEntryAreStacked() = tileScreenTest {
        whenever { showStill(room(swapping("a", listOf(entry("a", square("i0", 20), square("i1", 40)))))) }

        then { assertEquals(listOf("0,0 20x20", "0,0 40x40"), List(2) { place("i$it") }) }
    }

    @Test
    fun itShowsTheEntryOfTheKey() = tileScreenTest {
        val table = given {
            mapOf(
                swapping("red") to listOf("red"),
                swapping("green") to listOf("green"),
                swapping("a", listOf(entry("a", red()), entry("a", block("green", 80, 60)))) to listOf("red")
            )
        }

        forEachCase(table) { (tile, expected) ->
            whenever {
                showStill(room(tile))
                after(1500)
            }

            then {
                assertEquals(expected, shown(), "the first of the entries of the key")
                assertEquals(emptyList(), harness.ran, "the first entry is not a swap")
            }
        }
    }

    @Test
    fun aKeyWithNoEntryShowsNothingAndIsLogged() = tileScreenTest {
        fun TileScreen.warnings() = harness.screen.logger.messages.filter { it.first == Level.WARNING && "no entry for key 'nope' in tile '$TILE'" in it.second }

        whenever {
            showStill(room(swapping("nope")))
            after(100)
        }

        then {
            assertEquals(emptyList(), shown())
            assertEquals(1, warnings().size)
        }
    }

    @Test
    fun anEntryIsShownAfterAKeyWithNone() = tileScreenTest {
        given {
            showStill(room(swapping("nope")))
            after(100)
        }

        whenever {
            update("currentKey" to "red")
            after(1100)
        }

        then { assertEquals(listOf("red"), shown()) }
    }

    @Test
    fun goingToAKeyWithNoEntryShowsNothingAndIsLoggedAgain() = tileScreenTest {
        fun TileScreen.warnings() = harness.screen.logger.messages.filter { it.first == Level.WARNING && "no entry for key 'nope' in tile '$TILE'" in it.second }

        given {
            showStill(room(swapping("nope")))
            after(100)
            update("currentKey" to "red")
            after(1100)
        }

        whenever {
            update("currentKey" to "nope")
            after(1100)
        }

        then {
            assertEquals(emptyList(), shown())
            assertEquals(2, warnings().size)
        }
    }

    @Test
    fun aNewKeyFadesBetweenTheEntriesAndTellsTheStart() = tileScreenTest {
        given { showStill(room(swapping())) }

        whenever {
            update("currentKey" to "green")
            after(500)
        }

        then {
            assertEquals(listOf("red", "green"), shown())
            assertNear(0.5f, 1f - pixels("room").at(70, 50).red, 0.08f, "the green one, over nothing")
            assertEquals(listOf("start"), harness.ran)
        }
    }

    @Test
    fun aSwapThatEndedLeavesOnlyTheNewEntryAndTellsTheEnd() = tileScreenTest {
        given { showStill(room(swapping())) }

        whenever {
            update("currentKey" to "green")
            after(500)
            after(700)
        }

        then {
            assertEquals(listOf("green"), shown())
            assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "end" to null), harness.received)
        }
    }

    @Test
    fun theSameKeyAndTheCommandsSwapNothing() = tileScreenTest {
        given {
            showStill(room(swapping()))
            update("currentKey" to "green")
            after(500)
            after(700)
        }

        whenever {
            update("currentKey" to "green")
            after(1100)
            command(play(), seek(0f), pause(), resume(), stop())
            after(1100)
        }

        then {
            assertEquals(listOf("green"), shown())
            assertEquals(listOf("start", "end"), harness.ran, "the same key and the commands swap nothing")
        }
    }

    @Test
    fun eachEntryMovesItsOwnWay() = tileScreenTest {
        val slide = given {
            ContentTransitionSchema(
                persistentListOf(EnterTransitionSchema.SlideInHorizontally(evenSecond, OffsetType.Fixed(100))), persistentListOf(ExitTransitionSchema.SlideOutVertically(evenSecond, OffsetType.Fixed(50)))
            )
        }

        given {
            showStill(room(swapping("green", transition = slide)))
            update("currentKey" to "red")
        }

        val pixels = whenever {
            after(500)
            pixels("room")
        }

        then {
            assertNear(listOf(50, 0, 40, 20), redInTheRoom(), 4, "coming from the right")
            assertNear(listOf(0, 25), checkNotNull(pixels.boundsOf(Color.Green)).take(2), 3, "leaving downwards")
        }
    }

    @Test
    fun anotherKeyHalfwayCancelsTheSwap() = tileScreenTest {
        given { showStill(room(swapping())) }

        given {
            update("currentKey" to "green")
            after(300)
            update("currentKey" to "empty")
            after(300)
            assertEquals(listOf("start", "cancel", "start"), harness.ran)
        }

        whenever { after(1500) }

        then {
            assertEquals(emptyList(), shown())
            assertEquals(listOf("start", "cancel", "start", "end"), harness.ran)
        }
    }

    @Test
    fun leavingTheScreenHalfwayTellsItWasCancelled() = tileScreenTest {
        given { showStill(room(swapping())) }

        whenever {
            update("currentKey" to "green")
            after(300)
            update("visibility" to "GONE")
            after(100)
        }

        then { assertEquals(listOf("start", "cancel"), harness.ran) }
    }

    @Test
    fun withNoTransitionTheContentIsReplacedAtOnce() = tileScreenTest {
        given { showStill(room(swapping(transition = ContentTransitionSchema()))) }

        whenever {
            update("currentKey" to "green")
            after(64)
        }

        then {
            assertEquals(listOf("green"), shown())
            assertNear(1f, 1f - pixels("room").at(10, 10).red)
            assertEquals(listOf("start", "end"), harness.ran)
        }
    }

    @Test
    fun theTilesBelowMoveAtOnceOrAlongTheAnimatedSize() = tileScreenTest {
        fun TileScreen.top() = place("below").substringBefore(" ").substringAfter(",").toInt()

        forEachCase(listOf(Triple(null, listOf(20, 60, 60), 0), Triple(evenSecond, listOf(20, 40, 60), 2))) { (animateSize, expected, tolerance) ->
            val before = given {
                showStill(room(column("list", swapping(animateSize = animateSize), block("below", 10, 10))))
                top()
            }

            val (halfway, end) = whenever {
                update("currentKey" to "green")
                after(500)
                val halfway = top()
                after(700)
                halfway to top()
            }

            then { assertNear(expected, listOf(before, halfway, end), tolerance) }
        }
    }

    @Test
    fun theTilesOfEveryEntryAreReachedByTheEvents() = tileScreenTest {
        val smaller = given {
            mapOf("size" to mapOf("width" to mapOf("type" to "fixed", "value" to 30), "height" to mapOf("type" to "fixed", "value" to 30)))
        }

        given {
            show(room(swapping(transition = ContentTransitionSchema())))
            update("style" to smaller, id = "green")
            update("currentKey" to "green")
            assertEquals("30x30", sizeOf("green"))
        }

        whenever {
            update("style" to smaller, id = "green")
            update("currentKey" to "red")
        }

        then { assertEquals("40x20", sizeOf("red")) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsSwapsAtOnce() = tileScreenTest {
        val tile = given { decodeTile("""{"type":"AnimatedContent",$REQUIRED,"currentKey":"a","contents":[{"key":"a","tiles":[]}]}""") }

        given {
            assertEquals(swapping("a", listOf(entry("a")), ContentTransitionSchema(), base = Base(emptyList(), style = tile.style)).copy(events = null), tile)
        }

        whenever { show(tile) }

        then { node().assertExists() }
    }
}
