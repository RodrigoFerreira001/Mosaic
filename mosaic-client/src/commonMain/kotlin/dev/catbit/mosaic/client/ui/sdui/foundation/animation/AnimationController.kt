package dev.catbit.mosaic.client.ui.sdui.foundation.animation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.catbit.mosaic.client.extensions.toComposeEasing
import dev.catbit.mosaic.core.data.schemas.animation.AnimationDirection
import dev.catbit.mosaic.core.data.schemas.animation.AnimationIterations
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Drives the time of one animation as a position `t` from 0 to 1 inside the current iteration and
 * exposes the resulting [progress] (0 at the `from` values, 1 at the `to` values) as snapshot
 * state, so a draw-phase reader recomputes per frame without recomposing. Built because Compose
 * has no object with play, pause, resume, stop and seek.
 *
 * The controller is a small state machine ([State]) whose commands are no-ops outside the states
 * they apply to; every command is synchronous, the running iteration lives in a job on [scope].
 *
 * - [play]: restarts (fires `onStart`) unless `fromStart` is false, in which case a running run is
 *   left alone, a paused one is resumed and an idle one continues from its position.
 * - [pause] / [resume]: freeze and continue with the remaining time of the iteration.
 * - [stop]: ends a running or paused run and fires `onCancel`.
 * - [seek]: sets the position of the current iteration and leaves the run paused there.
 * - [dispose]: fires `onCancel` when a run is still going, and cancels the job.
 *
 * A tween is driven linearly in `t` and its easing is applied to [progress], so pausing and resuming
 * keeps the exact remaining time. A spring drives `t` directly and may overshoot 1.
 */
class AnimationController(
    private val scope: CoroutineScope,
    config: Config = Config(),
    private val onStart: () -> Unit = {},
    private val onRepeat: (iteration: Int) -> Unit = {},
    private val onEnd: () -> Unit = {},
    private val onCancel: () -> Unit = {},
) {

    /** What the controller does with an iteration; replaced when the tile's schema changes. */
    data class Config(
        val spec: AnimationSpecSchema = AnimationSpecSchema.Tween(),
        val iterations: AnimationIterations = AnimationIterations.Finite(1),
        val direction: AnimationDirection = AnimationDirection.Normal,
        val delayMillis: Int = 0,
    )

    enum class State { Idle, Running, Paused, Finished }

    var config: Config = config

    var state: State = State.Idle
        private set

    var iteration: Int = 1
        private set

    private var position by mutableFloatStateOf(0f)
    private var backwards by mutableStateOf(false)
    private var reverseRun = false
    private var speed = 1f
    private var job: Job? = null

    /** Position inside the current iteration, 0 at its start and 1 at its end, in its own direction. */
    val time: Float get() = position

    /** 0 at the `from` values and 1 at the `to` values, with the tween's easing and the direction applied. */
    val progress: Float
        get() {
            val eased = when (val spec = config.spec) {
                is AnimationSpecSchema.Tween -> spec.easing.toComposeEasing().transform(position)
                is AnimationSpecSchema.Spring -> position
            }
            return if (backwards) 1f - eased else eased
        }

    fun play(fromStart: Boolean = true, reverse: Boolean = false, speed: Float = 1f) {
        this.speed = sanitizeSpeed(speed)
        when {
            !fromStart && state == State.Running -> Unit
            !fromStart && state == State.Paused -> resume()
            !fromStart && state == State.Idle && !(position == 0f && iteration == 1) -> {
                job?.cancel()
                state = State.Running
                onStart()
                job = scope.launch { run(resumeFrom = position, delayFirst = false) }
            }
            else -> {
                job?.cancel()
                reverseRun = reverse
                iteration = 1
                position = 0f
                backwards = isBackwards(1)
                state = State.Running
                onStart()
                job = scope.launch { run(resumeFrom = null, delayFirst = true) }
            }
        }
    }

    fun pause() {
        if (state != State.Running) return
        job?.cancel()
        state = State.Paused
    }

    fun resume() {
        if (state != State.Paused) return
        state = State.Running
        job = scope.launch { run(resumeFrom = position, delayFirst = false) }
    }

    fun stop(reset: Boolean = true) {
        if (state != State.Running && state != State.Paused) return
        job?.cancel()
        state = State.Idle
        if (reset) {
            iteration = 1
            position = 0f
            backwards = false
        }
        onCancel()
    }

    fun seek(fraction: Float) {
        val target = if (fraction.isNaN()) 0f else fraction.coerceIn(0f, 1f)
        job?.cancel()
        if (state == State.Idle || state == State.Finished) {
            iteration = 1
            backwards = isBackwards(1)
        }
        state = State.Paused
        position = target
    }

    fun dispose() {
        if (state == State.Running) onCancel()
        job?.cancel()
        state = State.Idle
    }

    private fun sanitizeSpeed(value: Float) = if (value.isNaN() || value <= 0f) 1f else value

    private fun isBackwards(forIteration: Int): Boolean {
        val base = when (config.direction) {
            AnimationDirection.Normal -> false
            AnimationDirection.Reverse -> true
            AnimationDirection.Alternate -> forIteration % 2 == 0
        }
        return base != reverseRun
    }

    private suspend fun run(resumeFrom: Float?, delayFirst: Boolean) {
        var continuing = resumeFrom
        if (delayFirst && config.delayMillis > 0) delay((config.delayMillis / speed).toLong())
        while (true) {
            val startAt = continuing ?: 0f
            if (continuing == null) {
                position = 0f
                backwards = isBackwards(iteration)
                if (iteration > 1) onRepeat(iteration)
            }
            continuing = null
            animateIteration(startAt)
            val total = (config.iterations as? AnimationIterations.Finite)?.count?.coerceAtLeast(1)
            if (total != null && iteration >= total) {
                state = State.Finished
                onEnd()
                return
            }
            iteration += 1
        }
    }

    private suspend fun animateIteration(startAt: Float) {
        when (val spec = config.spec) {
            is AnimationSpecSchema.Tween -> {
                if (startAt == 0f && spec.delayMillis > 0) delay((spec.delayMillis / speed).toLong())
                val remaining = (spec.durationMillis / speed * (1f - startAt)).roundToInt().coerceAtLeast(0)
                animate(
                    initialValue = startAt,
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = remaining, easing = LinearEasing)
                ) { value, _ -> position = value }
            }

            is AnimationSpecSchema.Spring -> animate(
                initialValue = startAt,
                targetValue = 1f,
                animationSpec = spring(dampingRatio = spec.dampingRatio, stiffness = spec.stiffness)
            ) { value, _ -> position = value }
        }
        position = 1f
    }
}
