package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.style.SheetAppearanceSchema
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
import dev.catbit.mosaic.server.builder.event.builders.overlays.bottom_sheet.DismissBottomSheet
import dev.catbit.mosaic.server.builder.event.builders.overlays.bottom_sheet.DisplayBottomSheet
import dev.catbit.mosaic.server.builder.event.builders.overlays.modal_bottom_sheet.DismissModalBottomSheet
import dev.catbit.mosaic.server.builder.event.builders.overlays.modal_bottom_sheet.DisplayModalBottomSheet
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.sheetAppearance
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun sheetEventsEditorial() = mapOf(
    "DisplayBottomSheet" to displaySheetEditorial(modal = false),
    "DismissBottomSheet" to dismissSheetEditorial(modal = false),
    "DisplayModalBottomSheet" to displaySheetEditorial(modal = true),
    "DismissModalBottomSheet" to dismissSheetEditorial(modal = true),
)

private val sheetAppearanceRows = listOf(
    ShowroomProperty("shape", "ShapeSchema?", "Material expanded shape", "Corner shape of the sheet."),
    ShowroomProperty("containerColor", "ColorSchema?", "Material sheet container", "Background of the sheet."),
    ShowroomProperty("contentColor", "ColorSchema?", "follows the container", "Default color of the content."),
    ShowroomProperty("tonalElevation", "ElevationSchema?", "Material default", "Tonal elevation, built with elevation(dp)."),
    ShowroomProperty("scrimColor", "ColorSchema?", "Material scrim", "Color of the area behind the sheet. Only the modal sheet has one."),
    ShowroomProperty("maxWidth", "Int?", "400", "Maximum width of the sheet, in dp."),
    ShowroomProperty("dragHandle", "Boolean?", "null", "true always draws the handle, false draws neither the handle nor its spacer, null draws the handle when the sheet is cancellable and an empty 44dp spacer otherwise."),
)

private class SheetKind(val modal: Boolean) {
    val event = if (modal) "DisplayModalBottomSheet" else "DisplayBottomSheet"
    val dismissEvent = if (modal) "DismissModalBottomSheet" else "DismissBottomSheet"
    val idName = if (modal) "modalBottomSheetId" else "bottomSheetId"
    val noun = if (modal) "modal bottom sheet" else "bottom sheet"
}

private fun EventSchemaBuilderScope.showSheet(
    modal: Boolean,
    trigger: dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger = EventTriggers.onClick(),
    sheetId: String,
    isCancellable: Boolean = true,
    fill: Boolean = false,
    allowsPartialExpansion: Boolean = false,
    appearance: SheetAppearanceSchema? = null,
    events: EventSchemaBuilderScope.() -> Unit = {},
    tiles: TileSchemaBuilderScope.() -> Unit
) {
    if (modal) {
        DisplayModalBottomSheet(
            trigger = trigger,
            modalBottomSheetId = sheetId,
            isCancellable = isCancellable,
            fill = fill,
            allowsPartialExpansion = allowsPartialExpansion,
            appearance = appearance,
            events = events,
            tiles = { Column(style = { padding(horizontal = 16, vertical = 8) }, tiles = tiles) }
        )
    } else {
        DisplayBottomSheet(
            trigger = trigger,
            bottomSheetId = sheetId,
            isCancellable = isCancellable,
            fill = fill,
            allowsPartialExpansion = allowsPartialExpansion,
            appearance = appearance,
            events = events,
            tiles = { Column(style = { padding(horizontal = 16, vertical = 8) }, tiles = tiles) }
        )
    }
}

private fun EventSchemaBuilderScope.hideSheet(
    modal: Boolean,
    trigger: dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger = EventTriggers.onClick(),
    sheetId: String,
    events: EventSchemaBuilderScope.() -> Unit = {}
) {
    if (modal) DismissModalBottomSheet(trigger = trigger, modalBottomSheetId = sheetId, events = events)
    else DismissBottomSheet(trigger = trigger, bottomSheetId = sheetId, events = events)
}

private fun TileSchemaBuilderScope.sheetClose(modal: Boolean, sheetId: String, text: String = "Close") {
    Button(
        text = text,
        buttonType = textButton(),
        events = { hideSheet(modal, sheetId = sheetId) }
    )
}

private fun displaySheetEditorial(modal: Boolean): ShowroomEditorial {
    val k = SheetKind(modal)
    val p = if (modal) "dmb" else "dbs"
    return ShowroomEditorial(
        summary = if (modal) "Opens a panel from the bottom that dims and blocks the screen behind it." else "Opens a panel from the bottom without blocking the screen behind it.",
        overview = if (modal)
            "DisplayModalBottomSheet adds a modal bottom sheet to the screen. The content is any list of tiles. The screen behind is dimmed by a scrim and cannot be used until the sheet is gone.\n\nThe sheet is registered under an id so that DismissModalBottomSheet can close it later. It slides in and out, and the user can drag it away unless it is not cancellable."
        else
            "DisplayBottomSheet adds a bottom sheet to the screen. The content is any list of tiles. Unlike the modal sheet it has no scrim and does not block anything: the screen behind stays usable while the sheet is open.\n\nThe sheet is registered under an id so that DismissBottomSheet can close it later. It slides in and out, and the user can drag it away unless it is not cancellable.",
        use = if (modal) listOf(
            "Pick one option from a list, or fill a short form, without leaving the screen.",
            "Secondary actions for an item: share, edit, delete.",
            "Content that needs more room than a dialog.",
        ) else listOf(
            "Supplementary content that sits next to the page: a player, a summary, a filter panel.",
            "Something the user should be able to read while still scrolling the page.",
        ),
        avoid = if (modal) listOf(
            "A short yes or no question: a dialog fits better.",
            "Content the user must see together with the page: use the non-modal DisplayBottomSheet.",
        ) else listOf(
            "The user must answer before going on: use DisplayModalBottomSheet or a dialog.",
        ),
        mainDemo = {
            editResult(p + "m")
            editButtons {
                editButton("Open the sheet") {
                    showSheet(
                        modal, sheetId = p + "m_sheet",
                        events = { setText(EventTriggers.onSuccess(), p + "m_result", "onSuccess: the sheet was added") },
                        tiles = {
                            SimpleText(text = "A ${k.noun} is built from tiles.", typography = typographyBodyMedium())
                            sheetClose(modal, p + "m_sheet")
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), p + "m_result", "Nothing sent yet") }
            }
        },
        replacesVariations = true,
        propertyGuide = displaySheetGuides(k, p),
        useCases = listOf(sheetOptionsUseCase(modal, p)),
        callouts = listOf(
            ShowroomCalloutContent(
                ShowroomCalloutKind.INFO,
                "A sheet the user closes by dragging it down, by tapping the scrim or by going back is removed without running any ${k.dismissEvent}. onDismiss still fires on the ${k.event} that opened it, and a ${k.dismissEvent} afterwards fires onFailure."
            ),
            ShowroomCalloutContent(
                ShowroomCalloutKind.INFO,
                "The id is unique per kind of overlay. A dialog, a bottom sheet and a modal bottom sheet can use the same id at once, and each is closed by its own Dismiss event."
            ),
        ),
        related = listOf(
            eventRelation(k.dismissEvent, "Close it by id"),
            eventRelation(if (modal) "DisplayBottomSheet" else "DisplayModalBottomSheet", if (modal) "The same without the scrim" else "The same with a scrim"),
            eventRelation("DisplayDialog", "A centered panel"),
        ),
    )
}

private fun displaySheetGuides(k: SheetKind, p: String) = listOf(
    ShowroomPropertyGuide(
        name = k.idName,
        signature = "String · required · the name of the sheet",
        description = "The key the sheet is registered under. ${k.dismissEvent} with the same string closes it.",
        points = listOf(
            "Unique among the open overlays of the same kind. A dialog or the other kind of sheet may use the same id at the same time.",
            "While an overlay with that id is open, or still closing, a new Display with the same id fails with onFailure and the Throwable \"Overlay <id> already added\".",
        ),
        demo = {
            editResult(p + "i")
            editButtons {
                editButton("Open, then try the same id") {
                    showSheet(
                        k.modal, sheetId = p + "i_sheet",
                        tiles = {
                            SimpleText(text = "Press the button to open a sheet under the same id.", typography = typographyBodyMedium())
                            Button(
                                text = "Open again",
                                buttonType = filledTonalButton(),
                                events = {
                                    showSheet(
                                        k.modal, sheetId = p + "i_sheet",
                                        tiles = { SimpleText(text = "Never shown") },
                                        events = {
                                            setText(EventTriggers.onSuccess(), p + "i_result", "Same id: onSuccess")
                                            setTextFromIncoming(EventTriggers.onFailure(), p + "i_result", "Same id: onFailure <||>")
                                        }
                                    )
                                }
                            )
                            sheetClose(k.modal, p + "i_sheet")
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), p + "i_result", "Nothing sent yet") }
            }
        },
        code = """
            ${k.event}(
                trigger = EventTriggers.onClick(),
                ${k.idName} = "options",
                tiles = { SimpleText(text = "Options") }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "tiles",
        signature = "block of tiles · required · the content",
        description = "Any tiles, in a column under the drag handle. The sheet adds no padding around them, unlike a dialog: the demos wrap their content in a Column with 16dp of padding. Their events run like anywhere else on the screen, and they can update tiles of the page.",
        demo = {
            editResult(p + "t")
            editButtons {
                editButton("Sheet that writes to the page") {
                    showSheet(
                        k.modal, sheetId = p + "t_sheet",
                        tiles = {
                            SimpleText(text = "Pick one", typography = typographyBodyMedium())
                            Button(
                                text = "Small",
                                buttonType = filledTonalButton(),
                                events = {
                                    setText(EventTriggers.onClick(), p + "t_result", "You picked small")
                                    hideSheet(k.modal, sheetId = p + "t_sheet")
                                }
                            )
                            Button(
                                text = "Large",
                                buttonType = filledTonalButton(),
                                events = {
                                    setText(EventTriggers.onClick(), p + "t_result", "You picked large")
                                    hideSheet(k.modal, sheetId = p + "t_sheet")
                                }
                            )
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), p + "t_result", "Nothing sent yet") }
            }
        },
        code = """
            ${k.event}(
                trigger = EventTriggers.onClick(),
                ${k.idName} = "size",
                tiles = {
                    Button(
                        text = "Small",
                        events = {
                            UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("choice", inlineTileUpdateData("text" to "You picked small")) })
                            ${k.dismissEvent}(trigger = EventTriggers.onClick(), ${k.idName} = "size")
                        }
                    )
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "isCancellable",
        signature = "Boolean · default true",
        description = "Whether the user can close the sheet by gesture and by going back${if (k.modal) ", and by tapping the scrim" else ""}. With false only a ${k.dismissEvent} closes it. The drag handle is hidden by default when it is false.",
        demo = {
            editResult(p + "c")
            editButtons {
                editButton("Cancellable") {
                    showSheet(
                        k.modal, sheetId = p + "c_sheet", isCancellable = true,
                        tiles = { SimpleText(text = "Drag me down${if (k.modal) " or tap the scrim" else ""}.", typography = typographyBodyMedium()) }
                    )
                }
                editButton("Not cancellable") {
                    showSheet(
                        k.modal, sheetId = p + "c_locked", isCancellable = false,
                        tiles = {
                            SimpleText(text = "Dragging does nothing. Use the button.", typography = typographyBodyMedium())
                            sheetClose(k.modal, p + "c_locked")
                        }
                    )
                }
            }
        },
        code = """
            ${k.event}(
                trigger = EventTriggers.onClick(),
                ${k.idName} = "locked",
                isCancellable = false,
                tiles = {
                    Button(text = "Close", events = { ${k.dismissEvent}(trigger = EventTriggers.onClick(), ${k.idName} = "locked") })
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "fill",
        signature = "Boolean · default false",
        description = "true makes the sheet take the full height available. false sizes it to its content.",
        demo = {
            editResult(p + "f")
            editButtons {
                editButton("fill false") {
                    showSheet(
                        k.modal, sheetId = p + "f_false", fill = false,
                        tiles = { SimpleText(text = "As tall as my content.", typography = typographyBodyMedium()); sheetClose(k.modal, p + "f_false") }
                    )
                }
                editButton("fill true") {
                    showSheet(
                        k.modal, sheetId = p + "f_true", fill = true,
                        tiles = { SimpleText(text = "As tall as the screen allows.", typography = typographyBodyMedium()); sheetClose(k.modal, p + "f_true") }
                    )
                }
            }
        },
        code = """
            ${k.event}(
                trigger = EventTriggers.onClick(),
                ${k.idName} = "full",
                fill = true,
                tiles = { SimpleText(text = "As tall as the screen allows") }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "allowsPartialExpansion",
        signature = "Boolean · default false",
        description = "true lets the sheet stop at a half-expanded state before the user drags it to full height. false opens it straight at full height.",
        demo = {
            editResult(p + "e")
            editButtons {
                editButton("Partial expansion true") {
                    showSheet(
                        k.modal, sheetId = p + "e_true", allowsPartialExpansion = true, fill = true,
                        tiles = { SimpleText(text = "I open half way. Drag me up.", typography = typographyBodyMedium()); sheetClose(k.modal, p + "e_true") }
                    )
                }
                editButton("Partial expansion false") {
                    showSheet(
                        k.modal, sheetId = p + "e_false", allowsPartialExpansion = false, fill = true,
                        tiles = { SimpleText(text = "I open at full height.", typography = typographyBodyMedium()); sheetClose(k.modal, p + "e_false") }
                    )
                }
            }
        },
        code = """
            ${k.event}(
                trigger = EventTriggers.onClick(),
                ${k.idName} = "half",
                fill = true,
                allowsPartialExpansion = true,
                tiles = { SimpleText(text = "Drag me up") }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "appearance",
        signature = "SheetAppearanceSchema? · default null · sheetAppearance(...)",
        description = "Shape, colors, elevation, width and drag handle of the sheet. Each property left null keeps the default. ${if (k.modal) "scrimColor colors the area behind the sheet." else "scrimColor is ignored here: a non-modal sheet has no scrim."}",
        reference = sheetAppearanceRows,
        demo = {
            editResult(p + "a")
            editButtons {
                editButton("Styled sheet") {
                    showSheet(
                        k.modal, sheetId = p + "a_sheet",
                        appearance = sheetAppearance(
                            shape = cutCornerShape(all = 24),
                            containerColor = color(themeColorTertiaryContainer()),
                            contentColor = color(themeColorOnTertiaryContainer()),
                            tonalElevation = elevation(6),
                            maxWidth = 320,
                            dragHandle = false
                        ),
                        tiles = { SimpleText(text = "Cut corners, 320dp wide, no handle.", typography = typographyBodyMedium()); sheetClose(k.modal, p + "a_sheet") }
                    )
                }
            }
        },
        code = """
            ${k.event}(
                trigger = EventTriggers.onClick(),
                ${k.idName} = "styled",
                appearance = sheetAppearance(
                    shape = cutCornerShape(all = 24),
                    containerColor = color(themeColorTertiaryContainer()),
                    contentColor = color(themeColorOnTertiaryContainer()),
                    tonalElevation = elevation(6),
                    maxWidth = 320,
                    dragHandle = false
                ),
                tiles = { SimpleText(text = "Cut corners, 320dp wide, no handle.") }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess, onFailure, onDisplay and onDismiss",
        signature = "Four triggers",
        description = "onSuccess fires when the sheet was added, onFailure with the Throwable when it could not be, onDisplay once the sheet is actually on screen, and onDismiss once it has left the screen. None of them forwards data, except the Throwable of onFailure.",
        points = listOf(
            "onSuccess does not mean the sheet is visible yet. onDisplay is the one that does.",
            "onDismiss fires however the sheet was closed: a ${k.dismissEvent} (once its exit animation ended), a drag, a scrim tap, going back, or a new state of the screen (ChangeScreenState, GetScreen, RefreshScreen) while it was open.",
            "It fires once, after the sheet was removed, so its children can open a sheet with the same id again. A sheet that failed to open, or that never got on screen, fires no onDismiss.",
        ),
        demo = {
            editResult(p + "o")
            editButtons {
                editButton("Open and watch") {
                    showSheet(
                        k.modal, sheetId = p + "o_sheet",
                        events = {
                            setText(EventTriggers.onSuccess(), p + "o_result", "1. onSuccess")
                            setText(EventTriggers.onDisplay(), p + "o_result", "2. onDisplay, the sheet is on screen")
                            setText(EventTriggers.onDismiss(), p + "o_result", "3. onDismiss, the sheet is gone")
                        },
                        tiles = { SimpleText(text = "Close me with the button or by dragging me down, then read the result.", typography = typographyBodyMedium()); sheetClose(k.modal, p + "o_sheet") }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), p + "o_result", "Nothing sent yet") }
            }
        },
        code = """
            ${k.event}(
                trigger = EventTriggers.onClick(),
                ${k.idName} = "report",
                events = {
                    UpdateTiles(trigger = EventTriggers.onDisplay(), updates = { update("status", inlineTileUpdateData("text" to "Sheet on screen")) })
                    UpdateTiles(trigger = EventTriggers.onDismiss(), updates = { update("status", inlineTileUpdateData("text" to "Sheet closed")) })
                },
                tiles = { SimpleText(text = "Hello") }
            )
        """.trimIndent()
    ),
)

private fun sheetOptionsUseCase(modal: Boolean, p: String) = ShowroomUseCase(
    title = if (modal) "Actions for an item" else "A panel that lives next to the page",
    scenario = if (modal)
        "Pressing the more button on an item opens a modal sheet with its actions. Choosing one closes the sheet and applies the action."
    else
        "A summary panel opens over the bottom of the page. The page stays usable while it is open: the Press me button below keeps answering with the sheet showing.",
    code = if (modal) """
        DisplayModalBottomSheet(
            trigger = EventTriggers.onClick(),
            modalBottomSheetId = "actions",
            tiles = {
                Button(
                    text = "Share",
                    events = {
                        UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("status", inlineTileUpdateData("text" to "Shared")) })
                        DismissModalBottomSheet(trigger = EventTriggers.onClick(), modalBottomSheetId = "actions")
                    }
                )
            }
        )
    """ else """
        DisplayBottomSheet(
            trigger = EventTriggers.onClick(),
            bottomSheetId = "summary",
            tiles = { SimpleText(text = "Summary of the page") }
        )
    """,
    demo = {
        if (modal) {
            editResult(p + "u", "Item: no action yet")
            editButtons {
                editButton("More") {
                    showSheet(
                        true, sheetId = p + "u_sheet",
                        tiles = {
                            listOf("Share", "Edit", "Delete").forEach { action ->
                                Button(
                                    text = action,
                                    buttonType = textButton(),
                                    events = {
                                        setText(EventTriggers.onClick(), p + "u_result", "Item: $action chosen")
                                        hideSheet(true, sheetId = p + "u_sheet")
                                    }
                                )
                            }
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), p + "u_result", "Item: no action yet") }
            }
        } else {
            editResult(p + "u", "Page button: not pressed")
            editButtons {
                editButton("Open the panel") {
                    showSheet(
                        false, sheetId = p + "u_sheet",
                        tiles = { SimpleText(text = "The page behind me still works.", typography = typographyBodyMedium()); sheetClose(false, p + "u_sheet") }
                    )
                }
                editButton("Press me") {
                    setText(EventTriggers.onClick(), p + "u_result", "Page button: pressed")
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), p + "u_result", "Page button: not pressed") }
            }
        }
    }
)

private fun dismissSheetEditorial(modal: Boolean): ShowroomEditorial {
    val k = SheetKind(modal)
    val p = if (modal) "ddm" else "ddb"
    return ShowroomEditorial(
        summary = "Closes the ${k.noun} registered under an id.",
        overview = "${k.dismissEvent} looks up the overlay registered under ${k.idName} and starts closing it. The sheet slides out, and when it is gone the id is free again.\n\nIt reports whether there was something to close: onFailure fires when nothing is registered under the id.",
        use = listOf(
            "A button inside the sheet closes it: Done, Cancel, a choice.",
            "Something outside ends it: a request answered, a timer finished.",
        ),
        avoid = listOf("You only want the user to be able to leave: leave isCancellable true and let them drag it away."),
        mainDemo = {
            editResult(p + "m")
            editButtons {
                editButton("Open the sheet") {
                    showSheet(
                        modal, sheetId = p + "m_sheet",
                        tiles = { SimpleText(text = "Close me from the page or with the button.", typography = typographyBodyMedium()); sheetClose(modal, p + "m_sheet") }
                    )
                }
                if (!modal) {
                    editButton("${k.dismissEvent} from the page") {
                        hideSheet(false, sheetId = p + "m_sheet", events = editOutcome(p + "m", success = "onSuccess: the sheet is closing", failure = "onFailure"))
                    }
                }
                editButton("Reset", tonal = false) {
                    if (!modal) hideSheet(false, sheetId = p + "m_sheet")
                    setText(EventTriggers.onClick(), p + "m_result", "Nothing sent yet")
                }
            }
        },
        replacesVariations = true,
        propertyGuide = dismissSheetGuides(k, p),
        useCases = emptyList(),
        callouts = listOf(
            ShowroomCalloutContent(
                ShowroomCalloutKind.INFO,
                if (modal) "The modal sheet blocks the page, so the way to close it from outside the sheet is an event that fires by itself, such as a response or a timer, or a button inside the sheet."
                else "The non-modal sheet does not block the page, so a button on the page can close it."
            ),
            ShowroomCalloutContent(
                ShowroomCalloutKind.WARNING,
                "${k.dismissEvent} only finds a ${k.noun}. With the id of a dialog or of the other kind of sheet it fires onFailure and leaves that overlay open; use the Dismiss event of its own kind."
            ),
        ),
        related = listOf(
            eventRelation(k.event, "Open one"),
            eventRelation("DismissDialog", "The same, named for dialogs"),
        ),
    )
}

private fun dismissSheetGuides(k: SheetKind, p: String) = listOf(
    ShowroomPropertyGuide(
        name = k.idName,
        signature = "String · required · the sheet to close",
        description = "Must match the ${k.idName} given to ${k.event}.",
        points = listOf(
            "An id nobody registered, one the user already closed, or one that belongs to another kind of overlay, fires onFailure with the Throwable \"Overlay <id> not exists\".",
            "Dismissing while the sheet is already closing still finds it, so it fires onSuccess again until the sheet is gone.",
        ),
        demo = {
            editResult(p + "i")
            editButtons {
                editButton("Open a sheet") {
                    showSheet(
                        k.modal, sheetId = p + "i_sheet",
                        tiles = {
                            SimpleText(text = "Close me with the buttons.", typography = typographyBodyMedium())
                            Button(
                                text = "Dismiss, then dismiss again after two seconds",
                                buttonType = filledTonalButton(),
                                events = {
                                    hideSheet(
                                        k.modal, sheetId = p + "i_sheet",
                                        events = {
                                            afterSeconds(EventTriggers.onSuccess(), 2) {
                                                hideSheet(
                                                    k.modal, trigger = EventTriggers.onTimeFinish(), sheetId = p + "i_sheet",
                                                    events = {
                                                        setText(EventTriggers.onSuccess(), p + "i_result", "Second dismiss: onSuccess")
                                                        setTextFromIncoming(EventTriggers.onFailure(), p + "i_result", "Second dismiss: onFailure <||>")
                                                    }
                                                )
                                            }
                                        }
                                    )
                                }
                            )
                        }
                    )
                }
                editButton("An id that does not exist", tonal = false) {
                    hideSheet(
                        k.modal, sheetId = p + "i_ghost",
                        events = {
                            setText(EventTriggers.onSuccess(), p + "i_result", "Ghost id: onSuccess")
                            setTextFromIncoming(EventTriggers.onFailure(), p + "i_result", "Ghost id: onFailure <||>")
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), p + "i_result", "Nothing sent yet") }
            }
        },
        code = """
            ${k.dismissEvent}(
                trigger = EventTriggers.onClick(),
                ${k.idName} = "options",
                events = {
                    DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Already closed")
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess and onFailure",
        signature = "Two triggers",
        description = "onSuccess fires, with no data, when the overlay was found and its closing started. onFailure fires with the Throwable when no overlay has that id. Once the sheet is gone, the ${k.event} that opened it fires onDismiss.",
        demo = {
            editResult(p + "o")
            editButtons {
                editButton("Open and dismiss at once") {
                    showSheet(
                        k.modal, sheetId = p + "o_sheet",
                        tiles = { SimpleText(text = "Gone in a moment") },
                        events = {
                            hideSheet(
                                k.modal, trigger = EventTriggers.onDisplay(), sheetId = p + "o_sheet",
                                events = editOutcome(p + "o", success = "Dismissed from onDisplay: onSuccess", failure = "onFailure")
                            )
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), p + "o_result", "Nothing sent yet") }
            }
        },
        code = """
            ${k.dismissEvent}(
                trigger = EventTriggers.onClick(),
                ${k.idName} = "options",
                events = { DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Closing") }
            )
        """.trimIndent()
    ),
)
