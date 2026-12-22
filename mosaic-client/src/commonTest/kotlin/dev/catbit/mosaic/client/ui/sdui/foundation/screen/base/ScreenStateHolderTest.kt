package dev.catbit.mosaic.client.ui.sdui.foundation.screen.base

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.ViewModelStore
import dev.catbit.mosaic.client.test.PlatformUiTest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.MainCoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.coroutines.CoroutineContext
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTestApi::class)
class ScreenStateHolderTest : PlatformUiTest() {

    private class Counter : ScreenStateHolder<Int, String, String>() {
        val calls = mutableListOf<String>()

        override val internalUIState = MutableStateFlow(0)

        override fun onEvent(event: String) {
            internalUIState.value += 1
            internalEffects.dispatch("handled $event")
        }

        val scope get() = stateHolderScope

        override fun onFirstDisplay() {
            calls += "first display"
        }

        override fun onDisplay() {
            calls += "display"
        }

        override fun onPause() {
            calls += "pause"
        }

        override fun onStop() {
            calls += "stop"
        }
    }

    private class NoImmediateMain(private val delegate: CoroutineDispatcher) : MainCoroutineDispatcher() {
        override val immediate: MainCoroutineDispatcher get() = throw NotImplementedError()
        override fun dispatch(context: CoroutineContext, block: Runnable) = delegate.dispatch(context, block)
    }

    @AfterTest
    fun restoreTheMainDispatcher() {
        Dispatchers.resetMain()
    }

    private fun Counter.clear() = ViewModelStore().also { it.put("counter", this) }.clear()

    @Test
    fun anEventUpdatesTheStateAndEmitsItsEffect() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val holder = Counter()
        val effect = async(UnconfinedTestDispatcher(testScheduler)) { holder.effects.first() }

        holder.onEvent("tap")

        assertEquals(1, holder.uiState.value)
        assertEquals("handled tap", effect.await())
    }

    @Test
    fun clearingStopsTheHolderAndCancelsItsScope() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val holder = Counter()
        val before = holder.scope

        holder.clear()

        assertEquals(listOf("stop"), holder.calls)
        assertFalse(before.isActive)
        val after = holder.scope
        assertNotSame(before, after)
        assertTrue(after.isActive)
        assertSame(after, holder.scope)
    }

    @Test
    fun aMainDispatcherWithoutImmediateStillGivesAWorkingScope() = runTest {
        Dispatchers.setMain(NoImmediateMain(StandardTestDispatcher(testScheduler)))
        val holder = Counter()
        val effect = async(UnconfinedTestDispatcher(testScheduler)) { holder.effects.first() }

        holder.onEvent("tap")

        assertTrue(holder.scope.isActive)
        assertEquals("handled tap", effect.await())
    }

    @Test
    fun theFirstDisplayHappensOnceAndEveryDisplayEndsInAPause() = runComposeUiTest {
        val holder = Counter()
        var shown by mutableStateOf(true)
        setContent { if (shown) holder.bindScreenLifecycle() }
        waitForIdle()

        shown = false
        waitForIdle()
        shown = true
        waitForIdle()

        assertEquals(listOf("first display", "display", "pause", "display"), holder.calls)
    }
}
