package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.overlays

import androidx.compose.ui.test.onNodeWithTag
import dev.catbit.mosaic.client.exceptions.OverlayAlreadyAddedException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKind
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema.StackableOverlay
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog.DismissDialogEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog.DisplayDialogEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DialogAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull

class DisplayDialogEventTest : PlatformUiTest() {

    private fun display(
        id: String = "confirm",
        tiles: List<TileSchema> = listOf(checkbox("inside")),
        isCancellable: Boolean = true,
        usePlatformDefaultWidth: Boolean = true,
        appearance: DialogAppearanceSchema? = null,
        eventId: String = "display"
    ) = DisplayDialogEventSchema(
        eventId, EventTriggers.onClick(),
        (outcomes() + listener("onDisplay", EventTriggers.onDisplay()) + listener("onDismiss", EventTriggers.onDismiss())).toPersistentList(),
        id, tiles.toPersistentList(), isCancellable, usePlatformDefaultWidth, appearance
    )

    @Test
    fun theDialogIsAddedWithItsTilesAndOptionsAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val appearance = given { DialogAppearanceSchema(containerColor = ColorSchema.Hex("#FF0000")) }

        whenever { harness.run(display(isCancellable = false, usePlatformDefaultWidth = true, appearance = appearance), data = "ignored") }

        then {
            val dialog = assertIs<StackableOverlay.Dialog>(harness.overlay("confirm", OverlayKind.DIALOG))
            assertEquals(listOf("inside"), dialog.tiles.map { it.id })
            assertEquals(false, dialog.isCancellable)
            assertEquals(true, dialog.usePlatformDefaultWidth)
            assertEquals(appearance, dialog.appearance)
            assertEquals(false, dialog.isDismissing)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun theOtherValuesOfTheOptionsAreKept() = eventTest { harness ->
        whenever { harness.run(display(isCancellable = true, usePlatformDefaultWidth = false)) }

        then {
            val dialog = assertIs<StackableOverlay.Dialog>(harness.overlay("confirm", OverlayKind.DIALOG))
            assertEquals(true, dialog.isCancellable)
            assertEquals(false, dialog.usePlatformDefaultWidth)
            assertEquals(null, dialog.appearance)
        }
    }

    @Test
    fun aSecondDialogUnderTheSameIdFailsAndTheFirstStays() = eventTest { harness ->
        given {
            harness.run(display(tiles = listOf(checkbox("first"))))
            harness.received.clear()
        }

        whenever { harness.run(display(tiles = listOf(checkbox("second")))) }

        then {
            assertIs<OverlayAlreadyAddedException>(harness.dataOf("onFailure"))
            assertEquals(listOf("onFailure"), harness.ran)
            assertEquals(listOf("first"), harness.overlay("confirm", OverlayKind.DIALOG)?.tiles?.map { it.id })
        }
    }

    @Test
    fun aDialogStillClosingKeepsItsIdTaken() = eventTest { harness ->
        given {
            harness.run(display(), DismissDialogEventSchema("dismiss", EventTriggers.onClick(), null, "confirm"))
            harness.received.clear()
        }

        whenever { harness.run(display()) }

        then { assertEquals(listOf("onFailure"), harness.ran) }
    }

    @Test
    fun theSameIdIsFreeForTheOtherKinds() = eventTest { harness ->
        whenever {
            harness.run(
                display(),
                OverlayFixtures.bottomSheet("confirm"),
                OverlayFixtures.modalBottomSheet("confirm")
            )
        }

        then {
            assertNotNull(harness.overlay("confirm", OverlayKind.DIALOG))
            assertNotNull(harness.overlay("confirm", OverlayKind.BOTTOM_SHEET))
            assertNotNull(harness.overlay("confirm", OverlayKind.MODAL_BOTTOM_SHEET))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun onDisplayFiresOnceWhenTheDialogIsShown() = shownScreenTest { harness ->
        given {
            runShown(harness, display())
            onNodeWithTag("inside").assertExists()
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null, "onDisplay" to null), harness.received)
        }

        whenever { runShown(harness, display(id = "other", tiles = listOf(checkbox("other_inside")))) }

        then { assertEquals(listOf("onSuccess", "onDisplay", "onSuccess", "onDisplay"), harness.ran) }
    }

    @Test
    fun aFailedDisplayNeverFiresOnDisplay() = shownScreenTest { harness ->
        given {
            runShown(harness, display())
            harness.received.clear()
        }

        whenever { runShown(harness, display(eventId = "again")) }

        then { assertEquals(listOf("onFailure"), harness.ran) }
    }

    @Test
    fun aDuplicateInTheSameBatchLeavesTheFirstDialogsOnDisplay() = shownScreenTest { harness ->
        whenever { runShown(harness, display(), display(eventId = "again")) }

        then {
            onNodeWithTag("inside").assertExists()
            assertEquals(listOf("onSuccess", "onFailure", "onDisplay"), harness.ran)
        }
    }

    private val onDismiss: OnDismissChecks = OnDismissChecks(OverlayKind.DIALOG, "confirm", { eventId: String -> display(eventId = eventId) }, DismissDialogEventSchema("dismiss", EventTriggers.onClick(), null, "confirm"))

    @Test
    fun onDismissFiresOnceAfterTheDialogLeftTheScreenWithItsIdFreeByThen() = onDismiss.firesOnceAfterTheOverlayLeftTheScreenWithItsIdFreeByThen()

    @Test
    fun onDismissFiresWhenANewStateOfTheScreenRemovesTheShownDialog() = onDismiss.firesWhenANewStateOfTheScreenRemovesTheShownOverlay()

    @Test
    fun onDismissNeverFiresForADialogThatWasNotShown() = onDismiss.neverFiresForAnOverlayThatWasNotShown()

    @Test
    fun onDismissNeverFiresTwiceForTheSameDialog() = onDismiss.neverFiresTwiceForTheSameOverlay()

    @Test
    fun displayAndDismissFireOnceWhenTheScreenLeavesTheCompositionAndComesBack() = onDismiss.displayAndDismissFireOnceWhenTheScreenLeavesTheCompositionAndComesBack()

    @Test
    fun aFailedDisplayFiresNoOnDismissWhenTheFirstDialogCloses() = onDismiss.aFailedDisplayFiresNothingWhenTheFirstOverlayCloses()
}
