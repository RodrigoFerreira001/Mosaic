package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.overlays

import androidx.compose.ui.test.onNodeWithTag
import dev.catbit.mosaic.client.exceptions.OverlayNotExistsException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKind
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.modal_bottom_sheet.DismissModalBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DismissModalBottomSheetEventTest : PlatformUiTest() {

    private fun display(id: String = "filters") = OverlayFixtures.modalBottomSheet(id)

    private fun dismiss(id: String = "filters") =
        DismissModalBottomSheetEventSchema("dismiss", EventTriggers.onClick(), outcomes().toPersistentList(), id)

    @Test
    fun theSheetStartsClosingAndOnSuccessFiresWithoutData() = eventTest { harness ->
        given { harness.run(display()) }

        whenever { harness.run(dismiss(), data = "ignored") }

        then {
            assertEquals(true, harness.overlay("filters", OverlayKind.MODAL_BOTTOM_SHEET)?.isDismissing)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun anIdWithNoSheetFails() = eventTest { harness ->
        whenever { harness.run(dismiss("missing")) }

        then {
            assertIs<OverlayNotExistsException>(harness.dataOf("onFailure"))
            assertEquals(listOf("onFailure"), harness.ran)
        }
    }

    @Test
    fun theIdOfAnotherKindFailsAndLeavesThatOverlayOpen() = eventTest { harness ->
        given { harness.run(OverlayFixtures.dialog("filters"), OverlayFixtures.bottomSheet("filters")) }

        whenever { harness.run(dismiss()) }

        then {
            assertEquals(listOf("onFailure"), harness.ran)
            assertEquals(false, harness.overlay("filters", OverlayKind.DIALOG)?.isDismissing)
            assertEquals(false, harness.overlay("filters", OverlayKind.BOTTOM_SHEET)?.isDismissing)
        }
    }

    @Test
    fun onlyTheNamedSheetCloses() = eventTest { harness ->
        given { harness.run(display("a"), display("b")) }

        whenever { harness.run(dismiss("a")) }

        then {
            assertEquals(true, harness.overlay("a", OverlayKind.MODAL_BOTTOM_SHEET)?.isDismissing)
            assertEquals(false, harness.overlay("b", OverlayKind.MODAL_BOTTOM_SHEET)?.isDismissing)
        }
    }

    @Test
    fun aSecondDismissWhileTheSheetIsStillClosingSucceedsToo() = eventTest { harness ->
        given {
            harness.run(display(), dismiss())
            harness.received.clear()
        }

        whenever { harness.run(dismiss()) }

        then { assertEquals(listOf("onSuccess"), harness.ran) }
    }

    @Test
    fun aSheetThatFinishedClosingIsGone() = shownScreenTest { harness ->
        given {
            runShown(harness, display())
            onNodeWithTag("modal_filters").assertExists()
        }

        whenever { runShown(harness, dismiss()) }

        then {
            onNodeWithTag("modal_filters").assertDoesNotExist()
            assertEquals(null, harness.overlay("filters", OverlayKind.MODAL_BOTTOM_SHEET))
        }
    }

    @Test
    fun dismissingAClosedSheetFails() = shownScreenTest { harness ->
        given {
            runShown(harness, display())
            onNodeWithTag("modal_filters").assertExists()
            runShown(harness, dismiss())
            harness.received.clear()
        }

        whenever {
            runShown(harness, dismiss())
        }

        then { assertIs<OverlayNotExistsException>(harness.dataOf("onFailure")) }
    }
}
