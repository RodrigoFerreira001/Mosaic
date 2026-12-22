package dev.catbit.mosaic.client.ui.sdui.foundation.animation

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.core.data.schemas.animation.AnimationDirection
import dev.catbit.mosaic.core.data.schemas.animation.AnimationIterations
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.EasingType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AnimationControllerTest : PlatformUiTest() {

    private class Probe {
        val log = mutableListOf<String>()
        lateinit var controller: AnimationController
    }

    private fun linear(ms: Int = 1000, delay: Int = 0) =
        AnimationSpecSchema.Tween(durationMillis = ms, delayMillis = delay, easing = EasingType.LINEAR)

    private fun run(config: AnimationController.Config?, block: ComposeUiTest.(Probe) -> Unit) = runComposeUiTest {
        mainClock.autoAdvance = false
        val probe = Probe()
        setContent {
            val scope = rememberCoroutineScope()
            probe.controller = remember {
                val onStart = { probe.log += "start" }
                val onRepeat = { iteration: Int -> probe.log += "repeat$iteration" }
                val onEnd = { probe.log += "end" }
                val onCancel = { probe.log += "cancel" }
                if (config == null) {
                    AnimationController(scope = scope, onStart = onStart, onRepeat = onRepeat, onEnd = onEnd, onCancel = onCancel)
                } else {
                    AnimationController(scope = scope, config = config, onStart = onStart, onRepeat = onRepeat, onEnd = onEnd, onCancel = onCancel)
                }
            }
        }
        block(probe)
    }

    @Test
    fun withoutAConfigOneDefaultTweenPlaysForward() = run(config = null) { p ->
        assertEquals(AnimationController.Config(), p.controller.config)

        p.controller.play()
        advance(150)
        assertEquals(AnimationController.State.Running, p.controller.state)
        advance(200)

        assertEquals(AnimationController.State.Finished, p.controller.state)
        assertEquals(1f, p.controller.progress)
        assertEquals(listOf("start", "end"), p.log)
    }

    private fun ComposeUiTest.advance(ms: Long) = mainClock.advanceTimeBy(ms)

    private fun assertNear(expected: Float, actual: Float, tolerance: Float = 0.06f) =
        assertTrue(kotlin.math.abs(expected - actual) <= tolerance, "expected ~$expected but was $actual")

    @Test
    fun aTweenRunsFromZeroToOneAndFinishes() = run(AnimationController.Config(spec = linear())) { p ->
        assertEquals(0f, p.controller.progress)
        assertEquals(AnimationController.State.Idle, p.controller.state)

        p.controller.play()
        advance(500)
        assertNear(0.5f, p.controller.progress)
        assertEquals(AnimationController.State.Running, p.controller.state)

        advance(600)
        assertEquals(1f, p.controller.progress)
        assertEquals(AnimationController.State.Finished, p.controller.state)
        assertEquals(listOf("start", "end"), p.log)
    }

    @Test
    fun pauseFreezesAndResumeContinuesWithTheRemainingTime() = run(AnimationController.Config(spec = linear())) { p ->
        p.controller.play()
        advance(400)
        p.controller.pause()
        val frozen = p.controller.progress
        assertNear(0.4f, frozen)
        assertEquals(AnimationController.State.Paused, p.controller.state)

        advance(1000)
        assertEquals(frozen, p.controller.progress)

        p.controller.resume()
        advance(300)
        assertNear(frozen + 0.3f, p.controller.progress)
        advance(400)
        assertEquals(AnimationController.State.Finished, p.controller.state)
        assertEquals(listOf("start", "end"), p.log)
    }

    @Test
    fun stopWithResetReturnsToTheFromValuesAndFiresCancel() = run(AnimationController.Config(spec = linear())) { p ->
        p.controller.play()
        advance(500)
        p.controller.stop()

        assertEquals(0f, p.controller.progress)
        assertEquals(AnimationController.State.Idle, p.controller.state)
        assertEquals(listOf("start", "cancel"), p.log)
        advance(1000)
        assertEquals(0f, p.controller.progress)
    }

    @Test
    fun stopWithoutResetKeepsTheProgressReached() = run(AnimationController.Config(spec = linear())) { p ->
        p.controller.play()
        advance(500)
        p.controller.stop(reset = false)

        assertNear(0.5f, p.controller.progress)
        advance(1000)
        assertNear(0.5f, p.controller.progress)
        assertEquals(listOf("start", "cancel"), p.log)
    }

    @Test
    fun playingWithoutFromStartContinuesAnIdleAnimationFromItsProgress() = run(AnimationController.Config(spec = linear())) { p ->
        p.controller.play()
        advance(500)
        p.controller.stop(reset = false)
        val kept = p.controller.progress

        p.controller.play(fromStart = false)
        assertNear(kept, p.controller.progress)
        advance(300)
        assertNear(kept + 0.3f, p.controller.progress)
        assertEquals(listOf("start", "cancel", "start"), p.log)
    }

    @Test
    fun playingWithoutFromStartResumesAPausedAnimationWithoutANewStart() = run(AnimationController.Config(spec = linear())) { p ->
        p.controller.play()
        advance(400)
        p.controller.pause()
        p.controller.play(fromStart = false)
        advance(700)

        assertEquals(AnimationController.State.Finished, p.controller.state)
        assertEquals(listOf("start", "end"), p.log)
    }

    @Test
    fun playingWithoutFromStartLeavesARunningAnimationAlone() = run(AnimationController.Config(spec = linear())) { p ->
        p.controller.play()
        advance(500)
        p.controller.play(fromStart = false)
        advance(100)

        assertNear(0.6f, p.controller.progress)
        assertEquals(listOf("start"), p.log)
    }

    @Test
    fun playingFromStartWhileRunningRestartsAndFiresStartAgain() = run(AnimationController.Config(spec = linear())) { p ->
        p.controller.play()
        advance(500)
        p.controller.play()
        assertEquals(0f, p.controller.progress)
        advance(200)
        assertNear(0.2f, p.controller.progress)
        assertEquals(listOf("start", "start"), p.log)
    }

    @Test
    fun aFinishedAnimationRestartsFromTheBeginning() = run(AnimationController.Config(spec = linear(200))) { p ->
        p.controller.play()
        advance(300)
        assertEquals(AnimationController.State.Finished, p.controller.state)

        p.controller.play(fromStart = false)
        assertEquals(0f, p.controller.progress)
        assertEquals(AnimationController.State.Running, p.controller.state)
        assertEquals(listOf("start", "end", "start"), p.log)
    }

    @Test
    fun commandsOutsideTheirStateDoNothing() = run(AnimationController.Config(spec = linear())) { p ->
        p.controller.pause()
        p.controller.resume()
        p.controller.stop()

        assertEquals(AnimationController.State.Idle, p.controller.state)
        assertEquals(0f, p.controller.progress)
        assertEquals(emptyList(), p.log)
    }

    @Test
    fun seekClampsToTheUnitRangeAndPauses() = run(AnimationController.Config(spec = linear())) { p ->
        p.controller.seek(3f)
        assertEquals(1f, p.controller.time)
        assertEquals(AnimationController.State.Paused, p.controller.state)

        p.controller.seek(-1f)
        assertEquals(0f, p.controller.time)

        p.controller.seek(Float.NaN)
        assertEquals(0f, p.controller.time)

        p.controller.seek(0.25f)
        assertEquals(0.25f, p.controller.progress)
        advance(1000)
        assertEquals(0.25f, p.controller.progress)
        assertEquals(emptyList(), p.log)
    }

    @Test
    fun seekingARunningAnimationPausesItAndResumeContinuesFromThere() = run(AnimationController.Config(spec = linear())) { p ->
        p.controller.play()
        advance(300)
        p.controller.seek(0.8f)
        advance(500)
        assertEquals(0.8f, p.controller.progress)

        p.controller.resume()
        advance(300)
        assertEquals(AnimationController.State.Finished, p.controller.state)
        assertEquals(listOf("start", "end"), p.log)
    }

    @Test
    fun speedScalesATweenAndASpeedOfZeroCountsAsOne() = run(AnimationController.Config(spec = linear())) { p ->
        p.controller.play(speed = 2f)
        advance(520)
        assertEquals(AnimationController.State.Finished, p.controller.state)

        p.controller.play(speed = 0f)
        advance(500)
        assertEquals(AnimationController.State.Running, p.controller.state)
        advance(600)
        assertEquals(AnimationController.State.Finished, p.controller.state)
    }

    @Test
    fun speedDoesNotChangeASpring() = run(
        AnimationController.Config(spec = AnimationSpecSchema.Spring(dampingRatio = 1f, stiffness = 1500f))
    ) { p ->
        p.controller.play(speed = 100f)
        advance(30)
        assertTrue(p.controller.progress < 0.99f)
        advance(3000)
        assertEquals(AnimationController.State.Finished, p.controller.state)
        assertEquals(1f, p.controller.progress)
    }

    @Test
    fun theTweenEasingShapesTheProgressButNotTheTime() = run(
        AnimationController.Config(spec = AnimationSpecSchema.Tween(1000, 0, EasingType.EASE_IN))
    ) { p ->
        p.controller.play()
        advance(500)

        assertNear(0.5f, p.controller.time)
        assertTrue(p.controller.progress < p.controller.time - 0.05f, "ease-in should lag the time: ${p.controller.progress}")
    }

    @Test
    fun theStartDelayHoldsTheFromValuesBeforeTheFirstIteration() = run(
        AnimationController.Config(spec = linear(), delayMillis = 300)
    ) { p ->
        p.controller.play()
        advance(200)
        assertEquals(0f, p.controller.progress)
        advance(600)
        assertNear(0.5f, p.controller.progress)
    }

    @Test
    fun theSpecDelayRunsAtTheStartOfEveryIteration() = run(
        AnimationController.Config(spec = linear(ms = 200, delay = 200), iterations = AnimationIterations.Finite(2))
    ) { p ->
        p.controller.play()
        advance(300)
        // The test clock and the animation both move in 16 ms frames, and Android rounds the
        // clock to a frame differently from the other platforms: up to two frames of 200 ms.
        assertNear(0.5f, p.controller.progress, tolerance = 32f / 200)
        advance(150)
        assertEquals(listOf("start", "repeat2"), p.log)
        advance(100)
        assertEquals(0f, p.controller.progress)
        advance(500)
        assertEquals(AnimationController.State.Finished, p.controller.state)
    }

    @Test
    fun aFiniteCountFiresRepeatForEveryIterationAfterTheFirstAndThenEnd() = run(
        AnimationController.Config(spec = linear(200), iterations = AnimationIterations.Finite(3))
    ) { p ->
        p.controller.play()
        advance(900)

        assertEquals(listOf("start", "repeat2", "repeat3", "end"), p.log)
        assertEquals(AnimationController.State.Finished, p.controller.state)
    }

    @Test
    fun aCountOfZeroOrLessRunsOneIteration() = run(
        AnimationController.Config(spec = linear(200), iterations = AnimationIterations.Finite(0))
    ) { p ->
        p.controller.play()
        advance(500)

        assertEquals(listOf("start", "end"), p.log)
    }

    @Test
    fun anInfiniteAnimationNeverEndsAndStopCancelsIt() = run(
        AnimationController.Config(spec = linear(200), iterations = AnimationIterations.Infinite)
    ) { p ->
        p.controller.play()
        advance(5000)
        assertEquals(AnimationController.State.Running, p.controller.state)
        assertTrue(p.log.none { it == "end" })
        assertTrue(p.log.count { it.startsWith("repeat") } >= 20)

        p.controller.stop()
        assertEquals("cancel", p.log.last())
    }

    @Test
    fun alternateRunsEverySecondIterationBackwards() = run(
        AnimationController.Config(
            spec = linear(1000), iterations = AnimationIterations.Finite(2), direction = AnimationDirection.Alternate
        )
    ) { p ->
        p.controller.play()
        advance(500)
        assertNear(0.5f, p.controller.progress)
        advance(700)
        assertTrue(p.controller.progress > 0.55f && p.controller.progress < 0.9f, "backwards leg: ${p.controller.progress}")
        advance(1000)
        assertEquals(0f, p.controller.progress)
        assertEquals(AnimationController.State.Finished, p.controller.state)
        assertEquals(listOf("start", "repeat2", "end"), p.log)
    }

    @Test
    fun reverseDirectionRunsFromTheToValuesToTheFromValues() = run(
        AnimationController.Config(spec = linear(1000), direction = AnimationDirection.Reverse)
    ) { p ->
        p.controller.play()
        assertEquals(1f, p.controller.progress)
        advance(500)
        assertNear(0.5f, p.controller.progress)
        advance(600)
        assertEquals(0f, p.controller.progress)
    }

    @Test
    fun theReverseFlagOfPlayFlipsTheDirection() = run(AnimationController.Config(spec = linear(1000))) { p ->
        p.controller.play(reverse = true)

        assertEquals(1f, p.controller.progress)
        advance(1100)
        assertEquals(0f, p.controller.progress)
    }

    @Test
    fun disposingARunningAnimationFiresCancelOnce() = run(AnimationController.Config(spec = linear())) { p ->
        p.controller.play()
        advance(300)
        p.controller.dispose()
        advance(2000)

        assertEquals(listOf("start", "cancel"), p.log)
    }

    @Test
    fun disposingAPausedOrFinishedAnimationFiresNothing() = run(AnimationController.Config(spec = linear(200))) { p ->
        p.controller.play()
        advance(100)
        p.controller.pause()
        p.controller.dispose()
        assertEquals(listOf("start"), p.log)
    }

    @Test
    fun aSpringSettlesAtOne() = run(
        AnimationController.Config(spec = AnimationSpecSchema.Spring(dampingRatio = 0.5f, stiffness = 400f))
    ) { p ->
        p.controller.play()
        advance(5000)

        assertEquals(AnimationController.State.Finished, p.controller.state)
        assertEquals(1f, p.controller.progress)
        assertEquals(listOf("start", "end"), p.log)
    }
}
