package dev.catbit.mosaic.client.application

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.BackGesture
import dev.catbit.mosaic.client.test.support.Recreation
import dev.catbit.mosaic.client.test.support.awaitText
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.test.support.mosaicContent
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationController
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationRouteRegistry
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.plainText
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.ContentTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.EasingType
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import kotlinx.collections.immutable.persistentListOf
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Each screen of the app can have its own transitions, which win over those of the graph. */
@OptIn(ExperimentalTestApi::class)
class ScreenTransitionTest : PlatformUiTest() {

    private val holder = NavigatorsHolder(NavigationRouteRegistry())

    @AfterTest
    fun stopApplication() = stopKoin()

    private fun fade(millis: Int) = AnimationSpecSchema.Tween(durationMillis = millis, easing = EasingType.LINEAR).let {
        ContentTransitionSchema(persistentListOf(EnterTransitionSchema.FadeIn(it)), persistentListOf(ExitTransitionSchema.FadeOut(it)))
    }

    private fun entry(id: String, transition: ContentTransitionSchema?) = GraphModel.Entry(
        screenId = id, initialTiles = persistentListOf(plainText(id)), initialEvents = persistentListOf(),
        failureTiles = persistentListOf(), failureEvents = persistentListOf(), transition = transition, popTransition = transition
    )

    /** For how long, in ms, the screen being left is still there, going from `home` to `detail` and back. */
    private fun ComposeUiTest.lengths(own: ContentTransitionSchema?, default: ContentTransitionSchema?): List<Int> {
        val graph = GraphModel(persistentListOf(entry("home", null), entry("detail", own)), "home", default, default)
        mosaicContent(Recreation(processDeath = false), graph, holder, MosaicNavigationConfig())
        awaitText("home")
        waitForIdle()
        return listOf<Pair<String, NavigationController.() -> Unit>>("home" to { navigate("detail") }, "detail" to { goBack() }).map { (left, go) ->
            mainClock.autoAdvance = false
            runOnUiThread { checkNotNull(holder["root"]).go() }
            val steps = (1..40).count {
                mainClock.advanceTimeBy(50)
                waitForIdle()
                onAllNodes(hasText(left)).fetchSemanticsNodes().isNotEmpty()
            }
            mainClock.autoAdvance = true
            waitForIdle()
            steps * 50
        }
    }

    @Test
    fun theTransitionOfAScreenWins() = composeTestCase {
        val lengths = whenever { lengths(own = fade(300), default = fade(1500)) }

        then { assertTrue(lengths.all { it in 200..450 }, "$lengths") }
    }

    @Test
    fun aScreenWithoutOneUsesThatOfTheGraph() = composeTestCase {
        val lengths = whenever { lengths(own = null, default = fade(1000)) }

        then { assertTrue(lengths.all { it in 750..1050 }, "$lengths") }
    }

    /** Whether `detail` is partly faded halfway through the back gesture that leaves it. */
    private fun ComposeUiTest.fadesWithTheGesture(own: ContentTransitionSchema?, default: ContentTransitionSchema?): Boolean {
        val gesture = BackGesture()
        val detail = entry("detail", null).copy(predictivePopTransition = own)
        val graph = GraphModel(persistentListOf(entry("home", null), detail), "home", defaultPredictivePopTransition = default)
        mosaicContent(Recreation(processDeath = false), graph, holder, MosaicNavigationConfig(), gesture)
        awaitText("home")
        runOnUiThread { checkNotNull(holder["root"]).navigate("detail") }
        waitForIdle()
        val settled = onRoot().captureToImage().toPixelMap()
        mainClock.autoAdvance = false
        listOf(0f, 0.5f).forEach { progress ->
            runOnIdle { gesture.drag(progress) }
            repeat(5) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
            }
        }
        val halfway = onRoot().captureToImage().toPixelMap()
        onNodeWithText("detail").assertExists()
        runOnIdle { gesture.release() }
        mainClock.autoAdvance = true
        waitForIdle()
        onNodeWithText("home").assertExists()
        onNodeWithText("detail").assertDoesNotExist()
        return !halfway.buffer.contentEquals(settled.buffer)
    }

    @Test
    fun theBackGestureUsesThePredictiveTransitionOfTheScreen() = composeTestCase {
        val result = whenever { fadesWithTheGesture(own = fade(1000), default = null) }

        then { assertTrue(result) }
    }

    @Test
    fun theBackGestureOfAScreenWithoutOneUsesThatOfTheGraph() = composeTestCase {
        val result = whenever { fadesWithTheGesture(own = null, default = fade(1000)) }

        then { assertTrue(result) }
    }

    @Test
    fun theBackGestureWithoutAnyHasNoTransition() = composeTestCase {
        val result = whenever { fadesWithTheGesture(own = null, default = null) }

        then { assertFalse(result) }
    }

    @Test
    fun withoutAnyItChangesAtOnce() = composeTestCase {
        val lengths = whenever { lengths(own = null, default = null) }

        then { assertTrue(lengths.all { it <= 50 }, "$lengths") }
    }
}
