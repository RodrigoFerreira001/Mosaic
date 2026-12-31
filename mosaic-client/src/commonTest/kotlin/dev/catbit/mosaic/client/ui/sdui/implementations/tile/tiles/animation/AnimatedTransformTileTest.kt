package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation

import dev.catbit.mosaic.client.extensions.toComposeEasing
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.Base
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.isAContainer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.place
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.sized
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.square
import dev.catbit.mosaic.core.data.schemas.animation.AnimatedValuesSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationDirection
import dev.catbit.mosaic.core.data.schemas.animation.AnimationIterations
import dev.catbit.mosaic.core.data.schemas.animation.AnimationKeyframeSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.EasingType
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedTransformTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.toPersistentList

class AnimatedTransformTileTest : PlatformUiTest() {

    private fun animated(
        from: AnimatedValuesSchema = AnimatedValuesSchema(),
        to: AnimatedValuesSchema = AnimatedValuesSchema(),
        base: Base = Base(listOf(red()), style = sized()),
        keyframes: List<AnimationKeyframeSchema>? = null,
        spec: AnimationSpecSchema = evenSecond,
        iterations: AnimationIterations = AnimationIterations.Finite(1),
        direction: AnimationDirection = AnimationDirection.Normal,
        delayMillis: Int = 0,
        autoPlay: Boolean = false,
        origin: Pair<Float, Float> = 0.5f to 0.5f
    ) = AnimatedTransformTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, visibility = base.visibility, from = from, to = to, keyframes = keyframes?.toPersistentList(),
        spec = spec, iterations = iterations, direction = direction, delayMillis = delayMillis, autoPlay = autoPlay,
        transformOriginX = origin.first, transformOriginY = origin.second
    )

    /** A tile that goes from the left of the room to 100 to the right, so that the left of what it draws is its progress. */
    private fun running(
        spec: AnimationSpecSchema = evenSecond,
        iterations: AnimationIterations = AnimationIterations.Finite(1),
        direction: AnimationDirection = AnimationDirection.Normal,
        delayMillis: Int = 0,
        autoPlay: Boolean = false
    ) = room(
        animated(
            to = AnimatedValuesSchema(translationX = 100f), base = Base(listOf(red()), animationListeners, style = sized()),
            spec = spec, iterations = iterations, direction = direction, delayMillis = delayMillis, autoPlay = autoPlay
        )
    )

    private fun TileScreen.progress() = checkNotNull(redInTheRoom()).first() / 100f

    @Test
    fun itIsAContainer() = tileScreenTest {
        isAContainer { animated(base = it) }
    }

    @Test
    fun itStacksItsChildren() = tileScreenTest {
        whenever { show(animated(base = Base(listOf(square("i0", 20), square("i1", 40)), style = sized()))) }

        then { assertEquals(listOf("0,0 20x20", "0,0 40x40"), List(2) { place("i$it") }) }
    }

    @Test
    fun eachValueMovesWhatIsDrawnAndNotTheLayout() = tileScreenTest {
        class Drawn(val name: String, val fraction: Float, val from: AnimatedValuesSchema, val to: AnimatedValuesSchema, val expected: List<Int>, val tolerance: Int = 1) {
            override fun toString() = name
        }

        val neutral = given { AnimatedValuesSchema() }

        val table = given {
            listOf(
                Drawn("nothing", 1f, neutral, neutral, listOf(80, 40, 40, 20), 0),
                Drawn("translationX", 0.5f, AnimatedValuesSchema(translationX = -40f), AnimatedValuesSchema(translationX = 20f), listOf(70, 40, 40, 20)),
                Drawn("translationY", 0.5f, AnimatedValuesSchema(translationY = -40f), AnimatedValuesSchema(translationY = 20f), listOf(80, 30, 40, 20)),
                Drawn("scaleX", 1f, neutral, AnimatedValuesSchema(scaleX = 2f), listOf(60, 40, 80, 20)),
                Drawn("scaleY", 1f, neutral, AnimatedValuesSchema(scaleY = 2f), listOf(80, 30, 40, 40)),
                Drawn("rotationZ", 1f, neutral, AnimatedValuesSchema(rotationZ = 90f), listOf(90, 30, 20, 40)),
                Drawn("rotationX", 1f, neutral, AnimatedValuesSchema(rotationX = 60f), listOf(80, 45, 40, 10), 2),
                Drawn("rotationY", 1f, neutral, AnimatedValuesSchema(rotationY = 60f), listOf(90, 40, 20, 20), 2),
                Drawn("the values it starts from", 0f, AnimatedValuesSchema(scaleX = 2f), neutral, listOf(60, 40, 80, 20)),
                Drawn("back to the neutral value", 0.5f, AnimatedValuesSchema(scaleX = 3f), neutral, listOf(60, 40, 80, 20))
            )
        }

        forEachCase(table) { drawn ->
            given { showStill(middle(animated(drawn.from, drawn.to))) }

            whenever { command(seek(drawn.fraction)) }

            then {
                assertNear(drawn.expected, redInTheRoom(), drawn.tolerance)
                assertEquals("40x20", node().fetchSemanticsNode().size.run { "${width}x$height" })
            }
        }
    }

    @Test
    fun theTranslationIsInDp() = tileScreenTest(density = 2f) {
        whenever { showStill(room(animated(AnimatedValuesSchema(translationX = 30f, translationY = 10f)))) }

        then { assertNear(listOf(60, 20, 80, 40), redInTheRoom()) }
    }

    @Test
    fun theOpacityStaysBetweenNothingAndAll() = tileScreenTest {
        forEachCase(listOf(0f to 0f, 0.25f to 0.25f, 1f to 1f, -1f to 0f, 3f to 1f)) { (alpha, shown) ->
            whenever { showStill(room(animated(AnimatedValuesSchema(alpha = alpha)))) }

            then { assertNear(shown, opacityAt(20, 10), message = "alpha $alpha") }
        }
    }

    @Test
    fun itTurnsAndGrowsAroundItsOrigin() = tileScreenTest {
        val doubled = given { AnimatedValuesSchema(scaleX = 2f, scaleY = 2f) }

        val table = given {
            mapOf(
                animated(doubled, origin = 0.5f to 0.5f) to listOf(60, 30, 80, 40),
                animated(doubled, origin = 0f to 0f) to listOf(80, 40, 80, 40),
                animated(doubled, origin = 1f to 0f) to listOf(40, 40, 80, 40),
                animated(doubled, origin = 0f to 1f) to listOf(80, 20, 80, 40),
                animated(AnimatedValuesSchema(rotationZ = 180f), origin = 1f to 0.5f) to listOf(120, 40, 40, 20)
            )
        }

        forEachCase(table) { (tile, drawn) ->
            whenever { showStill(middle(tile)) }

            then { assertNear(drawn, redInTheRoom()) }
        }
    }

    @Test
    fun theKeyframesAreGoneThroughInOrder() = tileScreenTest {
        fun TileScreen.at(fraction: Float, x: Float? = null, y: Float? = null) = AnimationKeyframeSchema(fraction, AnimatedValuesSchema(translationX = x, translationY = y))

        val frames = given { listOf(at(0.75f, x = 20f), at(0.25f, x = 100f), at(0.5f, y = 40f), at(0f, x = 150f), at(1f, x = 150f)) }

        given { showStill(room(animated(to = AnimatedValuesSchema(translationX = 60f), keyframes = frames))) }

        forEachCase(listOf(0f to (0 to 0), 0.125f to (50 to 10), 0.25f to (100 to 20), 0.5f to (60 to 40), 0.75f to (20 to 20), 1f to (60 to 0))) { (fraction, spot) ->
            whenever { command(seek(fraction)) }

            then { assertNear(listOf(spot.first, spot.second, 40, 20), redInTheRoom(), message = "at $fraction") }
        }
    }

    @Test
    fun itWaitsForACommand() = tileScreenTest {
        whenever {
            showStill(running())
            after(1500)
        }

        then {
            assertEquals(0f, progress())
            assertEquals(emptyList(), harness.received)
        }
    }

    @Test
    fun itPlaysByItselfWhenToldTo() = tileScreenTest {
        given { showStill(running(autoPlay = true)) }

        given {
            after(500)
            assertNear(0.5f, progress())
        }

        whenever { after(600) }

        then {
            assertEquals(1f, progress())
            assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "end" to null), harness.received)
        }
    }

    @Test
    fun playRunsItToTheEnd() = tileScreenTest {
        given { showStill(running()) }

        given {
            command(play())
            after(600)
            assertNear(0.6f, progress(), message = "on the way")
        }

        whenever { after(600) }

        then {
            assertEquals(1f, progress())
            assertEquals(listOf("start", "end"), harness.ran)
        }
    }

    @Test
    fun playFromTheStartRestartsARunningOne() = tileScreenTest {
        given {
            showStill(running())
            command(play())
            after(600)
        }

        whenever {
            command(play(fromStart = true))
            after(100)
        }

        then {
            assertNear(0.11f, progress(), 0.05f)
            assertEquals(listOf("start", "start"), harness.ran)
        }
    }

    @Test
    fun playNotFromTheStartLeavesARunningOneGoing() = tileScreenTest {
        given {
            showStill(running())
            command(play())
            after(600)
        }

        whenever {
            command(play(fromStart = false))
            after(100)
        }

        then {
            assertNear(0.72f, progress(), 0.05f)
            assertEquals(listOf("start"), harness.ran)
        }
    }

    @Test
    fun playInReverseGoesBackToTheStart() = tileScreenTest {
        given { showStill(running()) }

        given {
            command(play(reverse = true))
            after(300)
            assertNear(0.7f, progress(), message = "on the way")
        }

        whenever { after(800) }

        then { assertEquals(0f, progress()) }
    }

    @Test
    fun theSpeedMultipliesThePaceAndAnInvalidOneIsOne() = tileScreenTest {
        forEachCase(mapOf(2f to 0.6f, 0f to 0.3f, -1f to 0.3f, Float.NaN to 0.3f)) { (speed, expected) ->
            given { showStill(running()) }

            whenever {
                command(play(speed = speed))
                after(300)
            }

            then { assertNear(expected, progress(), 0.05f, "speed $speed") }
        }
    }

    @Test
    fun pauseAndResumeDoNothingToOneThatIsNotRunning() = tileScreenTest {
        given { showStill(running()) }

        whenever {
            command(pause(), resume())
            after(300)
        }

        then {
            assertEquals(0f, progress())
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun pauseHoldsItWhereItIs() = tileScreenTest {
        given {
            showStill(running())
            command(play())
            after(300)
            command(pause())
        }

        val held = given { progress() }

        whenever { after(1000) }

        then {
            assertNear(0.3f, held)
            assertEquals(held, progress())
            assertEquals(listOf("start"), harness.ran)
        }
    }

    @Test
    fun resumeGoesOnFromWhereItWasHeldWithoutAnotherStart() = tileScreenTest {
        given {
            showStill(running())
            command(play())
            after(300)
            command(pause())
        }

        given {
            command(resume())
            after(300)
            assertNear(0.6f, progress(), 0.05f)
        }

        whenever { after(500) }

        then {
            assertEquals(1f, progress())
            assertEquals(listOf("start", "end"), harness.ran)
        }
    }

    @Test
    fun stopDoesNothingToOneThatIsNotRunning() = tileScreenTest {
        given { showStill(running()) }

        whenever { command(stop()) }

        then { assertEquals(emptyList(), harness.ran) }
    }

    @Test
    fun stopGoesBackToTheStartAndTellsItWasCancelled() = tileScreenTest {
        given {
            showStill(running())
            command(play())
            after(300)
        }

        whenever {
            command(stop())
            after(100)
        }

        then {
            assertEquals(0f, progress())
            assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "cancel" to null), harness.received)
        }
    }

    @Test
    fun stopWithoutAResetLeavesItWhereItIsForPlayToGoOn() = tileScreenTest {
        given {
            showStill(running())
            command(play())
            after(300)
            command(stop(reset = false))
        }

        val left = given { progress() }

        given {
            after(500)
            assertNear(0.3f, left)
            assertEquals(left, progress())
            assertEquals(listOf("start", "cancel"), harness.ran)
        }

        whenever {
            command(play(fromStart = false))
            after(300)
        }

        then { assertNear(0.6f, progress(), 0.05f, "it goes on from where it was left") }
    }

    @Test
    fun seekGoesToAFractionOfTheTimeAndHoldsIt() = tileScreenTest {
        val easedHalf = given { EasingType.EASE_IN.toComposeEasing().transform(0.5f) }

        given { showStill(running(spec = AnimationSpecSchema.Tween(1000, 0, EasingType.EASE_IN))) }

        forEachCase(mapOf(1f to 1f, 0f to 0f, 7f to 1f, -7f to 0f, 0.5f to easedHalf)) { (fraction, shown) ->
            whenever {
                command(seek(fraction))
                after(300)
            }

            then { assertNear(shown, progress(), 0.015f, "at $fraction") }
        }

        then { assertEquals(emptyList(), harness.ran) }
    }

    @Test
    fun resumeRunsTheRestAfterASeek() = tileScreenTest {
        given {
            showStill(running())
            command(seek(0.5f))
        }

        whenever {
            command(resume())
            after(600)
        }

        then {
            assertEquals(1f, progress())
            assertEquals(listOf("end"), harness.ran)
        }
    }

    @Test
    fun aCommandForAnotherTileIsNotHeard() = tileScreenTest {
        given { showStill(running(autoPlay = true)) }

        whenever {
            after(100)
            command(play("other"), pause("other"), stop(tile = "other"), seek(0f, "other"), resume("other"))
            after(400)
        }

        then {
            assertNear(0.52f, progress(), 0.05f)
            assertEquals(listOf("start"), harness.ran)
        }
    }

    @Test
    fun eachDirectionGoesItsWayInEachIteration() = tileScreenTest {
        forEachCase(mapOf(
            AnimationDirection.Normal to listOf(0.25f, 0.25f, 0.25f, 1f),
            AnimationDirection.Reverse to listOf(0.75f, 0.75f, 0.75f, 0f),
            AnimationDirection.Alternate to listOf(0.25f, 0.75f, 0.25f, 1f)
        )) { (direction, expected) ->
            given {
                showStill(running(iterations = AnimationIterations.Finite(3), direction = direction, autoPlay = true))
                after(250)
            }

            val shown = whenever { List(4) { progress().also { after(1000) } } }

            then {
                expected.zip(shown).forEachIndexed { index, (at, was) -> assertNear(at, was, 0.08f, "$direction, iteration ${index + 1}") }
                assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "repeat" to 2, "repeat" to 3, "end" to null), harness.received, "$direction")
            }
        }
    }

    @Test
    fun anInfiniteOneTellsTheNumberOfEachIterationAndNeverEnds() = tileScreenTest {
        whenever {
            showStill(running(iterations = AnimationIterations.Infinite, autoPlay = true))
            after(5300)
        }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("start" to null) + (2..6).map { "repeat" to it }, harness.received) }
    }

    @Test
    fun noIterationsAreOne() = tileScreenTest {
        whenever {
            showStill(running(iterations = AnimationIterations.Finite(0), autoPlay = true))
            after(1500)
        }

        then { assertEquals(listOf("start", "end"), harness.ran) }
    }

    @Test
    fun theDelayHoldsItsStart() = tileScreenTest {
        given {
            showStill(running(delayMillis = 400, autoPlay = true))
            after(300)
            assertEquals(0f, progress())
        }

        given { assertEquals(listOf("start"), harness.ran) }

        whenever { after(600) }

        then { assertNear(0.5f, progress(), 0.05f) }
    }

    @Test
    fun aSpringHasAPaceOfItsOwn() = tileScreenTest {
        given { showStill(running(spec = AnimationSpecSchema.Spring(dampingRatio = 0.3f, stiffness = 200f), autoPlay = true)) }

        val seen = given { List(40) { after(32); progress() } }

        given { assertTrue(seen.max() > 1.1f, "it goes past the end: $seen") }

        whenever { after(3000) }

        then {
            assertEquals(1f, progress())
            assertEquals(listOf("start", "end"), harness.ran)
        }
    }

    @Test
    fun leavingTheScreenWhileRunningTellsItWasCancelled() = tileScreenTest {
        given {
            showStill(running(autoPlay = true))
            after(300)
            update("visibility" to "GONE")
            after(100)
            node().assertDoesNotExist()
            assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "cancel" to null), harness.received)
            showStill(running(autoPlay = true))
        }

        whenever {
            after(1200)
            update("visibility" to "GONE")
            after(100)
        }

        then { assertEquals(listOf("start", "end"), harness.ran) }
    }

    @Test
    fun newValuesApplyWhereItStands() = tileScreenTest {
        given { showStill(running()) }

        whenever {
            command(seek(1f))
            update("to" to mapOf("translationX" to 50.0))
            after(50)
        }

        then { assertNear(0.5f, progress(), message = "new values where it stands") }
    }

    @Test
    fun aNewSpecChangesThePace() = tileScreenTest {
        given {
            showStill(running())
            command(seek(1f))
            update("to" to mapOf("translationX" to 50.0))
            after(50)
        }

        given {
            update("spec" to mapOf("type" to "tween", "durationMillis" to 200, "easing" to "LINEAR"), "to" to mapOf("translationX" to 100.0))
            after(50)
            command(play())
            after(100)
            assertNear(0.5f, progress(), 0.1f, "the new pace")
        }

        whenever { after(200) }

        then { assertEquals(1f, progress()) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsStandsStill() = tileScreenTest {
        val tile = given { decodeTile("""{"type":"AnimatedTransform",$REQUIRED,"tiles":[]}""") }

        given {
            assertEquals(animated(base = Base(emptyList(), style = tile.style), spec = AnimationSpecSchema.Tween()).copy(events = null), tile)
        }

        whenever { show(tile) }

        then { node().assertExists() }
    }
}
