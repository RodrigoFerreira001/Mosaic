package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.overlays

import androidx.compose.ui.test.onNodeWithTag
import dev.catbit.mosaic.client.exceptions.OverlayNotExistsException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKind
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog.DismissDialogEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog.DisplayDialogEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DismissDialogEventTest : PlatformUiTest() {

    private fun display(id: String = "confirm") = DisplayDialogEventSchema(
        "display_$id", EventTriggers.onClick(), null, id, persistentListOf(checkbox("inside_$id")), true, true
    )

    private fun dismiss(id: String = "confirm") =
        DismissDialogEventSchema("dismiss", EventTriggers.onClick(), outcomes().toPersistentList(), id)

    @Test
    fun theDialogStartsClosingAndOnSuccessFiresWithoutData() = eventTest { harness ->
        given { harness.run(display()) }

        whenever { harness.run(dismiss(), data = "ignored") }

        then {
            assertEquals(true, harness.overlay("confirm", OverlayKind.DIALOG)?.isDismissing)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun anIdWithNoDialogFails() = eventTest { harness ->
        whenever { harness.run(dismiss("missing")) }

        then {
            assertIs<OverlayNotExistsException>(harness.dataOf("onFailure"))
            assertEquals(listOf("onFailure"), harness.ran)
        }
    }

    @Test
    fun theIdOfAnotherKindFailsAndLeavesThatOverlayOpen() = eventTest { harness ->
        given { harness.run(OverlayFixtures.bottomSheet("confirm"), OverlayFixtures.modalBottomSheet("confirm")) }

        whenever { harness.run(dismiss()) }

        then {
            assertEquals(listOf("onFailure"), harness.ran)
            assertEquals(false, harness.overlay("confirm", OverlayKind.BOTTOM_SHEET)?.isDismissing)
            assertEquals(false, harness.overlay("confirm", OverlayKind.MODAL_BOTTOM_SHEET)?.isDismissing)
        }
    }

    @Test
    fun onlyTheNamedDialogCloses() = eventTest { harness ->
        given { harness.run(display("a"), display("b")) }

        whenever { harness.run(dismiss("a")) }

        then {
            assertEquals(true, harness.overlay("a", OverlayKind.DIALOG)?.isDismissing)
            assertEquals(false, harness.overlay("b", OverlayKind.DIALOG)?.isDismissing)
        }
    }

    @Test
    fun aSecondDismissWhileTheDialogIsStillClosingSucceedsToo() = eventTest { harness ->
        given {
            harness.run(display(), dismiss())
            harness.received.clear()
        }

        whenever { harness.run(dismiss()) }

        then { assertEquals(listOf("onSuccess"), harness.ran) }
    }

    @Test
    fun aDialogThatFinishedClosingIsGone() = shownScreenTest { harness ->
        given {
            runShown(harness, display())
            onNodeWithTag("inside_confirm").assertExists()
        }

        whenever { runShown(harness, dismiss()) }

        then {
            onNodeWithTag("inside_confirm").assertDoesNotExist()
            assertEquals(null, harness.overlay("confirm", OverlayKind.DIALOG))
        }
    }

    @Test
    fun dismissingAClosedDialogFails() = shownScreenTest { harness ->
        given {
            runShown(harness, display())
            onNodeWithTag("inside_confirm").assertExists()
            runShown(harness, dismiss())
            harness.received.clear()
        }

        whenever {
            runShown(harness, dismiss())
        }

        then { assertIs<OverlayNotExistsException>(harness.dataOf("onFailure")) }
    }
}
