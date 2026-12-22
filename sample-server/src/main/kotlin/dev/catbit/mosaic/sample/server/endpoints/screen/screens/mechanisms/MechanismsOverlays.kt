package dev.catbit.mosaic.sample.server.endpoints.screen.screens.mechanisms

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocEntry
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.table

internal fun overlaysMechanismEntries() = listOf(
    stackableOverlaysEntry(),
    displayCallbackEntry(),
    overlayAppearanceEntry(),
)

private fun stackableOverlaysEntry() = DocEntry(
    title = "stackableOverlays and two-phase dismissal",
    text = "Dialogs and sheets live in a map keyed by the id the DSL gave them, and dismissing one takes two steps.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "Bottom sheets, modal bottom sheets and dialogs live in a map on the screen's root holder, in insertion order, keyed by the id given in the DSL. That is why they stack and can be addressed one by one.",
                "Dismissing does not remove an overlay at once. It flips isDismissing, the renderer plays the exit animation, and only then dispatches OnDismissOverlayFinished, which removes the entry. The list of visible overlays leaves out the ones that are dismissing.",
                "Looking a tile up by id checks the visible overlays from top to bottom, then the navigation drawer, then the main tiles.",
            ),
        ),
        DocPageSection(
            title = "The two phases",
            table = table(
                "Phase" to 3, "State" to 7,
                rows = listOf(
                    listOf("1. Dismiss", "isDismissing becomes true. The overlay is still composed and plays its exit animation."),
                    listOf("2. Finished", "The renderer dispatches OnDismissOverlayFinished and the entry leaves the map."),
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "The Display and Dismiss pages of the events section show the overlays working.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("DisplayDialog", ShowroomKind.EVENT, "Adds a dialog under its dialogId."),
        ShowroomRelation("DismissDialog", ShowroomKind.EVENT, "Starts the dismissal."),
    ),
)

private fun displayCallbackEntry() = DocEntry(
    title = "Overlay display and dismiss callbacks",
    text = "Fires OnDisplay when an overlay is actually composed, and OnDismiss once it has left the screen.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "The Display runner hands two callbacks to the overlays editor along with the overlay: one fires OnDisplay, the other OnDismiss. The screen's root holder keeps them with the overlay, under a random instance that tells two overlays shown one after the other under the same id apart.",
                "The overlay's first effect reports that it was composed, and the end of its exit reports that it finished. The holder acts only when the instance is still the one under that id, so a late report from an earlier overlay never reaches a newer one. The callbacks run once the new screen state is published, so an OnDismiss child can show the same id again.",
                "A custom overlay-like tile gets the same through the onDisplay and onDismiss parameters of addDialog, addBottomSheet and addModalBottomSheet.",
            ),
        ),
        DocPageSection(
            title = "When each one fires",
            table = table(
                "Moment" to 4, "What fires" to 6,
                rows = listOf(
                    listOf("The overlay is composed", "OnDisplay, once. Leaving the composition and coming back does not fire it again."),
                    listOf("A Dismiss event", "Its own OnSuccess at once, then OnDismiss on the Display once the exit animation ended."),
                    listOf("A gesture, a scrim tap or back", "OnDismiss on the Display, with no Dismiss event."),
                    listOf("A new state of the screen", "ChangeScreenState, GetScreen and RefreshScreen remove every overlay; OnDismiss fires for each one that was shown."),
                    listOf("A display that failed", "Nothing: no overlay was added."),
                    listOf("The screen goes away", "Nothing."),
                ),
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("DisplayDialog", ShowroomKind.EVENT, "Fires OnDisplay once the dialog is composed and OnDismiss once it is gone."),
    ),
)

private fun overlayAppearanceEntry() = DocEntry(
    title = "Overlay appearance path",
    text = "How the appearance of a dialog, sheet or snackbar travels from the event to the screen.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "The appearance of DisplayDialog, DisplayBottomSheet, DisplayModalBottomSheet and DisplaySnackbar is passed by the runner to the overlays editor, stored on the overlay in the screen holder, copied into the screen schema and applied by the screen renderer over the current look.",
                "A snackbar's appearance rides on the broadcast, in a SnackbarVisuals that the screen's host reads.",
            ),
        ),
        DocPageSection(
            title = "What it means for a custom overlay",
            paragraphs = listOf(
                "A custom overlay needs every hop of that path. An appearance left null changes nothing, so the overlay keeps the default look.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("DisplaySnackbar", ShowroomKind.EVENT, "Takes a SnackbarAppearanceSchema."),
    ),
)
