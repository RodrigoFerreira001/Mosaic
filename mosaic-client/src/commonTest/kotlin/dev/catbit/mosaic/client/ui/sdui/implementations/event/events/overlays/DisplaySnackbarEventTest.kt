package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.overlays

import androidx.compose.material3.SnackbarDuration
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listen
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileScreenTilesBroadcastData
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.snackbar.DismissSnackbarEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.snackbar.DisplaySnackbarEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.style.SnackbarAppearanceSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DisplaySnackbarEventTest : PlatformUiTest() {

    private fun display(
        message: String = "Saved",
        duration: DisplaySnackbarEventSchema.SnackbarDuration = DisplaySnackbarEventSchema.SnackbarDuration.Short,
        actionLabel: String? = null,
        appearance: SnackbarAppearanceSchema? = null
    ) = DisplaySnackbarEventSchema(
        "snackbar", EventTriggers.onClick(),
        (outcomes() + listener("onAction", EventTriggers.onSnackbarAction()) + listener("onDismissed", EventTriggers.onSnackbarDismissed())).toPersistentList(),
        message, duration, actionLabel, appearance
    )

    private val dismiss = DismissSnackbarEventSchema("dismiss", EventTriggers.onClick(), null)

    @Test
    fun theSnackbarIsBroadcastWithItsMessageActionAndAppearanceAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val heard = given { listen(harness) }
        val appearance = given { SnackbarAppearanceSchema(containerColor = ColorSchema.Hex("#FF0000")) }

        whenever { harness.run(display(message = "Deleted", actionLabel = "Undo", appearance = appearance), data = "ignored") }

        then {
            val snackbar = assertIs<ScreenTileScreenTilesBroadcastData.DisplaySnackbar>(heard.single())
            assertEquals("Deleted", snackbar.message)
            assertEquals("Undo", snackbar.actionLabel)
            assertEquals(appearance, snackbar.appearance)
            assertEquals(SnackbarDuration.Short, snackbar.duration)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun eachDurationMapsOntoMaterials() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(*DisplaySnackbarEventSchema.SnackbarDuration.entries.map { display(duration = it) }.toTypedArray()) }

        then {
            assertEquals(
                listOf(SnackbarDuration.Short, SnackbarDuration.Long, SnackbarDuration.Indefinite),
                heard.map { (it as ScreenTileScreenTilesBroadcastData.DisplaySnackbar).duration }
            )
        }
    }

    @Test
    fun theDefaultsAreAShortSnackbarWithNoActionAndNoAppearance() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(DisplaySnackbarEventSchema("snackbar", EventTriggers.onClick(), null, "Saved")) }

        then {
            val snackbar = assertIs<ScreenTileScreenTilesBroadcastData.DisplaySnackbar>(heard.single())
            assertEquals(SnackbarDuration.Short, snackbar.duration)
            assertEquals(null, snackbar.actionLabel)
            assertEquals(null, snackbar.appearance)
        }
    }

    @Test
    fun pressingTheActionFiresOnSnackbarAction() = shownScreenTest { harness ->
        given {
            runShown(harness, display(actionLabel = "Undo", duration = DisplaySnackbarEventSchema.SnackbarDuration.Indefinite))
            onNodeWithText("Saved").assertExists()
        }

        whenever {
            onNodeWithText("Undo").performClick()
            waitForIdle()
        }

        then {
            onNodeWithText("Saved").assertDoesNotExist()
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null, "onAction" to null), harness.received)
        }
    }

    @Test
    fun aShortSnackbarGoesAwayOnItsOwnAndFiresOnSnackbarDismissed() = shownScreenTest { harness ->
        given {
            runShown(harness, display())
            onNodeWithText("Saved").assertExists()
            assertEquals(listOf("onSuccess"), harness.ran)
        }

        whenever {
            mainClock.advanceTimeBy(10_000)
            waitForIdle()
        }

        then {
            onNodeWithText("Saved").assertDoesNotExist()
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null, "onDismissed" to null), harness.received)
        }
    }

    @Test
    fun dismissingTheSnackbarFiresOnSnackbarDismissed() = shownScreenTest { harness ->
        given { runShown(harness, display(actionLabel = "Undo", duration = DisplaySnackbarEventSchema.SnackbarDuration.Indefinite)) }

        whenever { runShown(harness, dismiss) }

        then {
            onNodeWithText("Saved").assertDoesNotExist()
            assertEquals(listOf("onSuccess", "onDismissed"), harness.ran)
        }
    }

    @Test
    fun anIndefiniteSnackbarStaysUntilItIsDismissed() = shownScreenTest { harness ->
        given { runShown(harness, display(duration = DisplaySnackbarEventSchema.SnackbarDuration.Indefinite)) }

        whenever {
            mainClock.advanceTimeBy(60_000)
            waitForIdle()
        }

        then {
            onNodeWithText("Saved").assertExists()
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }
}
