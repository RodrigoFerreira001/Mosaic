package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.overlays

import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listen
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileScreenTilesBroadcastData
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.snackbar.DismissSnackbarEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.snackbar.DisplaySnackbarEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class DismissSnackbarEventTest : PlatformUiTest() {

    private val dismiss = DismissSnackbarEventSchema("dismiss", EventTriggers.onClick(), outcomes().toPersistentList())

    @Test
    fun theDismissIsBroadcastAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(dismiss, data = "ignored") }

        then {
            assertEquals<List<ScreenTilesBroadcastData>>(listOf(ScreenTileScreenTilesBroadcastData.DismissSnackbar()), heard)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun theSnackbarShowingIsHidden() = shownScreenTest { harness ->
        given {
            runShown(
                harness,
                DisplaySnackbarEventSchema("snackbar", EventTriggers.onClick(), null, "Saved", DisplaySnackbarEventSchema.SnackbarDuration.Indefinite)
            )
            onNodeWithText("Saved").assertExists()
        }

        whenever { runShown(harness, dismiss) }

        then {
            onNodeWithText("Saved").assertDoesNotExist()
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun onSuccessFiresWithNoSnackbarShowing() = shownScreenTest { harness ->
        whenever { runShown(harness, dismiss) }

        then { assertEquals(listOf("onSuccess"), harness.ran) }
    }
}
