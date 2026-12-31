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
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
    fun itStartsAtItsStartEntryAndTellsIt() = tileScreenTest {
        whenever {
            show(graph(events = listOf(listener("a", EventTriggers.onNavigationEntrySet("a")), listener("b", EventTriggers.onNavigationEntrySet("b")))))
        }

        then {
            assertEquals(listOf("a"), shown())
            assertEquals<List<Pair<String, Any?>>>(listOf("a" to null), harness.received)
        }
    }

    @Test
    fun itTellsTheEntryItGoesTo() = tileScreenTest {
        given {
            show(graph(events = listOf(listener("a", EventTriggers.onNavigationEntrySet("a")), listener("b", EventTriggers.onNavigationEntrySet("b")))))
        }

        whenever { goTo("b") }

        then {
            assertEquals(listOf("b"), shown())
            assertEquals(listOf("a", "b"), harness.ran)
        }
    }

    @Test
    fun itTellsTheEntryItGoesBackTo() = tileScreenTest {
        given {
            show(graph(events = listOf(listener("a", EventTriggers.onNavigationEntrySet("a")), listener("b", EventTriggers.onNavigationEntrySet("b")))))
            goTo("b")
        }

        whenever { goBack() }

        then {
            assertEquals(listOf("a"), shown())
            assertEquals(listOf("a", "b", "a"), harness.ran)
        }
    }

    @Test
    fun anEntryKeepsItsStateWhileAnotherIsOverIt() = tileScreenTest {
        given { show(graph()) }

        whenever {
            node("on_a").performClick()
            goTo("b")
            goBack()
        }

        then { node("on_a").assertIsOn() }
    }

    @Test
    fun itsNavigatorAndEntriesExistOnlyWhileItIsOnScreen() = tileScreenTest {
        given { show(column("root", graph())) }

        val extras = given { harness.screen.koin.get<ScreenExtrasHolder>().forNavigator("inner") }

        given {
            assertNotNull(navigators()["inner"])
            assertNotNull(extras.getExtraOrNull("a"))
        }

        whenever { update("visibility" to "GONE") }

        then {
            assertNull(navigators()["inner"])
            assertNull(extras.getExtraOrNull("a"))
            assertNull(extras.getExtraOrNull("b"))
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { graph().copy(visibility = it) }
    }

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
        suspend fun TileScreen.forward(own: ContentTransitionSchema?, default: ContentTransitionSchema?): List<Boolean> = listOf(150L, 900L).map { at ->
            show(graph(listOf(entry("a"), entry("b", transition = own))).copy(defaultTransition = default))
            leaving("a", at) { navigators()["inner"]!!.navigate("b") }
        }

        suspend fun TileScreen.back(own: ContentTransitionSchema?, default: ContentTransitionSchema?): List<Boolean> = listOf(150L, 900L).map { at ->
            show(graph(listOf(entry("a"), entry("b", popTransition = own))).copy(defaultPopTransition = default))
            goTo("b")
            leaving("b", at) { navigators()["inner"]!!.goBack() }
        }

        val short = given { fade(300) }

        val long = given { fade(1500) }

        forEachCase(mapOf<String, suspend TileScreen.(ContentTransitionSchema?, ContentTransitionSchema?) -> List<Boolean>>("forward" to TileScreen::forward, "back" to TileScreen::back)) { (way, look) ->
            val results = whenever {
                mapOf(
                    "$way, no transition" to look(null, null),
                    "$way, a short default" to look(null, short),
                    "$way, a long default" to look(null, long),
                    "$way, a short one of its own" to look(short, long),
                    "$way, a long one of its own" to look(long, short)
                )
            }

            then {
                assertEquals(
                    mapOf(
                        "$way, no transition" to listOf(false, false),
                        "$way, a short default" to listOf(true, false),
                        "$way, a long default" to listOf(true, true),
                        "$way, a short one of its own" to listOf(true, false),
                        "$way, a long one of its own" to listOf(true, true)
                    ),
                    results
                )
            }
        }
    }

    @Test
    fun theBackGestureUsesThePredictiveTransitionAsFarAsItIsDragged() = tileScreenTest {
        suspend fun TileScreen.fadesB(own: ContentTransitionSchema?, default: ContentTransitionSchema?): Pair<Boolean, Set<String>> {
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
            return faded to shown().toSet()
        }

        val results = whenever { listOf(fadesB(null, null), fadesB(null, fade(1000)), fadesB(fade(1000), null)) }

        then { assertEquals(listOf(false, true, true).map { it to setOf("a") }, results) }
    }

    @Test
    fun theEventsOfAnEntryRunOnItsScreenAndItsFailureTilesShowWhenItFails() = tileScreenTest {
        val fails = given { ChangeScreenStateEventSchema("fail", EventTriggers.onDisplay(), null, ChangeScreenStateEventSchema.State.Failure) }

        given {
            show(graph(listOf(entry("a", initialEvents = listOf(fails)), entry("b"))))
            node("failed_a").assertExists()
            assertEquals(emptyList(), shown())
        }

        whenever { goTo("b") }

        then { assertEquals(listOf("b"), shown()) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        whenever {
            show(decodeTile("""{"type":"NestedNavigationGraph",$REQUIRED,"navigatorId":"inner","startEntryId":"a","entries":[{"screenId":"a","initialTiles":[],"initialEvents":[],"failureTiles":[],"failureEvents":[]}]}"""))
        }

        then {
            node().assertExists()
            assertEquals("a", navigators().topScreenId("inner"))
        }
    }
}
