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
    title = "OverlayDisplayCallbackHolder",
    text = "Fires OnDisplay when an overlay is actually composed, not when it is only registered.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "A map of overlay id to a suspending callback. The runner registers a closure under the overlay's id before adding the overlay, and the overlay's first effect fires it. fire removes the callback and runs it once on the main dispatcher. cancel removes it without running.",
                "A registration that never fires is cancelled on failure, or when the overlay finishes, so no entry stays in the map. It is the pattern to follow for any mechanism that must fire a trigger from a Compose lifecycle moment instead of a state mutation.",
            ),
        ),
        DocPageSection(
            title = "The three operations",
            table = table(
                "Operation" to 3, "Effect" to 7,
                rows = listOf(
                    listOf("register", "Stores the callback under the overlay id. A second register for the same id replaces the first."),
                    listOf("fire", "Removes the callback and runs it once."),
                    listOf("cancel", "Removes the callback and never runs it."),
                ),
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("DisplayDialog", ShowroomKind.EVENT, "Fires OnDisplay once the dialog is composed."),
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
