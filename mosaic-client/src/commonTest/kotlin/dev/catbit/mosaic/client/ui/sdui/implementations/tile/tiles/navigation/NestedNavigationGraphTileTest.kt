package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.ScreenExtrasHolder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.plainText
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.ContentTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.EasingType
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.screen.ChangeScreenStateEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NestedNavigationGraphTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class NestedNavigationGraphTileTest : PlatformUiTest() {

    private fun entry(
        id: String,
        initialEvents: List<EventSchema> = emptyList(),
        failureEvents: List<EventSchema> = emptyList(),
        transition: ContentTransitionSchema? = null,
        popTransition: ContentTransitionSchema? = null
    ) = NestedNavigationGraphTileSchema.Entry(
        screenId = id, initialTiles = persistentListOf(checkbox("on_$id")), initialEvents = initialEvents.toPersistentList(),
        failureTiles = persistentListOf(plainText("failed_$id")), failureEvents = failureEvents.toPersistentList(),
        transition = transition, popTransition = popTransition
    )

    private fun graph(entries: List<NestedNavigationGraphTileSchema.Entry> = listOf(entry("a"), entry("b")), events: List<EventSchema> = emptyList()) =
        NestedNavigationGraphTileSchema(
            id = TILE, events = events.toPersistentList(), style = fixedStyle(300, 200), searchableTerms = null,
            visibility = TileSchema.Visibility.VISIBLE, navigatorId = "inner", entries = entries.toPersistentList(), startEntryId = "a"
        )

    private fun TileScreen.navigators() = harness.screen.koin.get<NavigatorsHolder>()

    private fun TileScreen.goTo(id: String) {
        runOnIdle { checkNotNull(navigators()["inner"]).navigate(id) }
        waitForIdle()
    }

    private fun TileScreen.shown() = listOf("a", "b").filter { onAllNodesWithTag("on_$it", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }

    @Test
    fun itStartsAtItsStartEntryAndTellsEachEntryItShows() = tileScreenTest {
        show(graph(events = listOf(listener("a", EventTriggers.onNavigationEntrySet("a")), listener("b", EventTriggers.onNavigationEntrySet("b")))))
        assertEquals(listOf("a"), shown())
        assertEquals<List<Pair<String, Any?>>>(listOf("a" to null), harness.received)

        goTo("b")
        assertEquals(listOf("b"), shown())
        assertEquals(listOf("a", "b"), harness.ran)

        goBack()
        assertEquals(listOf("a"), shown())
        assertEquals(listOf("a", "b", "a"), harness.ran)
    }

    @Test
    fun anEntryKeepsItsStateWhileAnotherIsOverIt() = tileScreenTest {
        show(graph())
        node("on_a").performClick()
        goTo("b")
        goBack()

        node("on_a").assertIsOn()
    }

    @Test
    fun itsNavigatorAndEntriesExistOnlyWhileItIsOnScreen() = tileScreenTest {
        show(column("root", graph()))
        val extras = harness.screen.koin.get<ScreenExtrasHolder>().forNavigator("inner")
        assertNotNull(navigators()["inner"])
        assertNotNull(extras.getExtraOrNull("a"))

        update("visibility" to "GONE")

        assertNull(navigators()["inner"])
        assertNull(extras.getExtraOrNull("a"))
        assertNull(extras.getExtraOrNull("b"))
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { graph().copy(visibility = it) } }

    private fun fade(millis: Int) = AnimationSpecSchema.Tween(durationMillis = millis, easing = EasingType.LINEAR).let {
        ContentTransitionSchema(persistentListOf(EnterTransitionSchema.FadeIn(it)), persistentListOf(ExitTransitionSchema.FadeOut(it)))
    }

    /** Whether the entry being left is still there [atMillis] into the navigation done by [navigate]. */
    private fun TileScreen.leaving(id: String, atMillis: Long, navigate: () -> Unit): Boolean {
        waitForIdle()
        mainClock.autoAdvance = false
        runOnUiThread(navigate)
        repeat((atMillis / 50).toInt()) {
            mainClock.advanceTimeBy(50)
            waitForIdle()
        }
        return (id in shown()).also {
            mainClock.autoAdvance = true
            waitForIdle()
            assertEquals(false, id in shown())
        }
    }

    @Test
    fun anEntryUsesItsOwnTransitionThenTheOneOfTheGraphThenNone() = tileScreenTest {
        val short = fade(300)
        val long = fade(1500)
        suspend fun forward(own: ContentTransitionSchema?, default: ContentTransitionSchema?): List<Boolean> = listOf(150L, 900L).map { at ->
            show(graph(listOf(entry("a"), entry("b", transition = own))).copy(defaultTransition = default))
            leaving("a", at) { navigators()["inner"]!!.navigate("b") }
        }
        suspend fun back(own: ContentTransitionSchema?, default: ContentTransitionSchema?): List<Boolean> = listOf(150L, 900L).map { at ->
            show(graph(listOf(entry("a"), entry("b", popTransition = own))).copy(defaultPopTransition = default))
            goTo("b")
            leaving("b", at) { navigators()["inner"]!!.goBack() }
        }

        listOf<suspend (ContentTransitionSchema?, ContentTransitionSchema?) -> List<Boolean>>(::forward, ::back).forEach { look ->
            assertEquals(listOf(false, false), look(null, null))
            assertEquals(listOf(true, false), look(null, short))
            assertEquals(listOf(true, true), look(null, long))
            assertEquals(listOf(true, false), look(short, long))
            assertEquals(listOf(true, true), look(long, short))
        }
    }

    @Test
    fun theBackGestureUsesThePredictiveTransitionAsFarAsItIsDragged() = tileScreenTest {
        suspend fun fadesB(own: ContentTransitionSchema?, default: ContentTransitionSchema?): Boolean {
            show(graph(listOf(entry("a"), entry("b").copy(predictivePopTransition = own))).copy(defaultPredictivePopTransition = default))
            goTo("b")
            val settled = pixels()
            mainClock.autoAdvance = false
            listOf(0f, 0.5f).forEach { progress ->
                dragBack(progress)
                repeat(5) {
                    mainClock.advanceTimeByFrame()
                    waitForIdle()
                }
            }
            val faded = "b" in shown() && !pixels().sameAs(settled)
            releaseBack()
            mainClock.autoAdvance = true
            waitForIdle()
            assertEquals(listOf("a"), shown())
            return faded
        }

        assertEquals(false, fadesB(null, null))
        assertEquals(true, fadesB(null, fade(1000)))
        assertEquals(true, fadesB(fade(1000), null))
    }

    @Test
    fun theEventsOfAnEntryRunOnItsScreenAndItsFailureTilesShowWhenItFails() = tileScreenTest {
        val fails = ChangeScreenStateEventSchema("fail", EventTriggers.onDisplay(), null, ChangeScreenStateEventSchema.State.Failure)
        show(graph(listOf(entry("a", initialEvents = listOf(fails)), entry("b"))))

        node("failed_a").assertExists()
        assertEquals(emptyList(), shown())
        goTo("b")
        assertEquals(listOf("b"), shown())
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        show(decodeTile("""{"type":"NestedNavigationGraph",$REQUIRED,"navigatorId":"inner","startEntryId":"a","entries":[{"screenId":"a","initialTiles":[],"initialEvents":[],"failureTiles":[],"failureEvents":[]}]}"""))
        node().assertExists()
        assertEquals("a", navigators().topScreenId("inner"))
    }
}
