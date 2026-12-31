package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DismissSnackbar
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.snackbarIndefiniteDuration
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.snackbarLongDuration
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.snackbarShortDuration
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.snackbarAppearance
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun snackbarEventsEditorial() = mapOf(
    "DisplaySnackbar" to displaySnackbarEditorial(),
    "DismissSnackbar" to dismissSnackbarEditorial(),
)

private val snackbarAppearanceRows = listOf(
    ShowroomProperty("containerColor", "ColorSchema?", "Material default", "Background of the snackbar."),
    ShowroomProperty("contentColor", "ColorSchema?", "Material default", "Color of the message."),
    ShowroomProperty("actionContentColor", "ColorSchema?", "Material default", "Color of the text of the action button."),
    ShowroomProperty("dismissActionContentColor", "ColorSchema?", "Material default", "Color of a close button, which this snackbar does not have: it changes nothing on screen."),
    ShowroomProperty("shape", "ShapeSchema?", "Material default", "Corner shape of the snackbar."),
)

private fun displaySnackbarEditorial() = ShowroomEditorial(
    summary = "Shows a message at the bottom of the screen, with an optional action button.",
    overview = "DisplaySnackbar broadcasts a display command to the screen it runs in. The screen shows the snackbar over its content and reports back what the user did with it: pressed the action, or let it go away.\n\n" +
        "The event itself does not wait for any of that. onSuccess fires as soon as the command is sent. What happens to the snackbar afterwards arrives later, as onSnackbarAction or onSnackbarDismissed.",
    use = listOf(
        "Confirm something that already happened: saved, copied, sent.",
        "Offer a short way back: Undo after a delete, Retry after a failure.",
        "Tell the user about a result without taking them out of what they are doing.",
    ),
    avoid = listOf(
        "The user has to decide something before going on: use DisplayDialog.",
        "The message has to stay visible next to the content: use a tile.",
        "Long text or several actions: use a dialog or a sheet.",
    ),
    mainDemo = {
        editResult("snm")
        editButtons {
            editButton("Show a snackbar") {
                DisplaySnackbar(
                    trigger = EventTriggers.onClick(),
                    message = "Changes saved",
                    events = {
                        setText(EventTriggers.onSuccess(), "snm_result", "onSuccess: the command was sent")
                        setText(EventTriggers.onSnackbarDismissed(), "snm_result", "onSnackbarDismissed: it went away")
                    }
                )
            }
            editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "snm_result", "Nothing sent yet") }
        }
    },
    replacesVariations = true,
    propertyGuide = displaySnackbarGuides(),
    useCases = listOf(undoDeleteUseCase(), retryUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess does not mean the snackbar was shown or seen: the broadcast is fire and forget. Use onSnackbarAction and onSnackbarDismissed to know what happened."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "A snackbar belongs to the screen that sent it. One that is showing when the user leaves the screen goes with it."
        ),
    ),
    related = listOf(
        eventRelation("DismissSnackbar", "Hide the one that is showing"),
        eventRelation("DisplayDialog", "When the user must decide"),
        eventRelation("UpdateTiles", "A message that stays in the content"),
    ),
)

private fun displaySnackbarGuides() = listOf(
    ShowroomPropertyGuide(
        name = "message",
        signature = "String · required · the text",
        description = "The text of the snackbar. It is shown as it is, with no template processing.",
        points = listOf(
            "A long message wraps onto more lines.",
        ),
        demo = {
            editResult("snp")
            editButtons {
                editButton("Short message") {
                    DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Copied")
                }
                editButton("Long message", tonal = false) {
                    DisplaySnackbar(
                        trigger = EventTriggers.onClick(),
                        message = "The report was exported, and the link to download it was copied to the clipboard so you can share it."
                    )
                }
            }
        },
        code = """
            DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Copied")
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "duration",
        signature = "Short | Long | Indefinite · default Short",
        description = "How long the snackbar stays before going away by itself. The helpers are snackbarShortDuration(), snackbarLongDuration() and snackbarIndefiniteDuration().",
        points = listOf(
            "Short and Long time out. Indefinite never does: it stays until the user presses its action, or a DismissSnackbar arrives.",
            "When it times out, onSnackbarDismissed fires.",
        ),
        demo = {
            editResult("snd")
            editButtons {
                editButton("Short") {
                    DisplaySnackbar(
                        trigger = EventTriggers.onClick(),
                        message = "Short duration",
                        duration = snackbarShortDuration(),
                        events = { setText(EventTriggers.onSnackbarDismissed(), "snd_result", "Short: dismissed by itself") }
                    )
                }
                editButton("Long") {
                    DisplaySnackbar(
                        trigger = EventTriggers.onClick(),
                        message = "Long duration",
                        duration = snackbarLongDuration(),
                        events = { setText(EventTriggers.onSnackbarDismissed(), "snd_result", "Long: dismissed by itself") }
                    )
                }
                editButton("Indefinite") {
                    DisplaySnackbar(
                        trigger = EventTriggers.onClick(),
                        message = "Indefinite duration",
                        duration = snackbarIndefiniteDuration(),
                        events = { setText(EventTriggers.onSnackbarDismissed(), "snd_result", "Indefinite: dismissed") }
                    )
                }
                editButton("DismissSnackbar", tonal = false) {
                    DismissSnackbar(trigger = EventTriggers.onClick())
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "snd_result", "Nothing sent yet") }
            }
        },
        code = """
            DisplaySnackbar(
                trigger = EventTriggers.onClick(),
                message = "Saving, do not close the app",
                duration = snackbarIndefiniteDuration()
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "actionLabel",
        signature = "String? · default null · text of the action button",
        description = "Adds a button with this text. Pressing it fires onSnackbarAction and closes the snackbar. Without a label there is no button.",
        points = listOf(
            "A snackbar closed without pressing the action fires onSnackbarDismissed instead. Exactly one of the two fires.",
        ),
        demo = {
            editResult("sna")
            editButtons {
                editButton("Without action") {
                    DisplaySnackbar(
                        trigger = EventTriggers.onClick(),
                        message = "No action here",
                        events = {
                            setText(EventTriggers.onSnackbarAction(), "sna_result", "onSnackbarAction")
                            setText(EventTriggers.onSnackbarDismissed(), "sna_result", "onSnackbarDismissed")
                        }
                    )
                }
                editButton("With Undo") {
                    DisplaySnackbar(
                        trigger = EventTriggers.onClick(),
                        message = "Item deleted",
                        actionLabel = "Undo",
                        duration = snackbarLongDuration(),
                        events = {
                            setText(EventTriggers.onSnackbarAction(), "sna_result", "onSnackbarAction: the user pressed Undo")
                            setText(EventTriggers.onSnackbarDismissed(), "sna_result", "onSnackbarDismissed: nobody pressed Undo")
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "sna_result", "Nothing sent yet") }
            }
        },
        code = """
            DisplaySnackbar(
                trigger = EventTriggers.onClick(),
                message = "Item deleted",
                actionLabel = "Undo",
                events = {
                    UpdateTiles(trigger = EventTriggers.onSnackbarAction(), updates = { update("item", inlineTileUpdateData("text" to "Item restored")) })
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "appearance",
        signature = "SnackbarAppearanceSchema? · default null · snackbarAppearance(...)",
        description = "Colors and shape of the snackbar. Each property left null keeps the Material 3 default, so you only set what you want to change.",
        reference = snackbarAppearanceRows,
        demo = {
            editResult("snr")
            editButtons {
                editButton("Default look") {
                    DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Default appearance", actionLabel = "Action")
                }
                editButton("Custom look") {
                    DisplaySnackbar(
                        trigger = EventTriggers.onClick(),
                        message = "Tertiary colors, cut corners",
                        actionLabel = "Action",
                        appearance = snackbarAppearance(
                            containerColor = color(themeColorTertiaryContainer()),
                            contentColor = color(themeColorOnTertiaryContainer()),
                            actionContentColor = color(themeColorTertiary()),
                            shape = cutCornerShape(all = 12)
                        )
                    )
                }
            }
        },
        code = """
            DisplaySnackbar(
                trigger = EventTriggers.onClick(),
                message = "Tertiary colors, cut corners",
                actionLabel = "Action",
                appearance = snackbarAppearance(
                    containerColor = color(themeColorTertiaryContainer()),
                    contentColor = color(themeColorOnTertiaryContainer()),
                    actionContentColor = color(themeColorTertiary()),
                    shape = cutCornerShape(all = 12)
                )
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess, onSnackbarAction and onSnackbarDismissed",
        signature = "Three triggers, none with data",
        description = "onSuccess fires right away. Later, exactly one of onSnackbarAction and onSnackbarDismissed fires, depending on how the snackbar ended.",
        points = listOf(
            "A second snackbar sent while one is showing waits its turn: the screen shows one at a time.",
        ),
        demo = {
            editResult("snt")
            editButtons {
                editButton("Watch the order") {
                    DisplaySnackbar(
                        trigger = EventTriggers.onClick(),
                        message = "Press Undo or wait",
                        actionLabel = "Undo",
                        events = {
                            setText(EventTriggers.onSuccess(), "snt_result", "1. onSuccess, the snackbar is just starting")
                            setText(EventTriggers.onSnackbarAction(), "snt_result", "2. onSnackbarAction")
                            setText(EventTriggers.onSnackbarDismissed(), "snt_result", "2. onSnackbarDismissed")
                        }
                    )
                }
                editButton("Two in a row", tonal = false) {
                    DisplaySnackbar(
                        trigger = EventTriggers.onClick(),
                        message = "First",
                        events = { setText(EventTriggers.onSnackbarDismissed(), "snt_result", "First was dismissed") }
                    )
                    DisplaySnackbar(
                        trigger = EventTriggers.onClick(),
                        message = "Second",
                        events = { setText(EventTriggers.onSnackbarDismissed(), "snt_result", "Second was dismissed") }
                    )
                }
                editButton("Reset", tonal = false) {
                    DismissSnackbar(trigger = EventTriggers.onClick())
                    setText(EventTriggers.onClick(), "snt_result", "Nothing sent yet")
                }
            }
        },
        code = """
            DisplaySnackbar(
                trigger = EventTriggers.onClick(),
                message = "Press Undo or wait",
                actionLabel = "Undo",
                events = {
                    UpdateTiles(trigger = EventTriggers.onSnackbarAction(), updates = { update("item", inlineTileUpdateData("text" to "Item restored")) })
                    UpdateTiles(trigger = EventTriggers.onSnackbarDismissed(), updates = { update("item", inlineTileUpdateData("text" to "Item deleted for good")) })
                }
            )
        """.trimIndent()
    ),
)

private fun undoDeleteUseCase() = ShowroomUseCase(
    title = "Undo a delete",
    scenario = "Deleting an item takes effect at once and offers Undo for a while. If the user presses Undo, the item comes back. If the snackbar goes away by itself, the delete is final.",
    code = """
        Button(
            text = "Delete report",
            events = {
                UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("row", inlineTileUpdateData("text" to "Report: deleted")) })
                DisplaySnackbar(
                    trigger = EventTriggers.onClick(),
                    message = "Report deleted",
                    actionLabel = "Undo",
                    duration = snackbarLongDuration(),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onSnackbarAction(), updates = { update("row", inlineTileUpdateData("text" to "Report: restored")) })
                        UpdateTiles(trigger = EventTriggers.onSnackbarDismissed(), updates = { update("row", inlineTileUpdateData("text" to "Report: deleted for good")) })
                    }
                )
            }
        )
    """,
    demo = {
        SimpleText(id = "snu_row", text = "Report: in your files", typography = typographyBodyMedium(), style = editFull)
        editButtons {
            editButton("Delete report") {
                setText(EventTriggers.onClick(), "snu_row", "Report: deleted")
                DisplaySnackbar(
                    trigger = EventTriggers.onClick(),
                    message = "Report deleted",
                    actionLabel = "Undo",
                    duration = snackbarLongDuration(),
                    events = {
                        setText(EventTriggers.onSnackbarAction(), "snu_row", "Report: restored")
                        setText(EventTriggers.onSnackbarDismissed(), "snu_row", "Report: deleted for good")
                    }
                )
            }
            editButton("Reset", tonal = false) {
                DismissSnackbar(trigger = EventTriggers.onClick())
                setText(EventTriggers.onClick(), "snu_row", "Report: in your files")
            }
        }
    }
)

private fun retryUseCase() = ShowroomUseCase(
    title = "A failure that stays until the user acts",
    scenario = "A save failed. The snackbar stays, with no timeout, until the user presses Retry or something else dismisses it. Retry runs the save again.",
    code = """
        DisplaySnackbar(
            trigger = EventTriggers.onFailure(),
            message = "Could not save",
            actionLabel = "Retry",
            duration = snackbarIndefiniteDuration(),
            events = {
                TriggerEvent(trigger = EventTriggers.onSnackbarAction(), eventId = "save")
            }
        )
    """,
    demo = {
        editResult("snq", "Not saved")
        editButtons {
            editButton("Save, and fail") {
                setText(EventTriggers.onClick(), "snq_result", "Saving failed")
                DisplaySnackbar(
                    trigger = EventTriggers.onClick(),
                    message = "Could not save",
                    actionLabel = "Retry",
                    duration = snackbarIndefiniteDuration(),
                    events = { setText(EventTriggers.onSnackbarAction(), "snq_result", "Retry pressed, saving again") }
                )
            }
            editButton("Reset", tonal = false) {
                DismissSnackbar(trigger = EventTriggers.onClick())
                setText(EventTriggers.onClick(), "snq_result", "Not saved")
            }
        }
    }
)

private fun dismissSnackbarEditorial() = ShowroomEditorial(
    summary = "Hides the snackbar that is showing on the screen.",
    overview = "DismissSnackbar broadcasts a dismiss command to the screen. The snackbar that is showing goes away at once, and its onSnackbarDismissed fires as if it had timed out.\n\n" +
        "It takes no parameters: there is no id, and it always targets the snackbar showing now.",
    use = listOf(
        "The condition the snackbar was about is over: a connection came back, a task finished.",
        "An Indefinite snackbar has to go away without the user pressing its action.",
        "The screen is about to show something that replaces it.",
    ),
    avoid = listOf(
        "You want to hide a specific snackbar among several: it only reaches the one showing.",
    ),
    mainDemo = {
        editResult("dsm")
        editButtons {
            editButton("Show an indefinite snackbar") {
                DisplaySnackbar(
                    trigger = EventTriggers.onClick(),
                    message = "Waiting for the connection",
                    duration = snackbarIndefiniteDuration(),
                    events = { setText(EventTriggers.onSnackbarDismissed(), "dsm_result", "The snackbar was dismissed") }
                )
            }
            editButton("DismissSnackbar") {
                DismissSnackbar(
                    trigger = EventTriggers.onClick(),
                    events = { setText(EventTriggers.onSuccess(), "dsm_result", "DismissSnackbar: onSuccess") }
                )
            }
            editButton("Reset", tonal = false) {
                DismissSnackbar(trigger = EventTriggers.onClick())
                setText(EventTriggers.onClick(), "dsm_result", "Nothing sent yet")
            }
        }
    },
    replacesVariations = true,
    propertyGuide = dismissSnackbarGuides(),
    useCases = listOf(connectionUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires every time, right after the command was sent, even when no snackbar is showing. It is not an answer to whether something was dismissed."
        ),
    ),
    related = listOf(
        eventRelation("DisplaySnackbar", "Show one"),
        eventRelation("DismissDialog", "The same, for a dialog by id"),
    ),
)

private fun dismissSnackbarGuides() = listOf(
    ShowroomPropertyGuide(
        name = "No parameters",
        signature = "Dismisses whichever snackbar is showing",
        description = "The event has no id and no options. It reaches the snackbar showing at that moment.",
        points = listOf(
            "With nothing showing it does nothing, and still fires onSuccess.",
            "With snackbars waiting behind the one showing, the next one appears after the dismiss.",
        ),
        demo = {
            editResult("dsn")
            editButtons {
                editButton("Nothing showing: dismiss") {
                    DismissSnackbar(
                        trigger = EventTriggers.onClick(),
                        events = { setText(EventTriggers.onSuccess(), "dsn_result", "onSuccess, even with nothing to dismiss") }
                    )
                }
                editButton("Show two, then dismiss one at a time", tonal = false) {
                    DisplaySnackbar(
                        trigger = EventTriggers.onClick(),
                        message = "First",
                        duration = snackbarIndefiniteDuration(),
                        events = { setText(EventTriggers.onSnackbarDismissed(), "dsn_result", "First dismissed") }
                    )
                    DisplaySnackbar(
                        trigger = EventTriggers.onClick(),
                        message = "Second",
                        duration = snackbarIndefiniteDuration(),
                        events = { setText(EventTriggers.onSnackbarDismissed(), "dsn_result", "Second dismissed") }
                    )
                }
                editButton("DismissSnackbar", tonal = false) {
                    DismissSnackbar(trigger = EventTriggers.onClick())
                }
                editButton("Reset", tonal = false) {
                    DismissSnackbar(trigger = EventTriggers.onClick())
                    DismissSnackbar(trigger = EventTriggers.onClick())
                    setText(EventTriggers.onClick(), "dsn_result", "Nothing sent yet")
                }
            }
        },
        code = """
            DismissSnackbar(trigger = EventTriggers.onClick())
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess",
        signature = "Always fires, with no data",
        description = "Fires right after the command was sent. There is no onFailure: the event cannot tell whether there was a snackbar to dismiss.",
        demo = {
            editResult("dso")
            editButtons {
                editButton("Dismiss and report") {
                    DismissSnackbar(
                        trigger = EventTriggers.onClick(),
                        events = {
                            setText(EventTriggers.onSuccess(), "dso_result", "onSuccess")
                            setText(EventTriggers.onFailure(), "dso_result", "onFailure")
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "dso_result", "Nothing sent yet") }
            }
        },
        code = """
            DismissSnackbar(
                trigger = EventTriggers.onClick(),
                events = { DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Command sent") }
            )
        """.trimIndent()
    ),
)

private fun connectionUseCase() = ShowroomUseCase(
    title = "A status message that lasts as long as the condition",
    scenario = "While the connection is down an Indefinite snackbar tells the user. When the connection comes back, DismissSnackbar removes it, so the message never outlives the problem.",
    code = """
        DisplaySnackbar(trigger = EventTriggers.onClick(), message = "You are offline", duration = snackbarIndefiniteDuration())

        DismissSnackbar(trigger = EventTriggers.onClick())
    """,
    demo = {
        editResult("dsc", "Online")
        editButtons {
            editButton("Go offline") {
                setText(EventTriggers.onClick(), "dsc_result", "Offline")
                DisplaySnackbar(
                    trigger = EventTriggers.onClick(),
                    message = "You are offline",
                    duration = snackbarIndefiniteDuration()
                )
            }
            editButton("Back online", tonal = false) {
                DismissSnackbar(trigger = EventTriggers.onClick())
                setText(EventTriggers.onClick(), "dsc_result", "Online")
            }
        }
    }
)
