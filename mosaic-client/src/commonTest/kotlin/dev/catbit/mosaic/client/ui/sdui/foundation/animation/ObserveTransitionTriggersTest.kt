package dev.catbit.mosaic.client.ui.sdui.foundation.animation

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.test.PlatformUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ObserveTransitionTriggersTest : PlatformUiTest() {

    @Test
    fun goingBackBeforeTheFirstStepIsACancellationAndNotAnEnd() = runComposeUiTest {
        val state = MutableTransitionState(false)
        val told = mutableListOf<String>()
        setContent { ObserveTransitionTriggers(state, onStart = { told += "start" }, onEnd = { told += "end" }, onCancel = { told += "cancel" }) }
        waitForIdle()
        assertEquals(emptyList(), told)

        runOnIdle { state.targetState = true }
        waitForIdle()
        assertEquals(listOf("start"), told)
        runOnIdle { state.targetState = false }
        waitForIdle()
        assertEquals(listOf("start", "cancel"), told)
    }
}
