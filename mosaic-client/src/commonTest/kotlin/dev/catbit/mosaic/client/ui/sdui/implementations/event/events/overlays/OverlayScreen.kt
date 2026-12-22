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
import org.koin.compose.KoinIsolatedContext
import kotlin.test.assertEquals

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
    block: suspend ComposeUiTest.(EventHarness) -> Unit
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
    block(harness)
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
        var overlayWhenDismissed: Any? = "not dismissed"
        harness.scripts["onDismiss"] = { overlayWhenDismissed = harness.overlay(id, kind) }

        runShown(harness, display("display"))
        runShown(harness, dismiss)

        assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null, "onDisplay" to null, "onDismiss" to null), harness.received)
        assertEquals(null, overlayWhenDismissed)
    }

    fun firesWhenANewStateOfTheScreenRemovesTheShownOverlay() = shownScreenTest { harness ->
        runShown(harness, display("display"))

        runShown(harness, newScreenState)

        assertEquals(null, harness.overlay(id, kind))
        assertEquals(listOf("onSuccess", "onDisplay", "onDismiss"), harness.ran)
    }

    fun neverFiresForAnOverlayThatWasNotShown() = eventTest { harness ->
        harness.run(display("display"))

        harness.run(newScreenState)

        assertEquals(null, harness.overlay(id, kind))
        assertEquals(listOf("onSuccess"), harness.ran)
    }

    fun neverFiresTwiceForTheSameOverlay() = shownScreenTest { harness ->
        runShown(harness, display("display"))
        runShown(harness, dismiss)
        runShown(harness, dismiss)

        runShown(harness, newScreenState)

        assertEquals(1, harness.ran.count { it == "onDismiss" })
    }

    fun displayAndDismissFireOnceWhenTheScreenLeavesTheCompositionAndComesBack(): Unit {
        val inComposition = mutableStateOf(true)
        shownScreenTest(inComposition) { harness ->
            runShown(harness, display("display"))

            inComposition.value = false
            waitForIdle()
            inComposition.value = true
            waitForIdle()
            runShown(harness, dismiss)

            assertEquals(listOf("onSuccess", "onDisplay", "onDismiss"), harness.ran)
        }
    }

    fun aFailedDisplayFiresNothingWhenTheFirstOverlayCloses() = shownScreenTest { harness ->
        runShown(harness, display("display"), display("again"))

        runShown(harness, dismiss)

        assertEquals(listOf("onSuccess", "onFailure", "onDisplay", "onDismiss"), harness.ran)
    }
}
