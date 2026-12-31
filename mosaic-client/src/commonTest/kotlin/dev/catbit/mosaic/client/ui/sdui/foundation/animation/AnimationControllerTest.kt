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
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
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

    private fun run(config: AnimationController.Config?, block: suspend TestCase<ComposeUiTest>.(Probe) -> Unit) = runComposeUiTest {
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
        testCase(this) { block(probe) }
    }

    @Test
    fun withoutAConfigOneDefaultTweenPlaysForward() = run(config = null) { p ->
        given {
            assertEquals(AnimationController.Config(), p.controller.config)
            p.controller.play()
            advance(150)
            assertEquals(AnimationController.State.Running, p.controller.state)
        }

        whenever { advance(200) }

        then {
            assertEquals(AnimationController.State.Finished, p.controller.state)
            assertEquals(1f, p.controller.progress)
            assertEquals(listOf("start", "end"), p.log)
        }
    }

    private fun ComposeUiTest.advance(ms: Long) = mainClock.advanceTimeBy(ms)

    private fun assertNear(expected: Float, actual: Float, tolerance: Float = 0.06f) =
        assertTrue(kotlin.math.abs(expected - actual) <= tolerance, "expected ~$expected but was $actual")

    @Test
    fun aTweenRunsFromZeroToOneAndFinishes() = run(AnimationController.Config(spec = linear())) { p ->
        given {
            assertEquals(0f, p.controller.progress)
            assertEquals(AnimationController.State.Idle, p.controller.state)
            p.controller.play()
            advance(500)
            assertNear(0.5f, p.controller.progress)
            assertEquals(AnimationController.State.Running, p.controller.state)
        }

        whenever { advance(600) }

        then {
            assertEquals(1f, p.controller.progress)
            assertEquals(AnimationController.State.Finished, p.controller.state)
            assertEquals(listOf("start", "end"), p.log)
        }
    }

    @Test
    fun pauseFreezesTheProgress() = run(AnimationController.Config(spec = linear())) { p ->
        given {
            p.controller.play()
            advance(400)
            p.controller.pause()
        }

        val frozen = given { p.controller.progress }

        given {
            assertNear(0.4f, frozen)
            assertEquals(AnimationController.State.Paused, p.controller.state)
        }

        whenever { advance(1000) }

        then { assertEquals(frozen, p.controller.progress) }
    }

    @Test
    fun resumeContinuesFromWhereItStopped() = run(AnimationController.Config(spec = linear())) { p ->
        given {
            p.controller.play()
            advance(400)
            p.controller.pause()
        }

        val frozen = given { p.controller.progress }

        given { advance(1000) }

        whenever {
            p.controller.resume()
            advance(300)
        }

        then { assertNear(frozen + 0.3f, p.controller.progress) }
    }

    @Test
    fun aResumedAnimationEndsAfterTheRemainingTime() = run(AnimationController.Config(spec = linear())) { p ->
        given {
            p.controller.play()
            advance(400)
            p.controller.pause()
            advance(1000)
            p.controller.resume()
            advance(300)
        }

        whenever { advance(400) }

        then {
            assertEquals(AnimationController.State.Finished, p.controller.state)
            assertEquals(listOf("start", "end"), p.log)
        }
    }

    @Test
    fun stopWithResetReturnsToTheFromValuesAndFiresCancel() = run(AnimationController.Config(spec = linear())) { p ->
        given {
            p.controller.play()
            advance(500)
            p.controller.stop()
            assertEquals(0f, p.controller.progress)
            assertEquals(AnimationController.State.Idle, p.controller.state)
            assertEquals(listOf("start", "cancel"), p.log)
        }

        whenever { advance(1000) }

        then { assertEquals(0f, p.controller.progress) }
    }

    @Test
    fun stopWithoutResetKeepsTheProgressReached() = run(AnimationController.Config(spec = linear())) { p ->
        given {
            p.controller.play()
            advance(500)
            p.controller.stop(reset = false)
            assertNear(0.5f, p.controller.progress)
        }

        whenever { advance(1000) }

        then {
            assertNear(0.5f, p.controller.progress)
            assertEquals(listOf("start", "cancel"), p.log)
        }
    }

    @Test
    fun playingWithoutFromStartContinuesAnIdleAnimationFromItsProgress() = run(AnimationController.Config(spec = linear())) { p ->
        given {
            p.controller.play()
            advance(500)
            p.controller.stop(reset = false)
        }

        val kept = given { p.controller.progress }

        given {
            p.controller.play(fromStart = false)
            assertNear(kept, p.controller.progress)
        }

        whenever { advance(300) }

        then {
            assertNear(kept + 0.3f, p.controller.progress)
            assertEquals(listOf("start", "cancel", "start"), p.log)
        }
    }

    @Test
    fun playingWithoutFromStartResumesAPausedAnimationWithoutANewStart() = run(AnimationController.Config(spec = linear())) { p ->
        whenever {
            p.controller.play()
            advance(400)
            p.controller.pause()
            p.controller.play(fromStart = false)
            advance(700)
        }

        then {
            assertEquals(AnimationController.State.Finished, p.controller.state)
            assertEquals(listOf("start", "end"), p.log)
        }
    }

    @Test
    fun playingWithoutFromStartLeavesARunningAnimationAlone() = run(AnimationController.Config(spec = linear())) { p ->
        whenever {
            p.controller.play()
            advance(500)
            p.controller.play(fromStart = false)
            advance(100)
        }

        then {
            assertNear(0.6f, p.controller.progress)
            assertEquals(listOf("start"), p.log)
        }
    }

    @Test
    fun playingFromStartWhileRunningRestartsAndFiresStartAgain() = run(AnimationController.Config(spec = linear())) { p ->
        given {
            p.controller.play()
            advance(500)
            p.controller.play()
            assertEquals(0f, p.controller.progress)
        }

        whenever { advance(200) }

        then {
            assertNear(0.2f, p.controller.progress)
            assertEquals(listOf("start", "start"), p.log)
        }
    }

    @Test
    fun aFinishedAnimationRestartsFromTheBeginning() = run(AnimationController.Config(spec = linear(200))) { p ->
        given {
            p.controller.play()
            advance(300)
            assertEquals(AnimationController.State.Finished, p.controller.state)
        }

        whenever { p.controller.play(fromStart = false) }

        then {
            assertEquals(0f, p.controller.progress)
            assertEquals(AnimationController.State.Running, p.controller.state)
            assertEquals(listOf("start", "end", "start"), p.log)
        }
    }

    @Test
    fun commandsOutsideTheirStateDoNothing() = run(AnimationController.Config(spec = linear())) { p ->
        whenever {
            p.controller.pause()
            p.controller.resume()
            p.controller.stop()
        }

        then {
            assertEquals(AnimationController.State.Idle, p.controller.state)
            assertEquals(0f, p.controller.progress)
            assertEquals(emptyList(), p.log)
        }
    }

    @Test
    fun aSeekPastTheEndGoesToTheEndAndPauses() = run(AnimationController.Config(spec = linear())) { p ->
        whenever { p.controller.seek(3f) }

        then {
            assertEquals(1f, p.controller.time)
            assertEquals(AnimationController.State.Paused, p.controller.state)
        }
    }

    @Test
    fun aNegativeSeekGoesToTheStart() = run(AnimationController.Config(spec = linear())) { p ->
        given { p.controller.seek(3f) }

        whenever { p.controller.seek(-1f) }

        then { assertEquals(0f, p.controller.time) }
    }

    @Test
    fun aSeekToNoNumberGoesToTheStart() = run(AnimationController.Config(spec = linear())) { p ->
        given {
            p.controller.seek(3f)
        }

        whenever { p.controller.seek(Float.NaN) }

        then { assertEquals(0f, p.controller.time) }
    }

    @Test
    fun aSeekGoesToThatPoint() = run(AnimationController.Config(spec = linear())) { p ->
        whenever { p.controller.seek(0.25f) }

        then { assertEquals(0.25f, p.controller.progress) }
    }

    @Test
    fun aSeekDoesNotPlay() = run(AnimationController.Config(spec = linear())) { p ->
        given { p.controller.seek(0.25f) }

        whenever { advance(1000) }

        then {
            assertEquals(0.25f, p.controller.progress)
            assertEquals(emptyList(), p.log)
        }
    }

    @Test
    fun seekingARunningAnimationPausesItAndResumeContinuesFromThere() = run(AnimationController.Config(spec = linear())) { p ->
        given {
            p.controller.play()
            advance(300)
            p.controller.seek(0.8f)
            advance(500)
            assertEquals(0.8f, p.controller.progress)
        }

        whenever {
            p.controller.resume()
            advance(300)
        }

        then {
            assertEquals(AnimationController.State.Finished, p.controller.state)
            assertEquals(listOf("start", "end"), p.log)
        }
    }

    @Test
    fun speedScalesATween() = run(AnimationController.Config(spec = linear())) { p ->
        whenever {
            p.controller.play(speed = 2f)
            advance(520)
        }

        then { assertEquals(AnimationController.State.Finished, p.controller.state) }
    }

    @Test
    fun aSpeedOfZeroCountsAsOne() = run(AnimationController.Config(spec = linear())) { p ->
        given {
            p.controller.play(speed = 2f)
            advance(520)
            p.controller.play(speed = 0f)
            advance(500)
            assertEquals(AnimationController.State.Running, p.controller.state)
        }

        whenever { advance(600) }

        then { assertEquals(AnimationController.State.Finished, p.controller.state) }
    }

    @Test
    fun speedDoesNotChangeASpring() = run(
        AnimationController.Config(spec = AnimationSpecSchema.Spring(dampingRatio = 1f, stiffness = 1500f))
    ) { p ->
        given {
            p.controller.play(speed = 100f)
            advance(30)
            assertTrue(p.controller.progress < 0.99f)
        }

        whenever { advance(3000) }

        then {
            assertEquals(AnimationController.State.Finished, p.controller.state)
            assertEquals(1f, p.controller.progress)
        }
    }

    @Test
    fun theTweenEasingShapesTheProgressButNotTheTime() = run(
        AnimationController.Config(spec = AnimationSpecSchema.Tween(1000, 0, EasingType.EASE_IN))
    ) { p ->
        whenever {
            p.controller.play()
            advance(500)
        }

        then {
            assertNear(0.5f, p.controller.time)
            assertTrue(p.controller.progress < p.controller.time - 0.05f, "ease-in should lag the time: ${p.controller.progress}")
        }
    }

    @Test
    fun theStartDelayHoldsTheFromValuesBeforeTheFirstIteration() = run(
        AnimationController.Config(spec = linear(), delayMillis = 300)
    ) { p ->
        given {
            p.controller.play()
            advance(200)
            assertEquals(0f, p.controller.progress)
        }

        whenever { advance(600) }

        then { assertNear(0.5f, p.controller.progress) }
    }

    @Test
    fun theSpecDelayRunsAtTheStartOfTheFirstIteration() = run(
        AnimationController.Config(spec = linear(ms = 200, delay = 200), iterations = AnimationIterations.Finite(2))
    ) { p ->
        whenever {
            p.controller.play()
            advance(300)
        }

        // The test clock and the animation both move in 16 ms frames, and Android rounds the
        // clock to a frame differently from the other platforms: up to two frames of 200 ms.
        then { assertNear(0.5f, p.controller.progress, tolerance = 32f / 200) }
    }

    @Test
    fun theSpecDelayRunsAtTheStartOfTheNextIteration() = run(
        AnimationController.Config(spec = linear(ms = 200, delay = 200), iterations = AnimationIterations.Finite(2))
    ) { p ->
        given {
            p.controller.play()
            advance(300)
        }

        given {
            advance(150)
            assertEquals(listOf("start", "repeat2"), p.log)
        }

        whenever { advance(100) }

        then { assertEquals(0f, p.controller.progress) }
    }

    @Test
    fun theDelayedIterationsEnd() = run(
        AnimationController.Config(spec = linear(ms = 200, delay = 200), iterations = AnimationIterations.Finite(2))
    ) { p ->
        given {
            p.controller.play()
            advance(300)
        }

        given {
            advance(150)
            advance(100)
        }

        whenever { advance(500) }

        then { assertEquals(AnimationController.State.Finished, p.controller.state) }
    }

    @Test
    fun aFiniteCountFiresRepeatForEveryIterationAfterTheFirstAndThenEnd() = run(
        AnimationController.Config(spec = linear(200), iterations = AnimationIterations.Finite(3))
    ) { p ->
        whenever {
            p.controller.play()
            advance(900)
        }

        then {
            assertEquals(listOf("start", "repeat2", "repeat3", "end"), p.log)
            assertEquals(AnimationController.State.Finished, p.controller.state)
        }
    }

    @Test
    fun aCountOfZeroOrLessRunsOneIteration() = run(
        AnimationController.Config(spec = linear(200), iterations = AnimationIterations.Finite(0))
    ) { p ->
        whenever {
            p.controller.play()
            advance(500)
        }

        then { assertEquals(listOf("start", "end"), p.log) }
    }

    @Test
    fun anInfiniteAnimationNeverEndsAndStopCancelsIt() = run(
        AnimationController.Config(spec = linear(200), iterations = AnimationIterations.Infinite)
    ) { p ->
        given {
            p.controller.play()
            advance(5000)
            assertEquals(AnimationController.State.Running, p.controller.state)
            assertTrue(p.log.none { it == "end" })
            assertTrue(p.log.count { it.startsWith("repeat") } >= 20)
        }

        whenever { p.controller.stop() }

        then { assertEquals("cancel", p.log.last()) }
    }

    @Test
    fun alternateRunsTheSecondIterationBackwards() = run(
        AnimationController.Config(
            spec = linear(1000), iterations = AnimationIterations.Finite(2), direction = AnimationDirection.Alternate
        )
    ) { p ->
        given {
            p.controller.play()
            advance(500)
            assertNear(0.5f, p.controller.progress)
        }

        whenever { advance(700) }

        then { assertTrue(p.controller.progress > 0.55f && p.controller.progress < 0.9f, "backwards leg: ${p.controller.progress}") }
    }

    @Test
    fun alternateEndsWhereItStartedAfterTwoIterations() = run(
        AnimationController.Config(
            spec = linear(1000), iterations = AnimationIterations.Finite(2), direction = AnimationDirection.Alternate
        )
    ) { p ->
        given {
            p.controller.play()
            advance(500)
            advance(700)
        }

        whenever { advance(1000) }

        then {
            assertEquals(0f, p.controller.progress)
            assertEquals(AnimationController.State.Finished, p.controller.state)
            assertEquals(listOf("start", "repeat2", "end"), p.log)
        }
    }

    @Test
    fun reverseDirectionStartsAtTheToValues() = run(
        AnimationController.Config(spec = linear(1000), direction = AnimationDirection.Reverse)
    ) { p ->
        whenever { p.controller.play() }

        then { assertEquals(1f, p.controller.progress) }
    }

    @Test
    fun reverseDirectionEndsAtTheFromValues() = run(
        AnimationController.Config(spec = linear(1000), direction = AnimationDirection.Reverse)
    ) { p ->
        given {
            p.controller.play()
            advance(500)
            assertNear(0.5f, p.controller.progress)
        }

        whenever { advance(600) }

        then { assertEquals(0f, p.controller.progress) }
    }

    @Test
    fun theReverseFlagOfPlayFlipsTheDirection() = run(AnimationController.Config(spec = linear(1000))) { p ->
        given {
            p.controller.play(reverse = true)
            assertEquals(1f, p.controller.progress)
        }

        whenever { advance(1100) }

        then { assertEquals(0f, p.controller.progress) }
    }

    @Test
    fun disposingARunningAnimationFiresCancelOnce() = run(AnimationController.Config(spec = linear())) { p ->
        whenever {
            p.controller.play()
            advance(300)
            p.controller.dispose()
            advance(2000)
        }

        then { assertEquals(listOf("start", "cancel"), p.log) }
    }

    @Test
    fun disposingAPausedOrFinishedAnimationFiresNothing() = run(AnimationController.Config(spec = linear(200))) { p ->
        whenever {
            p.controller.play()
            advance(100)
            p.controller.pause()
            p.controller.dispose()
        }

        then { assertEquals(listOf("start"), p.log) }
    }

    @Test
    fun aSpringSettlesAtOne() = run(
        AnimationController.Config(spec = AnimationSpecSchema.Spring(dampingRatio = 0.5f, stiffness = 400f))
    ) { p ->
        whenever {
            p.controller.play()
            advance(5000)
        }

        then {
            assertEquals(AnimationController.State.Finished, p.controller.state)
            assertEquals(1f, p.controller.progress)
            assertEquals(listOf("start", "end"), p.log)
        }
    }
}
