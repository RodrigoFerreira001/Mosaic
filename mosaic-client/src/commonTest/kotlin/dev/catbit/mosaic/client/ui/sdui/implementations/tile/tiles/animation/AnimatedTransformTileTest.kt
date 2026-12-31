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
    fun itIsAContainer() = tileScreenTest { isAContainer { animated(base = it) } }

    @Test
    fun itStacksItsChildren() = tileScreenTest {
        show(animated(base = Base(listOf(square("i0", 20), square("i1", 40)), style = sized())))
        assertEquals(listOf("0,0 20x20", "0,0 40x40"), List(2) { place("i$it") })
    }

    @Test
    fun eachValueMovesWhatIsDrawnAndNotTheLayout() = tileScreenTest {
        suspend fun drawnAt(fraction: Float, from: AnimatedValuesSchema, to: AnimatedValuesSchema, name: String, expected: List<Int>, tolerance: Int = 1) {
            showStill(middle(animated(from, to)))
            command(seek(fraction))
            assertNear(expected, redInTheRoom(), tolerance, name)
            assertEquals("40x20", node().fetchSemanticsNode().size.run { "${width}x$height" }, name)
        }
        val neutral = AnimatedValuesSchema()
        drawnAt(1f, neutral, neutral, "nothing", listOf(80, 40, 40, 20), 0)
        drawnAt(0.5f, AnimatedValuesSchema(translationX = -40f), AnimatedValuesSchema(translationX = 20f), "translationX", listOf(70, 40, 40, 20))
        drawnAt(0.5f, AnimatedValuesSchema(translationY = -40f), AnimatedValuesSchema(translationY = 20f), "translationY", listOf(80, 30, 40, 20))
        drawnAt(1f, neutral, AnimatedValuesSchema(scaleX = 2f), "scaleX", listOf(60, 40, 80, 20))
        drawnAt(1f, neutral, AnimatedValuesSchema(scaleY = 2f), "scaleY", listOf(80, 30, 40, 40))
        drawnAt(1f, neutral, AnimatedValuesSchema(rotationZ = 90f), "rotationZ", listOf(90, 30, 20, 40))
        drawnAt(1f, neutral, AnimatedValuesSchema(rotationX = 60f), "rotationX", listOf(80, 45, 40, 10), 2)
        drawnAt(1f, neutral, AnimatedValuesSchema(rotationY = 60f), "rotationY", listOf(90, 40, 20, 20), 2)
        drawnAt(0f, AnimatedValuesSchema(scaleX = 2f), neutral, "the values it starts from", listOf(60, 40, 80, 20))
        drawnAt(0.5f, AnimatedValuesSchema(scaleX = 3f), neutral, "back to the neutral value", listOf(60, 40, 80, 20))
    }

    @Test
    fun theTranslationIsInDp() = tileScreenTest(density = 2f) {
        showStill(room(animated(AnimatedValuesSchema(translationX = 30f, translationY = 10f))))
        assertNear(listOf(60, 20, 80, 40), redInTheRoom())
    }

    @Test
    fun theOpacityStaysBetweenNothingAndAll() = tileScreenTest {
        listOf(0f to 0f, 0.25f to 0.25f, 1f to 1f, -1f to 0f, 3f to 1f).forEach { (alpha, shown) ->
            showStill(room(animated(AnimatedValuesSchema(alpha = alpha))))
            assertNear(shown, opacityAt(20, 10), message = "alpha $alpha")
        }
    }

    @Test
    fun itTurnsAndGrowsAroundItsOrigin() = tileScreenTest {
        val doubled = AnimatedValuesSchema(scaleX = 2f, scaleY = 2f)
        mapOf(
            (0.5f to 0.5f) to listOf(60, 30, 80, 40), (0f to 0f) to listOf(80, 40, 80, 40),
            (1f to 0f) to listOf(40, 40, 80, 40), (0f to 1f) to listOf(80, 20, 80, 40)
        ).forEach { (origin, drawn) ->
            showStill(middle(animated(doubled, origin = origin)))
            assertNear(drawn, redInTheRoom(), message = "$origin")
        }
        showStill(middle(animated(AnimatedValuesSchema(rotationZ = 180f), origin = 1f to 0.5f)))
        assertNear(listOf(120, 40, 40, 20), redInTheRoom())
    }

    @Test
    fun theKeyframesAreGoneThroughInOrder() = tileScreenTest {
        fun at(fraction: Float, x: Float? = null, y: Float? = null) = AnimationKeyframeSchema(fraction, AnimatedValuesSchema(translationX = x, translationY = y))
        val frames = listOf(at(0.75f, x = 20f), at(0.25f, x = 100f), at(0.5f, y = 40f), at(0f, x = 150f), at(1f, x = 150f))
        showStill(room(animated(to = AnimatedValuesSchema(translationX = 60f), keyframes = frames)))

        listOf(0f to (0 to 0), 0.125f to (50 to 10), 0.25f to (100 to 20), 0.5f to (60 to 40), 0.75f to (20 to 20), 1f to (60 to 0)).forEach { (fraction, spot) ->
            command(seek(fraction))
            assertNear(listOf(spot.first, spot.second, 40, 20), redInTheRoom(), message = "at $fraction")
        }
    }

    @Test
    fun itWaitsForACommandUnlessToldToPlay() = tileScreenTest {
        showStill(running())
        after(1500)
        assertEquals(0f, progress())
        assertEquals(emptyList(), harness.received)

        showStill(running(autoPlay = true))
        after(500)
        assertNear(0.5f, progress())
        after(600)
        assertEquals(1f, progress())
        assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "end" to null), harness.received)
    }

    @Test
    fun playHasItsWaysToStart() = tileScreenTest {
        showStill(running())
        command(play())
        after(600)
        assertNear(0.6f, progress(), message = "playing")
        command(play(fromStart = false))
        after(100)
        assertNear(0.72f, progress(), 0.05f, "a running one goes on")
        command(play())
        after(100)
        assertNear(0.11f, progress(), 0.05f, "from the start")
        after(1000)
        assertEquals(1f, progress())
        assertEquals(listOf("start", "start", "end"), harness.ran)

        command(play(reverse = true))
        after(300)
        assertNear(0.7f, progress(), message = "backwards")
        after(800)
        assertEquals(0f, progress())

        command(play(speed = 2f))
        after(300)
        assertNear(0.6f, progress(), 0.05f, "twice as fast")
        after(300)
        command(play(speed = 0f))
        after(300)
        assertNear(0.3f, progress(), message = "a speed of zero is the normal one")
    }

    @Test
    fun pauseHoldsItAndResumeGoesOn() = tileScreenTest {
        showStill(running())
        command(pause())
        command(resume())
        after(300)
        assertEquals(0f, progress(), "nothing to pause nor to resume")

        command(play())
        after(300)
        command(pause())
        val held = progress()
        after(1000)
        assertEquals(held, progress())
        assertNear(0.3f, held)

        command(resume())
        after(300)
        assertNear(0.6f, progress(), 0.05f)
        after(500)
        assertEquals(1f, progress())
        assertEquals(listOf("start", "end"), harness.ran)
    }

    @Test
    fun stopLeavesItWhereToldAndTells() = tileScreenTest {
        showStill(running())
        command(stop())
        assertEquals(emptyList(), harness.ran, "nothing to stop")

        command(play())
        after(300)
        command(stop(reset = false))
        val left = progress()
        after(500)
        assertEquals(left, progress())
        assertNear(0.3f, left)
        assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "cancel" to null), harness.received)

        command(play(fromStart = false))
        after(300)
        assertNear(0.6f, progress(), 0.05f, "it goes on from where it was left")
        command(stop())
        after(100)
        assertEquals(0f, progress())
        assertEquals(listOf("start", "cancel", "start", "cancel"), harness.ran)
    }

    @Test
    fun seekGoesThereAndHoldsIt() = tileScreenTest {
        showStill(running(spec = AnimationSpecSchema.Tween(1000, 0, EasingType.EASE_IN)))
        mapOf(1f to 1f, 0f to 0f, 7f to 1f, -7f to 0f, 0.5f to EasingType.EASE_IN.toComposeEasing().transform(0.5f)).forEach { (fraction, shown) ->
            command(seek(fraction))
            after(300)
            assertNear(shown, progress(), 0.015f, "at $fraction")
        }
        command(resume())
        after(600)
        assertEquals(1f, progress())
        assertEquals(listOf("end"), harness.ran)
    }

    @Test
    fun aCommandForAnotherTileIsNotHeard() = tileScreenTest {
        showStill(running(autoPlay = true))
        after(100)
        command(play("other"), pause("other"), stop(tile = "other"), seek(0f, "other"), resume("other"))
        after(400)
        assertNear(0.52f, progress(), 0.05f)
        assertEquals(listOf("start"), harness.ran)
    }

    @Test
    fun eachIterationTellsItsNumberAndGoesItsWay() = tileScreenTest {
        val first = 250L
        mapOf(AnimationDirection.Normal to listOf(0.25f, 0.25f, 0.25f), AnimationDirection.Reverse to listOf(0.75f, 0.75f, 0.75f), AnimationDirection.Alternate to listOf(0.25f, 0.75f, 0.25f))
            .forEach { (direction, progresses) ->
                showStill(running(iterations = AnimationIterations.Finite(3), direction = direction, autoPlay = true))
                progresses.forEachIndexed { index, expected ->
                    after(if (index == 0) first else 1000L)
                    assertNear(expected, progress(), 0.08f, "$direction, iteration ${index + 1}")
                }
                after(1000)
                assertEquals(if (direction == AnimationDirection.Reverse) 0f else 1f, progress(), "$direction, at the end")
                assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "repeat" to 2, "repeat" to 3, "end" to null), harness.received)
            }
        showStill(running(iterations = AnimationIterations.Infinite, autoPlay = true))
        after(5300)
        assertEquals(listOf<Any?>(2, 3, 4, 5, 6), harness.received.filter { it.first == "repeat" }.map { it.second })
        assertEquals(false, "end" in harness.ran)

        showStill(running(iterations = AnimationIterations.Finite(0), autoPlay = true))
        after(1500)
        assertEquals(listOf("start", "end"), harness.ran)
    }

    @Test
    fun theDelayHoldsItsStart() = tileScreenTest {
        showStill(running(delayMillis = 400, autoPlay = true))
        after(300)
        assertEquals(0f, progress())
        assertEquals(listOf("start"), harness.ran)
        after(600)
        assertNear(0.5f, progress(), 0.05f)
    }

    @Test
    fun aSpringHasAPaceOfItsOwn() = tileScreenTest {
        showStill(running(spec = AnimationSpecSchema.Spring(dampingRatio = 0.3f, stiffness = 200f), autoPlay = true))
        val seen = List(40) { after(32); progress() }
        assertTrue(seen.max() > 1.1f, "it goes past the end: $seen")
        after(3000)
        assertEquals(1f, progress())
        assertEquals(listOf("start", "end"), harness.ran)
    }

    @Test
    fun leavingTheScreenWhileRunningTellsItWasCancelled() = tileScreenTest {
        showStill(running(autoPlay = true))
        after(300)
        update("visibility" to "GONE")
        after(100)
        node().assertDoesNotExist()
        assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "cancel" to null), harness.received)

        showStill(running(autoPlay = true))
        after(1200)
        update("visibility" to "GONE")
        after(100)
        assertEquals(listOf("start", "end"), harness.ran)
    }

    @Test
    fun itFollowsTheServer() = tileScreenTest {
        showStill(running())
        command(seek(1f))
        update("to" to mapOf("translationX" to 50.0))
        after(50)
        assertNear(0.5f, progress(), message = "new values where it stands")

        update("spec" to mapOf("type" to "tween", "durationMillis" to 200, "easing" to "LINEAR"), "to" to mapOf("translationX" to 100.0))
        after(50)
        command(play())
        after(100)
        assertNear(0.5f, progress(), 0.1f, "the new pace")
        after(200)
        assertEquals(1f, progress())
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsStandsStill() = tileScreenTest {
        val tile = decodeTile("""{"type":"AnimatedTransform",$REQUIRED,"tiles":[]}""")
        assertEquals(animated(base = Base(emptyList(), style = tile.style), spec = AnimationSpecSchema.Tween()).copy(events = null), tile)
        show(tile)
        node().assertExists()
    }
}
