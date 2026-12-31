package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.sample.server.BuildConfig
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.overlays.bottom_sheet.DismissBottomSheet
import dev.catbit.mosaic.server.builder.event.builders.overlays.bottom_sheet.DisplayBottomSheet
import dev.catbit.mosaic.server.builder.event.builders.overlays.dialog.DismissDialog
import dev.catbit.mosaic.server.builder.event.builders.overlays.dialog.DisplayDialog
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.dialogAppearance
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun dialogEventsEditorial() = mapOf(
    "DisplayDialog" to displayDialogEditorial(),
    "DismissDialog" to dismissDialogEditorial(),
)

private val dialogAppearanceRows = listOf(
    ShowroomProperty("shape", "ShapeSchema?", "large theme shape", "Corner shape of the dialog surface."),
    ShowroomProperty("containerColor", "ColorSchema?", "theme surface", "Background of the dialog surface."),
    ShowroomProperty("contentColor", "ColorSchema?", "follows the container", "Default color of the content."),
    ShowroomProperty("tonalElevation", "ElevationSchema?", "none", "Tonal elevation of the surface, built with elevation(dp)."),
)

private fun TileSchemaBuilderScope.closeButton(dialogId: String, text: String = "Close") {
    Button(
        text = text,
        buttonType = textButton(),
        events = { DismissDialog(trigger = EventTriggers.onClick(), dialogId = dialogId) }
    )
}

private fun displayDialogEditorial() = ShowroomEditorial(
    summary = "Opens a dialog, built from tiles, over the screen.",
    overview = "DisplayDialog adds a dialog to the screen it runs in. The content is any list of tiles, and the dialog is registered under a dialogId so that DismissDialog can close it later.\n\n" +
        "A dialog dims the screen and takes the focus: the content behind it cannot be used until the dialog is gone.",
    use = listOf(
        "A decision that has to be made before going on: confirm a delete, accept a change.",
        "A short form or a choice that does not deserve its own screen.",
        "Work in progress that must block the screen until it ends.",
    ),
    avoid = listOf(
        "A passing message: use DisplaySnackbar.",
        "Content that is long or needs scrolling and the page behind: use a bottom sheet.",
        "The user should keep using the screen: a dialog blocks it.",
    ),
    mainDemo = {
        editResult("ddm")
        editButtons {
            editButton("Open the dialog") {
                DisplayDialog(
                    trigger = EventTriggers.onClick(),
                    dialogId = "ddm_dialog",
                    events = { setText(EventTriggers.onSuccess(), "ddm_result", "onSuccess: the dialog was added") },
                    tiles = {
                        SimpleText(text = "A dialog is built from tiles.", typography = typographyBodyMedium())
                        closeButton("ddm_dialog")
                    }
                )
            }
            editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "ddm_result", "Nothing sent yet") }
        }
    },
    replacesVariations = true,
    propertyGuide = displayDialogGuides(),
    useCases = listOf(confirmDeleteUseCase(), blockingProgressUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "A dialog the user closes by tapping outside or going back is removed without running any DismissDialog. onDismiss still fires on the DisplayDialog that opened it, and a DismissDialog afterwards fires onFailure."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The id is unique per kind of overlay. A dialog, a bottom sheet and a modal bottom sheet can use the same id at once, and each is closed by its own Dismiss event."
        ),
    ),
    related = listOf(
        eventRelation("DismissDialog", "Close it by id"),
        eventRelation("DisplayModalBottomSheet", "A blocking panel from the bottom"),
        eventRelation("DisplaySnackbar", "A message that does not block"),
    ),
)

private fun displayDialogGuides() = listOf(
    ShowroomPropertyGuide(
        name = "dialogId",
        signature = "String · required · the name of the dialog",
        description = "The key the dialog is registered under. DismissDialog with the same string closes it.",
        points = listOf(
            "Unique among the open overlays of the same kind. A bottom sheet or a modal bottom sheet may use the same id at the same time.",
            "While a dialog with that id is open, or is still closing, a new Display with the same id fails with onFailure and the Throwable \"Overlay <id> already added\".",
            "Once the dialog is gone the id is free again.",
        ),
        demo = {
            editResult("ddi")
            editButtons {
                editButton("Open, then try the same id") {
                    DisplayDialog(
                        trigger = EventTriggers.onClick(),
                        dialogId = "ddi_dialog",
                        tiles = {
                            SimpleText(text = "Press the button to open a dialog under the same id.", typography = typographyBodyMedium())
                            Button(
                                text = "Open again",
                                buttonType = filledTonalButton(),
                                events = {
                                    DisplayDialog(
                                        trigger = EventTriggers.onClick(),
                                        dialogId = "ddi_dialog",
                                        tiles = { SimpleText(text = "Never shown") },
                                        events = {
                                            setText(EventTriggers.onSuccess(), "ddi_result", "Same id: onSuccess")
                                            setTextFromIncoming(EventTriggers.onFailure(), "ddi_result", "Same id: onFailure <||>")
                                        }
                                    )
                                }
                            )
                            Button(
                                text = "Open a sheet with the same id",
                                buttonType = filledTonalButton(),
                                events = {
                                    DisplayBottomSheet(
                                        trigger = EventTriggers.onClick(),
                                        bottomSheetId = "ddi_dialog",
                                        tiles = {
                                            SimpleText(text = "A sheet and a dialog under the same id.", typography = typographyBodyMedium())
                                            Button(
                                                text = "Close the sheet",
                                                buttonType = textButton(),
                                                events = { DismissBottomSheet(trigger = EventTriggers.onClick(), bottomSheetId = "ddi_dialog") }
                                            )
                                        },
                                        events = {
                                            setText(EventTriggers.onSuccess(), "ddi_result", "Sheet with the same id: onSuccess")
                                            setTextFromIncoming(EventTriggers.onFailure(), "ddi_result", "Sheet with the same id: onFailure <||>")
                                        }
                                    )
                                }
                            )
                            closeButton("ddi_dialog")
                        }
                    )
                }
                editButton("Reset", tonal = false) {
                    DismissBottomSheet(trigger = EventTriggers.onClick(), bottomSheetId = "ddi_dialog")
                    setText(EventTriggers.onClick(), "ddi_result", "Nothing sent yet")
                }
            }
        },
        code = """
            DisplayDialog(
                trigger = EventTriggers.onClick(),
                dialogId = "confirm_delete",
                tiles = {
                    SimpleText(text = "Delete this item?")
                    Button(
                        text = "Close",
                        events = { DismissDialog(trigger = EventTriggers.onClick(), dialogId = "confirm_delete") }
                    )
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "tiles",
        signature = "block of tiles · required · the content",
        description = "Any tiles, in a column inside the dialog surface, with 24dp of padding around them. Their events run like anywhere else on the screen, and they can update tiles of the page behind.",
        points = listOf(
            "A dialog with no way to close it, and isCancellable false, can only be closed by a DismissDialog from somewhere else.",
        ),
        demo = {
            editResult("ddt")
            editButtons {
                editButton("Dialog that writes to the page") {
                    DisplayDialog(
                        trigger = EventTriggers.onClick(),
                        dialogId = "ddt_dialog",
                        tiles = {
                            SimpleText(text = "Pick one", typography = typographyBodyMedium())
                            Button(
                                text = "Red",
                                buttonType = filledTonalButton(),
                                events = {
                                    setText(EventTriggers.onClick(), "ddt_result", "You picked red")
                                    DismissDialog(trigger = EventTriggers.onClick(), dialogId = "ddt_dialog")
                                }
                            )
                            Button(
                                text = "Blue",
                                buttonType = filledTonalButton(),
                                events = {
                                    setText(EventTriggers.onClick(), "ddt_result", "You picked blue")
                                    DismissDialog(trigger = EventTriggers.onClick(), dialogId = "ddt_dialog")
                                }
                            )
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "ddt_result", "Nothing sent yet") }
            }
        },
        code = """
            DisplayDialog(
                trigger = EventTriggers.onClick(),
                dialogId = "pick",
                tiles = {
                    Button(
                        text = "Red",
                        events = {
                            UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("choice", inlineTileUpdateData("text" to "You picked red")) })
                            DismissDialog(trigger = EventTriggers.onClick(), dialogId = "pick")
                        }
                    )
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "isCancellable",
        signature = "Boolean · default true",
        description = "Whether the user can close the dialog by tapping outside it or going back. With false only a DismissDialog closes it.",
        points = listOf(
            "A dialog closed by the user fires no event.",
        ),
        demo = {
            editResult("ddc")
            editButtons {
                editButton("Cancellable") {
                    DisplayDialog(
                        trigger = EventTriggers.onClick(),
                        dialogId = "ddc_dialog",
                        isCancellable = true,
                        tiles = { SimpleText(text = "Tap outside to close me.", typography = typographyBodyMedium()) }
                    )
                }
                editButton("Not cancellable") {
                    DisplayDialog(
                        trigger = EventTriggers.onClick(),
                        dialogId = "ddc_dialog_locked",
                        isCancellable = false,
                        tiles = {
                            SimpleText(text = "Tapping outside does nothing. Use the button.", typography = typographyBodyMedium())
                            closeButton("ddc_dialog_locked")
                        }
                    )
                }
            }
        },
        code = """
            DisplayDialog(
                trigger = EventTriggers.onClick(),
                dialogId = "locked",
                isCancellable = false,
                tiles = {
                    Button(text = "Close", events = { DismissDialog(trigger = EventTriggers.onClick(), dialogId = "locked") })
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "usePlatformDefaultWidth",
        signature = "Boolean · default false in the DSL",
        description = "In a narrow window, true keeps the platform's default dialog width, which leaves a margin at the sides, and false takes the whole width. Either way the dialog is at most 560 dp wide and fills that width whatever its content, so in a wide window both look the same.",
        demo = {
            editResult("ddw")
            editButtons {
                editButton("Default width true") {
                    DisplayDialog(
                        trigger = EventTriggers.onClick(),
                        dialogId = "ddw_dialog_true",
                        usePlatformDefaultWidth = true,
                        tiles = {
                            SimpleText(text = "Platform width. This sentence is long enough to wrap if the dialog is narrow.", typography = typographyBodyMedium())
                            closeButton("ddw_dialog_true")
                        }
                    )
                }
                editButton("Default width false") {
                    DisplayDialog(
                        trigger = EventTriggers.onClick(),
                        dialogId = "ddw_dialog_false",
                        usePlatformDefaultWidth = false,
                        tiles = {
                            SimpleText(text = "Whole width. This sentence is long enough to wrap if the dialog is narrow.", typography = typographyBodyMedium())
                            closeButton("ddw_dialog_false")
                        }
                    )
                }
            }
        },
        code = """
            DisplayDialog(
                trigger = EventTriggers.onClick(),
                dialogId = "wide",
                usePlatformDefaultWidth = false,
                tiles = { SimpleText(text = "Edge to edge on a phone") }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "appearance",
        signature = "DialogAppearanceSchema? · default null · dialogAppearance(...)",
        description = "Shape, colors and elevation of the dialog surface. Each property left null keeps the default.",
        reference = dialogAppearanceRows,
        demo = {
            editResult("dda")
            editButtons {
                editButton("Styled dialog") {
                    DisplayDialog(
                        trigger = EventTriggers.onClick(),
                        dialogId = "dda_dialog",
                        appearance = dialogAppearance(
                            shape = cutCornerShape(all = 24),
                            containerColor = color(themeColorTertiaryContainer()),
                            contentColor = color(themeColorOnTertiaryContainer()),
                            tonalElevation = elevation(6)
                        ),
                        tiles = {
                            SimpleText(text = "Cut corners, tertiary container.", typography = typographyBodyMedium())
                            closeButton("dda_dialog")
                        }
                    )
                }
            }
        },
        code = """
            DisplayDialog(
                trigger = EventTriggers.onClick(),
                dialogId = "styled",
                appearance = dialogAppearance(
                    shape = cutCornerShape(all = 24),
                    containerColor = color(themeColorTertiaryContainer()),
                    contentColor = color(themeColorOnTertiaryContainer()),
                    tonalElevation = elevation(6)
                ),
                tiles = { SimpleText(text = "Cut corners, tertiary container.") }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess, onFailure, onDisplay and onDismiss",
        signature = "Four triggers",
        description = "onSuccess fires when the dialog was added, onFailure with the Throwable when it could not be, onDisplay once the dialog is actually on screen, and onDismiss once it has left the screen. None of them forwards data, except the Throwable of onFailure.",
        points = listOf(
            "onSuccess does not mean the dialog is visible yet. onDisplay is the one that does.",
            "onDismiss fires however the dialog was closed: a DismissDialog, a tap outside, going back, or a new state of the screen (ChangeScreenState, GetScreen, RefreshScreen) while it was open.",
            "It fires once, after the dialog was removed, so its children can open a dialog with the same id again. A dialog that failed to open, or that never got on screen, fires no onDismiss.",
        ),
        demo = {
            editResult("ddo")
            editButtons {
                editButton("Open and watch") {
                    DisplayDialog(
                        trigger = EventTriggers.onClick(),
                        dialogId = "ddo_dialog",
                        events = {
                            setText(EventTriggers.onSuccess(), "ddo_result", "1. onSuccess")
                            setText(EventTriggers.onDisplay(), "ddo_result", "2. onDisplay, the dialog is on screen")
                            setText(EventTriggers.onDismiss(), "ddo_result", "3. onDismiss, the dialog is gone")
                        },
                        tiles = {
                            SimpleText(text = "Close me with the button or by tapping outside, then read the result.", typography = typographyBodyMedium())
                            closeButton("ddo_dialog")
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "ddo_result", "Nothing sent yet") }
            }
        },
        code = """
            DisplayDialog(
                trigger = EventTriggers.onClick(),
                dialogId = "report",
                events = {
                    UpdateTiles(trigger = EventTriggers.onDisplay(), updates = { update("status", inlineTileUpdateData("text" to "Dialog on screen")) })
                    UpdateTiles(trigger = EventTriggers.onDismiss(), updates = { update("status", inlineTileUpdateData("text" to "Dialog closed")) })
                },
                tiles = { SimpleText(text = "Hello") }
            )
        """.trimIndent()
    ),
)

private fun confirmDeleteUseCase() = ShowroomUseCase(
    title = "Confirm before deleting",
    scenario = "Deleting is final, so the button opens a dialog first. Cancel just closes it. Delete does the work, closes it and tells the user.",
    code = """
        Button(
            text = "Delete account",
            events = {
                DisplayDialog(
                    trigger = EventTriggers.onClick(),
                    dialogId = "confirm_delete",
                    tiles = {
                        SimpleText(text = "Delete the account? This cannot be undone.")
                        Button(text = "Cancel", events = { DismissDialog(trigger = EventTriggers.onClick(), dialogId = "confirm_delete") })
                        Button(
                            text = "Delete",
                            events = {
                                UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("status", inlineTileUpdateData("text" to "Account deleted")) })
                                DismissDialog(trigger = EventTriggers.onClick(), dialogId = "confirm_delete")
                            }
                        )
                    }
                )
            }
        )
    """,
    demo = {
        editResult("ddu1", "Account: active")
        editButtons {
            editButton("Delete account") {
                DisplayDialog(
                    trigger = EventTriggers.onClick(),
                    dialogId = "ddu1_dialog",
                    tiles = {
                        SimpleText(text = "Delete the account? This cannot be undone.", typography = typographyBodyMedium())
                        Button(
                            text = "Cancel",
                            buttonType = textButton(),
                            events = {
                                setText(EventTriggers.onClick(), "ddu1_result", "Account: kept")
                                DismissDialog(trigger = EventTriggers.onClick(), dialogId = "ddu1_dialog")
                            }
                        )
                        Button(
                            text = "Delete",
                            events = {
                                setText(EventTriggers.onClick(), "ddu1_result", "Account: deleted")
                                DismissDialog(trigger = EventTriggers.onClick(), dialogId = "ddu1_dialog")
                            }
                        )
                    }
                )
            }
            editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "ddu1_result", "Account: active") }
        }
    }
)

private fun blockingProgressUseCase() = ShowroomUseCase(
    title = "Block the screen while something runs",
    scenario = "A request takes a while and the user must not touch anything meanwhile. A dialog that cannot be cancelled covers the screen, and the request closes it when the response arrives.",
    code = """
        DisplayDialog(
            trigger = EventTriggers.onClick(),
            dialogId = "saving",
            isCancellable = false,
            tiles = { SimpleText(text = "Saving, please wait") },
            events = {
                SendNetworkRequest(
                    trigger = EventTriggers.onDisplay(),
                    url = "https://example.com/save",
                    method = HttpMethod.GET,
                    events = {
                        DismissDialog(trigger = EventTriggers.onNetworkResponse(200), dialogId = "saving")
                    }
                )
            }
        )
    """,
    demo = {
        editResult("ddu2")
        editButtons {
            editButton("Save") {
                DisplayDialog(
                    trigger = EventTriggers.onClick(),
                    dialogId = "ddu2_dialog",
                    isCancellable = false,
                    tiles = { SimpleText(text = "Saving, please wait", typography = typographyBodyMedium()) },
                    events = {
                        SendNetworkRequest(
                            trigger = EventTriggers.onDisplay(),
                            url = BuildConfig.BASE_URL + "/slow-response?ms=2500",
                            method = HttpMethod.GET,
                            events = {
                                DismissDialog(trigger = EventTriggers.onNetworkResponse(200), dialogId = "ddu2_dialog")
                                setText(EventTriggers.onNetworkResponse(200), "ddu2_result", "Saved, the dialog closed itself")
                            }
                        )
                    }
                )
            }
            editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "ddu2_result", "Nothing sent yet") }
        }
    }
)

private fun dismissDialogEditorial() = ShowroomEditorial(
    summary = "Closes the dialog registered under an id.",
    overview = "DismissDialog looks up the dialog registered under dialogId and removes it. The dialog goes away at once, with no exit animation to wait for, and the id is free again.\n\n" +
        "It reports whether there was something to close: onFailure fires when nothing is registered under the id.",
    use = listOf(
        "A button inside the dialog closes it: Cancel, Done, Close.",
        "Something outside ends it: a request answered, a timer finished.",
    ),
    avoid = listOf(
        "You only want the user to be able to leave: leave isCancellable true and let them tap outside.",
    ),
    mainDemo = {
        editResult("dim")
        editButtons {
            editButton("Open a non-blocking sheet") {
                DisplayBottomSheet(
                    trigger = EventTriggers.onClick(),
                    bottomSheetId = "dim_sheet",
                    tiles = { SimpleText(text = "A sheet, not a dialog.", typography = typographyBodyMedium()) }
                )
            }
            editButton("DismissDialog with the sheet id") {
                DismissDialog(
                    trigger = EventTriggers.onClick(),
                    dialogId = "dim_sheet",
                    events = {
                        setText(EventTriggers.onSuccess(), "dim_result", "onSuccess: the sheet was closed")
                        setTextFromIncoming(EventTriggers.onFailure(), "dim_result", "onFailure: <||>")
                    }
                )
            }
            editButton("Reset", tonal = false) {
                DismissBottomSheet(trigger = EventTriggers.onClick(), bottomSheetId = "dim_sheet")
                setText(EventTriggers.onClick(), "dim_result", "Nothing sent yet")
            }
        }
    },
    replacesVariations = true,
    propertyGuide = dismissDialogGuides(),
    useCases = emptyList(),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "DismissDialog only finds dialogs. With the id of a bottom sheet or a modal bottom sheet it fires onFailure and leaves the sheet open; use the Dismiss event of that kind."
        ),
    ),
    related = listOf(
        eventRelation("DisplayDialog", "Open one"),
        eventRelation("DismissBottomSheet", "The same, named for sheets"),
    ),
)

private fun dismissDialogGuides() = listOf(
    ShowroomPropertyGuide(
        name = "dialogId",
        signature = "String · required · the dialog to close",
        description = "Must match the dialogId given to DisplayDialog.",
        points = listOf(
            "An id nobody registered, one the user already closed, or one that belongs to a bottom sheet, fires onFailure with the Throwable \"Overlay <id> not exists\".",
            "A second dismiss chained on the first one's onSuccess still finds the dialog, which leaves on the next frame, so it fires onSuccess too. Once the dialog is gone, a dismiss fires onFailure, as with an id that does not exist.",
        ),
        demo = {
            editResult("did")
            editButtons {
                editButton("Open a dialog") {
                    DisplayDialog(
                        trigger = EventTriggers.onClick(),
                        dialogId = "did_dialog",
                        tiles = {
                            SimpleText(text = "Close me with the buttons.", typography = typographyBodyMedium())
                            Button(
                                text = "Dismiss twice",
                                buttonType = filledTonalButton(),
                                events = {
                                    DismissDialog(
                                        trigger = EventTriggers.onClick(),
                                        dialogId = "did_dialog",
                                        events = {
                                            DismissDialog(
                                                trigger = EventTriggers.onSuccess(),
                                                dialogId = "did_dialog",
                                                events = {
                                                    setText(EventTriggers.onSuccess(), "did_result", "Second dismiss: onSuccess")
                                                    setTextFromIncoming(EventTriggers.onFailure(), "did_result", "Second dismiss: onFailure <||>")
                                                }
                                            )
                                        }
                                    )
                                }
                            )
                        }
                    )
                }
                editButton("An id that does not exist", tonal = false) {
                    DismissDialog(
                        trigger = EventTriggers.onClick(),
                        dialogId = "did_ghost",
                        events = {
                            setText(EventTriggers.onSuccess(), "did_result", "Ghost id: onSuccess")
                            setTextFromIncoming(EventTriggers.onFailure(), "did_result", "Ghost id: onFailure <||>")
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "did_result", "Nothing sent yet") }
            }
        },
        code = """
            DismissDialog(
                trigger = EventTriggers.onClick(),
                dialogId = "confirm_delete",
                events = {
                    DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Already closed")
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess and onFailure",
        signature = "Two triggers",
        description = "onSuccess fires, with no data, when the overlay was found and its closing started. onFailure fires with the Throwable when no overlay has that id. Once the dialog is gone, the DisplayDialog that opened it fires onDismiss.",
        demo = {
            editResult("dio")
            editButtons {
                editButton("Open and dismiss at once") {
                    DisplayDialog(
                        trigger = EventTriggers.onClick(),
                        dialogId = "dio_dialog",
                        tiles = { SimpleText(text = "Gone in a moment") },
                        events = {
                            DismissDialog(
                                trigger = EventTriggers.onDisplay(),
                                dialogId = "dio_dialog",
                                events = editOutcome("dio", success = "Dismissed from onDisplay: onSuccess", failure = "onFailure")
                            )
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "dio_result", "Nothing sent yet") }
            }
        },
        code = """
            DismissDialog(
                trigger = EventTriggers.onClick(),
                dialogId = "confirm_delete",
                events = { DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Closed") }
            )
        """.trimIndent()
    ),
)
