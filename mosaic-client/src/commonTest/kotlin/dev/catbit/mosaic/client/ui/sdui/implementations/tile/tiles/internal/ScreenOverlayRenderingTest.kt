package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal

import dev.catbit.mosaic.client.test.support.tileTest
import kotlinx.coroutines.test.TestResult
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.test.support.TileSwitcher
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKey
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKind
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.system_broadcast.SystemBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.text.simple_text.SimpleTextTileRenderer
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.SimpleTextTileSchema
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import org.koin.dsl.module
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ScreenOverlayRenderingTest : PlatformUiTest() {

    private val koin = module {
        single { SystemBroadcastChannel() }
    }

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(SimpleTextTileSchema::class to SimpleTextTileRenderer)

    private fun label(text: String) = SimpleTextTileSchema(
        id = "label-$text", events = null, style = StyleSchema.default(), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        text = text, color = null, typography = null, autoSize = null, fontSize = null, fontStyle = null, fontWeight = null,
        fontFamily = null, letterSpacing = null, textDecoration = null, textAlign = null, lineHeight = null, overflow = null,
        softWrap = null, maxLines = null, minLines = null
    )

    private fun overlay(kind: OverlayKind, text: String, dismissing: Boolean = false): ScreenTileSchema.StackableOverlay = when (kind) {
        OverlayKind.BOTTOM_SHEET -> ScreenTileSchema.StackableOverlay.BottomSheet(persistentListOf(label(text)), true, dismissing, false, false)
        OverlayKind.MODAL_BOTTOM_SHEET -> ScreenTileSchema.StackableOverlay.ModalBottomSheet(persistentListOf(label(text)), true, dismissing, false, false)
        OverlayKind.DIALOG -> ScreenTileSchema.StackableOverlay.Dialog(persistentListOf(label(text)), true, dismissing, false)
    }

    private fun screen(vararg overlays: Pair<String, ScreenTileSchema.StackableOverlay>, instance: String = "first") = ScreenTileSchema(
        id = "screen", tiles = persistentListOf(), events = null, navigationDrawerTiles = null,
        state = ScreenTileSchema.State.DISPLAYING,
        stackableOverlays = overlays.map { (id, overlay) -> ScreenTileSchema.OverlayEntry(id, "$instance-$id-${overlay.kind}", overlay) }.toImmutableList()
    )

    private fun overlayTest(events: MutableList<UIEvent>, block: suspend TestCase<TileSwitcher<ScreenTileSchema>>.() -> Unit) =
        tileTest(ScreenTileRenderer, onEvent = { events += it }, childRenderers = childRenderers, density = 1f, koinModule = koin, block = block)

    private suspend fun ComposeUiTest.show(screen: ScreenTileSchema, events: MutableList<UIEvent> = mutableListOf()) {
        renderTile(ScreenTileRenderer, screen, onEvent = { events += it }, childRenderers = childRenderers, density = 1f, koinModule = koin)
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
    }

    private fun List<UIEvent>.finishedKeys() = filterIsInstance<UIEvent.TileEventHolderUIEvent>()
        .map { it.event }
        .filterIsInstance<ScreenTileEvents.OnDismissOverlayFinished>()
        .map { it.key }

    private fun List<UIEvent>.displayed() = filterIsInstance<UIEvent.TileEventHolderUIEvent>()
        .map { it.event }
        .filterIsInstance<ScreenTileEvents.OnOverlayDisplayed>()
        .map { it.key to it.instance }

    @Test
    fun overlaysOfDifferentKindsSharingAnIdAreAllRendered() = composeTestCase {
        whenever {
            show(
                screen(
                    "x" to overlay(OverlayKind.DIALOG, "in the dialog"),
                    "x" to overlay(OverlayKind.BOTTOM_SHEET, "in the sheet"),
                    "x" to overlay(OverlayKind.MODAL_BOTTOM_SHEET, "in the modal")
                )
            )
        }

        then {
            onNodeWithText("in the dialog").assertIsDisplayed()
            onNodeWithText("in the sheet").assertIsDisplayed()
            onNodeWithText("in the modal").assertIsDisplayed()
        }
    }

    @Test
    fun aDismissingOverlayReportsItsOwnKindWhenItsExitIsDoneAndLeavesTheSameIdOfOtherKindsShowing(): TestResult {
        val events = mutableListOf<UIEvent>()

        return overlayTest(events) {
            forEachCase(OverlayKind.entries) { dismissed ->
                given { events.clear() }

                whenever {
                    show(screen(*OverlayKind.entries.map { "x" to overlay(it, "text of ${it.name}", dismissing = it == dismissed) }.toTypedArray()))
                    mainClock.advanceTimeBy(1_500)
                    waitForIdle()
                }

                then {
                    assertEquals(listOf(OverlayKey(dismissed, "x")), events.finishedKeys())
                    OverlayKind.entries.filter { it != dismissed }.forEach { onNodeWithText("text of ${it.name}").assertIsDisplayed() }
                }
            }
        }
    }

    @Test
    fun anOverlayThatIsNotDismissingNeverReportsAFinish() = composeTestCase {
        val events = given { mutableListOf<UIEvent>() }

        whenever { show(screen("x" to overlay(OverlayKind.DIALOG, "open"), "y" to overlay(OverlayKind.MODAL_BOTTOM_SHEET, "also open")), events) }

        then { assertTrue(events.finishedKeys().isEmpty()) }
    }

    @Test
    fun eachOverlayReportsItsDisplayOnceWithItsOwnInstance() = composeTestCase {
        val events = given { mutableListOf<UIEvent>() }

        whenever { show(screen(*OverlayKind.entries.map { "x" to overlay(it, "text of ${it.name}") }.toTypedArray()), events) }

        then {
            assertEquals(
                OverlayKind.entries.map { OverlayKey(it, "x") to "first-x-$it" }.toSet(),
                events.displayed().toSet()
            )
            assertEquals(OverlayKind.entries.size, events.displayed().size)
        }
    }

    @Test
    fun aNewInstanceUnderTheSameIdIsReportedAgainAndFinishesWithItsOwnInstance(): TestResult {
        val events = mutableListOf<UIEvent>()

        return overlayTest(events) {
            given { show(screen("x" to overlay(OverlayKind.DIALOG, "first"))) }

            whenever {
                show(screen("x" to overlay(OverlayKind.DIALOG, "second", dismissing = true), instance = "second"))
                mainClock.advanceTimeBy(1_500)
                waitForIdle()
            }

            then {
                val key = OverlayKey(OverlayKind.DIALOG, "x")
                assertEquals(listOf(key to "first-x-DIALOG", key to "second-x-DIALOG"), events.displayed())
                assertEquals(
                    listOf(key to "second-x-DIALOG"),
                    events.filterIsInstance<UIEvent.TileEventHolderUIEvent>().map { it.event }
                        .filterIsInstance<ScreenTileEvents.OnDismissOverlayFinished>().map { it.key to it.instance }
                )
            }
        }
    }
}
