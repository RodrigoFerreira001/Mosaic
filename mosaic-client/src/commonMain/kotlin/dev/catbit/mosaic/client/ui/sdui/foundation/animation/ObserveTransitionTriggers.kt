package dev.catbit.mosaic.client.ui.sdui.foundation.animation

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow

private class TransitionRunState {
    var running = false
}

/**
 * Turns the life of a state-driven transition into the animation triggers: [onStart] when the
 * target differs from the current state and a transition begins, [onEnd] when it settles on its
 * target, and [onCancel] when another change of the target interrupts it (a new target, or a
 * return to the current state before it settled) or the composable leaves composition while it
 * runs. An interruption by a new target fires [onCancel] and then [onStart] for the new transition.
 */
@Composable
fun <S> ObserveTransitionTriggers(
    state: MutableTransitionState<S>,
    onStart: () -> Unit,
    onEnd: () -> Unit,
    onCancel: () -> Unit,
) {
    val run = remember(state) { TransitionRunState() }
    val start by rememberUpdatedState(onStart)
    val end by rememberUpdatedState(onEnd)
    val cancel by rememberUpdatedState(onCancel)

    LaunchedEffect(state) {
        var lastTarget = state.targetState
        snapshotFlow { state.currentState to state.targetState }.collect { (current, target) ->
            val idle = current == target
            val retargeted = target != lastTarget
            when {
                !idle && run.running && retargeted -> {
                    cancel()
                    start()
                }
                !idle && !run.running -> {
                    run.running = true
                    start()
                }
                idle && run.running -> {
                    run.running = false
                    if (retargeted) cancel() else end()
                }
            }
            lastTarget = target
        }
    }

    DisposableEffect(state) {
        onDispose {
            if (run.running) {
                run.running = false
                cancel()
            }
        }
    }
}
