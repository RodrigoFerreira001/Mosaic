package dev.catbit.mosaic.client.ui.sdui.foundation.animation

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.composeTestCase
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ObserveTransitionTriggersTest : PlatformUiTest() {

    @Test
    fun aNewTargetTellsTheStart() = composeTestCase {
        val state = given { MutableTransitionState(false) }
        val told = given { mutableListOf<String>() }

        given {
            setContent { ObserveTransitionTriggers(state, onStart = { told += "start" }, onEnd = { told += "end" }, onCancel = { told += "cancel" }) }
            waitForIdle()
            assertEquals(emptyList(), told)
        }

        whenever {
            runOnIdle { state.targetState = true }
            waitForIdle()
        }

        then { assertEquals(listOf("start"), told) }
    }

    @Test
    fun goingBackBeforeTheFirstStepIsACancellationAndNotAnEnd() = composeTestCase {
        val state = given { MutableTransitionState(false) }
        val told = given { mutableListOf<String>() }

        given {
            setContent { ObserveTransitionTriggers(state, onStart = { told += "start" }, onEnd = { told += "end" }, onCancel = { told += "cancel" }) }
            waitForIdle()
            runOnIdle { state.targetState = true }
            waitForIdle()
        }

        whenever {
            runOnIdle { state.targetState = false }
            waitForIdle()
        }

        then { assertEquals(listOf("start", "cancel"), told) }
    }
}
