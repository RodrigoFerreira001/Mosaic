package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.overlays

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKind
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.MosaicScreen
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.screen.ChangeScreenStateEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import org.koin.compose.KoinIsolatedContext
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult

/** The overlay of [kind] the screen holds under [id], or `null`. */
fun EventHarness.overlay(id: String, kind: OverlayKind): ScreenTileSchema.StackableOverlay? =
    screen.root.stackableOverlays.singleOrNull { it.id == id && it.overlay.kind == kind }?.overlay

/**
 * Runs [block] on an [EventHarness] whose screen is shown by the real `MosaicScreen` while [inComposition]
 * is `true`; setting it to `false` takes the screen out of the composition, as leaving a nested graph does.
 */
@OptIn(ExperimentalTestApi::class)
fun shownScreenTest(
    inComposition: MutableState<Boolean> = mutableStateOf(true),
    block: suspend TestCase<ComposeUiTest>.(EventHarness) -> Unit
) = runComposeUiTest {
    val harness = EventHarness()
    setContent {
        if (inComposition.value) KoinIsolatedContext(harness.screen.application) {
            MosaicScreen(
                navigatorId = NavigatorsHolder.ROOT_NAVIGATOR_ID,
                screenId = "home",
                navigationData = ScreenNavKey.NavigationData(null),
                parent = null,
                stateHolder = harness.screen.holder
            )
        }
    }
    waitForIdle()
    testCase(this) { block(harness) }
}

/** Runs [events] on the shown screen and waits until the UI has settled. */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.runShown(harness: EventHarness, vararg events: EventSchema) {
    runOnIdle { harness.run(*events) }
    waitForIdle()
}

/** A new state of the screen, which removes every overlay. */
val newScreenState = ChangeScreenStateEventSchema("change", EventTriggers.onClick(), null, ChangeScreenStateEventSchema.State.Initial)

/**
 * The `OnDismiss` contract of a `Display*` event, checked for an overlay of [kind] shown under [id] by [display]
 * (whose children are named after the triggers they listen to) and closed by [dismiss].
 */
@OptIn(ExperimentalTestApi::class)
class OnDismissChecks(
    private val kind: OverlayKind,
    private val id: String,
    private val display: (eventId: String) -> EventSchema,
    private val dismiss: EventSchema
) {

    fun firesOnceAfterTheOverlayLeftTheScreenWithItsIdFreeByThen() = shownScreenTest { harness ->
        val whenDismissed = given { mutableListOf<Any?>() }

        given {
            harness.scripts["onDismiss"] = { whenDismissed += harness.overlay(id, kind) }
            runShown(harness, display("display"))
        }

        whenever { runShown(harness, dismiss) }

        then {
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null, "onDisplay" to null, "onDismiss" to null), harness.received)
            assertEquals(listOf<Any?>(null), whenDismissed)
        }
    }

    fun firesWhenANewStateOfTheScreenRemovesTheShownOverlay() = shownScreenTest { harness ->
        given { runShown(harness, display("display")) }

        whenever { runShown(harness, newScreenState) }

        then {
            assertEquals(null, harness.overlay(id, kind))
            assertEquals(listOf("onSuccess", "onDisplay", "onDismiss"), harness.ran)
        }
    }

    fun neverFiresForAnOverlayThatWasNotShown() = eventTest { harness ->
        given { harness.run(display("display")) }

        whenever { harness.run(newScreenState) }

        then {
            assertEquals(null, harness.overlay(id, kind))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    fun neverFiresTwiceForTheSameOverlay() = shownScreenTest { harness ->
        given {
            runShown(harness, display("display"))
            runShown(harness, dismiss)
        }

        whenever {
            runShown(harness, dismiss)
            runShown(harness, newScreenState)
        }

        then { assertEquals(1, harness.ran.count { it == "onDismiss" }) }
    }

    fun displayAndDismissFireOnceWhenTheScreenLeavesTheCompositionAndComesBack(): TestResult {
        val inComposition = mutableStateOf(true)
        return shownScreenTest(inComposition) { harness ->
            given { runShown(harness, display("display")) }

            whenever {
                inComposition.value = false
                waitForIdle()
                inComposition.value = true
                waitForIdle()
                runShown(harness, dismiss)
            }

            then { assertEquals(listOf("onSuccess", "onDisplay", "onDismiss"), harness.ran) }
        }
    }

    fun aFailedDisplayFiresNothingWhenTheFirstOverlayCloses() = shownScreenTest { harness ->
        given { runShown(harness, display("display"), display("again")) }

        whenever { runShown(harness, dismiss) }

        then { assertEquals(listOf("onSuccess", "onFailure", "onDisplay", "onDismiss"), harness.ran) }
    }
}
