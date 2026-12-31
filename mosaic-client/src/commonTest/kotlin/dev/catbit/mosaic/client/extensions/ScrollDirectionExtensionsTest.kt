package dev.catbit.mosaic.client.extensions

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.test.PlatformUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ScrollDirectionExtensionsTest : PlatformUiTest() {

    private var listener by mutableStateOf("first")
    private val told = mutableListOf<String>()

    private suspend fun ComposeUiTest.tellsEachChangeToTheCurrentListener(scrollBy: suspend (Int) -> Unit) {
        waitForIdle()
        listOf(10, 30, 45, -5, -20).forEach { scrollBy(it); waitForIdle() }
        assertEquals(listOf("first forward", "first backward"), told)
        listener = "second"
        waitForIdle()
        assertEquals(2, told.size, "a new listener is not told of what happened before it")
        listOf(-5, 25).forEach { scrollBy(it); waitForIdle() }
        assertEquals(listOf("first forward", "first backward", "second forward"), told)
    }

    @Test
    fun aScrollStateTellsEachChangeToTheCurrentListener() = runComposeUiTest {
        val state = ScrollState(0)
        setContent {
            val name = listener
            state.ObserveScrollDirection({ told += "$name forward" }, { told += "$name backward" })
            Column(Modifier.height(100.dp).verticalScroll(state)) { repeat(20) { Box(Modifier.size(20.dp)) } }
        }
        tellsEachChangeToTheCurrentListener { state.scrollTo(state.value + it) }
    }

    @Test
    fun aListStateTellsEachChangeToTheCurrentListener() = runComposeUiTest {
        val state = LazyListState()
        setContent {
            val name = listener
            state.ObserveScrollDirection({ told += "$name forward" }, { told += "$name backward" })
            LazyColumn(Modifier.height(100.dp), state) { items(50) { Box(Modifier.size(20.dp)) } }
        }
        tellsEachChangeToTheCurrentListener { state.dispatchRawDelta(it.toFloat()) }
    }
}
