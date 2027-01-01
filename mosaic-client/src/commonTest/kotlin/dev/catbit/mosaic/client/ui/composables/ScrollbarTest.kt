package dev.catbit.mosaic.client.ui.composables

import dev.catbit.mosaic.client.ui.composables.scrollbar.ScrollbarAdapter
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.ui.composables.scrollbar.HorizontalScrollbar
import dev.catbit.mosaic.client.ui.composables.scrollbar.VerticalScrollbar
import dev.catbit.mosaic.client.ui.composables.scrollbar.rememberScrollbarAdapter
import kotlin.test.Test
import kotlin.test.assertEquals

/** The bars over a plain scroll; the ones of the lazy lists are in `LazyListPlacementTest`. */
@OptIn(ExperimentalTestApi::class)
class ScrollbarTest : PlatformUiTest() {

    private val state = ScrollState(0)
    private val interactionSource = MutableInteractionSource()
    private val interactions = mutableListOf<String>()
    private var parentTakesTheDrag = false
    private var showBar by mutableStateOf(true)

    /** A window of 100 over a content of 500, with its bar: the thumb is a fifth of the track. */
    private fun ComposeUiTest.showScroll(vertical: Boolean) = setContent {
        LaunchedEffect(Unit) { interactionSource.interactions.collect { if (it is DragInteraction) interactions += it::class.simpleName!! } }
        CompositionLocalProvider(LocalDensity provides Density(1f)) {
            Box(Modifier.size(100.dp).testTag("window").pointerInput(Unit) { takeDrags() }) {
                if (vertical) Column(Modifier.verticalScroll(state)) { Box(Modifier.size(100.dp, 500.dp)) }
                else Row(Modifier.horizontalScroll(state)) { Box(Modifier.size(500.dp, 100.dp)) }
                if (showBar) {
                    if (vertical) VerticalScrollbar(rememberScrollbarAdapter(state), Modifier.align(Alignment.TopEnd), interactionSource = interactionSource)
                    else HorizontalScrollbar(rememberScrollbarAdapter(state), Modifier.align(Alignment.BottomStart), interactionSource = interactionSource)
                }
            }
        }
    }

    private suspend fun PointerInputScope.takeDrags() = awaitPointerEventScope {
        while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { if (parentTakesTheDrag) it.consume() }
    }

    private fun ComposeUiTest.touch(gesture: TouchInjectionScope.() -> Unit) {
        onNodeWithTag("window").performTouchInput(gesture)
        waitForIdle()
    }

    @Test
    fun draggingTheThumbScrollsTheContentInProportion() = composeTestCase {
        given { showScroll(vertical = true) }

        whenever {
            touch {
                down(Offset(98f, 10f))
                moveBy(Offset(0f, 40f))
                up()
            }
        }

        then {
            assertEquals(200, state.value)
            assertEquals(listOf("Start", "Stop"), interactions)
        }
    }

    @Test
    fun draggingPastTheEndStopsThereAndTheThumbWaitsForTheFinger() = composeTestCase {
        given { showScroll(vertical = false) }

        val positions = whenever {
            listOf(-30f, 200f, -60f, -100f).map { by ->
                touch {
                    if (by == -30f) down(Offset(10f, 98f))
                    moveBy(Offset(by, 0f))
                }
                state.value
            }
        }

        then { assertEquals(listOf(0, 400, 400, 50), positions) }
    }

    @Test
    fun aDragTakenByAParentIsToldAsCancelled() = composeTestCase {
        given {
            showScroll(vertical = true)
            touch { down(Offset(98f, 10f)) }
        }

        whenever {
            parentTakesTheDrag = true
            touch { moveBy(Offset(0f, 5f)) }
        }

        then { assertEquals(listOf("Start", "Cancel"), interactions) }
    }

    @Test
    fun aBarThatLeavesDuringADragCancelsIt() = composeTestCase {
        given {
            showScroll(vertical = true)
            touch { down(Offset(98f, 10f)) }
        }

        whenever {
            showBar = false
            waitForIdle()
        }

        then { assertEquals(listOf("Start", "Cancel"), interactions) }
    }

    @Test
    fun aTapOnTheTrackScrollsOnePageTowardsIt() = composeTestCase {
        given { showScroll(vertical = true) }

        val positions = whenever { listOf(95f, 95f, 2f).map { y -> touch { click(Offset(98f, y)) }; state.value } }

        then { assertEquals(listOf(100, 200, 100), positions) }
    }

    @Test
    fun holdingTheTrackScrollsPageByPageUntilTheThumbIsUnderTheFinger() = composeTestCase {
        given { showScroll(vertical = true) }

        val (atOnce, held) = whenever {
            mainClock.autoAdvance = false
            touch { down(Offset(98f, 70f)) }
            mainClock.advanceTimeBy(100)
            val atOnce = state.value
            mainClock.advanceTimeBy(2_000)
            atOnce to state.value
        }

        then { assertEquals(100 to 300, atOnce to held) }
    }

    @Test
    fun theHeldFingerCanMoveAlongTheTrack() = composeTestCase {
        given {
            showScroll(vertical = false)
            mainClock.autoAdvance = false
            touch { down(Offset(50f, 98f)) }
            mainClock.advanceTimeBy(2_000)
        }

        val positions = whenever {
            listOf(45f, -90f).map { by ->
                touch { moveBy(Offset(by, 0f)) }
                mainClock.advanceTimeBy(2_000)
                state.value
            }
        }

        then { assertEquals(listOf(400, 400), positions, "it only goes the way the press started") }
    }

    @Test
    fun aStickyHeaderDoesNotCountAsThePositionOfALazyList() = composeTestCase {
        val list = given { LazyListState(firstVisibleItemIndex = 5) }

        val offset = whenever {
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(1f)) {
                    LazyColumn(Modifier.size(100.dp), list) {
                        stickyHeader { Box(Modifier.size(100.dp, 20.dp)) }
                        items(20) { Box(Modifier.size(100.dp, 20.dp)) }
                    }
                }
            }
            waitForIdle()
            ScrollbarAdapter(list).scrollOffset
        }

        then { assertEquals(100.0, offset) }
    }
}
