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
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.modal_bottom_sheet.DismissModalBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.modal_bottom_sheet.DisplayModalBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SheetAppearanceSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull

class DisplayModalBottomSheetEventTest : PlatformUiTest() {

    private fun display(
        id: String = "filters",
        tiles: List<TileSchema> = listOf(checkbox("inside")),
        isCancellable: Boolean = true,
        fill: Boolean = false,
        allowsPartialExpansion: Boolean = false,
        appearance: SheetAppearanceSchema? = null,
        eventId: String = "display"
    ) = DisplayModalBottomSheetEventSchema(
        eventId, EventTriggers.onClick(),
        (outcomes() + listener("onDisplay", EventTriggers.onDisplay()) + listener("onDismiss", EventTriggers.onDismiss())).toPersistentList(),
        id, tiles.toPersistentList(), isCancellable, fill, allowsPartialExpansion, appearance
    )

    @Test
    fun theSheetIsAddedWithItsTilesAndOptionsAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val appearance = given { SheetAppearanceSchema(maxWidth = 320, dragHandle = false) }

        whenever {
            harness.run(display(isCancellable = false, fill = true, allowsPartialExpansion = false, appearance = appearance), data = "ignored")
        }

        then {
            val sheet = assertIs<StackableOverlay.ModalBottomSheet>(harness.overlay("filters", OverlayKind.MODAL_BOTTOM_SHEET))
            assertEquals(listOf("inside"), sheet.tiles.map { it.id })
            assertEquals(false, sheet.isCancellable)
            assertEquals(true, sheet.fill)
            assertEquals(false, sheet.allowsPartialExpansion)
            assertEquals(appearance, sheet.appearance)
            assertEquals(false, sheet.isDismissing)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun theOtherValuesOfTheOptionsAreKept() = eventTest { harness ->
        whenever { harness.run(display(fill = false, allowsPartialExpansion = true)) }

        then {
            val sheet = assertIs<StackableOverlay.ModalBottomSheet>(harness.overlay("filters", OverlayKind.MODAL_BOTTOM_SHEET))
            assertEquals(true, sheet.isCancellable)
            assertEquals(false, sheet.fill)
            assertEquals(true, sheet.allowsPartialExpansion)
            assertEquals(null, sheet.appearance)
        }
    }

    @Test
    fun eachOptionIsKeptOnItsOwn() = eventTest { harness ->
        whenever { harness.run(display(isCancellable = false, fill = false, allowsPartialExpansion = true)) }

        then {
            val sheet = assertIs<StackableOverlay.ModalBottomSheet>(harness.overlay("filters", OverlayKind.MODAL_BOTTOM_SHEET))
            assertEquals(false, sheet.isCancellable)
            assertEquals(false, sheet.fill)
            assertEquals(true, sheet.allowsPartialExpansion)
        }
    }

    @Test
    fun aSecondSheetUnderTheSameIdFailsAndTheFirstStays() = eventTest { harness ->
        given {
            harness.run(display(tiles = listOf(checkbox("first"))))
            harness.received.clear()
        }

        whenever { harness.run(display(tiles = listOf(checkbox("second")))) }

        then {
            assertIs<OverlayAlreadyAddedException>(harness.dataOf("onFailure"))
            assertEquals(listOf("onFailure"), harness.ran)
            assertEquals(listOf("first"), harness.overlay("filters", OverlayKind.MODAL_BOTTOM_SHEET)?.tiles?.map { it.id })
        }
    }

    @Test
    fun aSheetStillClosingKeepsItsIdTaken() = eventTest { harness ->
        given {
            harness.run(display(), DismissModalBottomSheetEventSchema("dismiss", EventTriggers.onClick(), null, "filters"))
            harness.received.clear()
        }

        whenever { harness.run(display()) }

        then { assertEquals(listOf("onFailure"), harness.ran) }
    }

    @Test
    fun theSameIdIsFreeForTheOtherKinds() = eventTest { harness ->
        whenever { harness.run(display(), OverlayFixtures.dialog("filters"), OverlayFixtures.bottomSheet("filters")) }

        then {
            assertNotNull(harness.overlay("filters", OverlayKind.MODAL_BOTTOM_SHEET))
            assertNotNull(harness.overlay("filters", OverlayKind.DIALOG))
            assertNotNull(harness.overlay("filters", OverlayKind.BOTTOM_SHEET))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun onDisplayFiresOnceWhenTheSheetIsShown() = shownScreenTest { harness ->
        whenever { runShown(harness, display()) }

        then {
            onNodeWithTag("inside").assertExists()
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null, "onDisplay" to null), harness.received)
        }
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
    fun aDuplicateInTheSameBatchLeavesTheFirstSheetsOnDisplay() = shownScreenTest { harness ->
        whenever { runShown(harness, display(), display(eventId = "again")) }

        then {
            onNodeWithTag("inside").assertExists()
            assertEquals(listOf("onSuccess", "onFailure", "onDisplay"), harness.ran)
        }
    }

    private val onDismiss: OnDismissChecks = OnDismissChecks(OverlayKind.MODAL_BOTTOM_SHEET, "filters", { eventId: String -> display(eventId = eventId) }, DismissModalBottomSheetEventSchema("dismiss", EventTriggers.onClick(), null, "filters"))

    @Test
    fun onDismissFiresOnceAfterTheSheetLeftTheScreenWithItsIdFreeByThen() = onDismiss.firesOnceAfterTheOverlayLeftTheScreenWithItsIdFreeByThen()

    @Test
    fun onDismissFiresWhenANewStateOfTheScreenRemovesTheShownSheet() = onDismiss.firesWhenANewStateOfTheScreenRemovesTheShownOverlay()

    @Test
    fun onDismissNeverFiresForASheetThatWasNotShown() = onDismiss.neverFiresForAnOverlayThatWasNotShown()

    @Test
    fun onDismissNeverFiresTwiceForTheSameSheet() = onDismiss.neverFiresTwiceForTheSameOverlay()

    @Test
    fun displayAndDismissFireOnceWhenTheScreenLeavesTheCompositionAndComesBack() = onDismiss.displayAndDismissFireOnceWhenTheScreenLeavesTheCompositionAndComesBack()

    @Test
    fun aFailedDisplayFiresNoOnDismissWhenTheFirstSheetCloses() = onDismiss.aFailedDisplayFiresNothingWhenTheFirstOverlayCloses()
}
