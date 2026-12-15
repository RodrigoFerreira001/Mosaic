package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.event.builders.data.EvaluateData
import dev.catbit.mosaic.server.builder.event.builders.data.incomingData
import dev.catbit.mosaic.server.builder.event.builders.data.isNotBlank
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.seconds
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.progress.LinearProgressIndicator
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

internal fun tileManagementEventsEditorial() = mapOf(
    "UpdateTiles" to updateTilesEditorial(),
)

private val wide: dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope.() -> Unit = {
    size(width = fillHorizontally(), height = wrapVertically())
}

private fun updateTilesEditorial() = ShowroomEditorial(
    summary = "Changes fields of tiles that are already on screen, by id, without fetching the screen again.",
    overview = "UpdateTiles is how a screen reacts. Each update names a tile by its id and the fields to change, and the client merges those fields into the tile: " +
        "only the listed fields change, everything else on the tile stays as it was. That is enough to set a label, disable a button while a request runs, show or hide a section, move a progress bar or clear a field.\n\n" +
        "The data of an update comes in three forms. inlineTileUpdateData writes literal values. mappedIncomingTileUpdateData fills a template from the incomingData of the event that came before, " +
        "so a text field can feed a label. incomingTileUpdateData applies the incomingData itself when it is a map. All updates of one event are attempted, in order, even when one of them fails.",
    use = listOf(
        "A tap or an edit must change something visible now: a label, a disabled state, a progress value, a visibility.",
        "A chain needs to show progress between its steps, such as a loading flag before a request and its removal after.",
        "A value that arrives from another event, a slider or a text field, has to be mirrored into other tiles.",
        "Several tiles must change together, in one step, so the screen never shows a half-updated state.",
    ),
    avoid = listOf(
        "The structure changes, with tiles appearing or disappearing: use AddTiles, RemoveTiles or ReplaceTiles, because UpdateTiles only edits fields of tiles that exist.",
        "The tile does not exist yet. The update fails and fires onFailure, so a section that may be absent has to be guarded.",
        "You need to read a value back: UpdateTiles only writes. Read with GetData and decide with EvaluateData.",
        "The whole screen changed on the server: use RefreshScreen and let the server describe the new state.",
    ),
    mainDemo = {
        Box(style = { size(width = fillHorizontally(), height = fixedVertically(36)) }) {
            SimpleText(id = "ut_try_target", text = "Hello from the server", typography = typographyTitleMedium())
        }
        FlowRow(style = wide, horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            Button(text = "Change text", buttonType = filledTonalButton(), events = { setText(EventTriggers.onClick(), "ut_try_target", "Changed by UpdateTiles") })
            Button(text = "Hide", buttonType = filledTonalButton(), events = { patch(EventTriggers.onClick(), hidden("ut_try_target")) })
            Button(text = "Show", buttonType = filledTonalButton(), events = { patch(EventTriggers.onClick(), shown("ut_try_target")) })
            Button(
                text = "Reset",
                buttonType = textButton(),
                events = { patch(EventTriggers.onClick(), FieldUpdate("ut_try_target", "text", "Hello from the server"), shown("ut_try_target")) }
            )
        }
    },
    replacesVariations = true,
    propertyGuide = updateTilesGuide(),
    useCases = listOf(saveNoteUseCase(), orderTrackerUseCase(), partialFailureUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "A tile can only be updated while it is on screen. If the id is not found, nothing changes and onFailure fires, so the chain that follows should not assume the update happened."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Prefer explicit values over toggles: set the button to enabled = false instead of flipping it. An explicit update gives the same result when it runs twice, and a toggle does not."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "All updates of one event are attempted, even if an earlier one fails. onSuccess fires only when every update was applied, and onFailure fires once at the end when at least one was not."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The style field is merged like the rest: updating one style property keeps the others. Only the fields you list change."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "A mapped template that throws, or an incomingTileUpdateData given an incomingData that is not a map, counts as a failed update and fires onFailure."
        ),
    ),
    related = listOf(
        eventRelation("AddTiles", "Insert tiles that do not exist yet"),
        eventRelation("RemoveTiles", "Take tiles out of a container"),
        eventRelation("ReplaceTiles", "Swap a container's whole child list"),
        eventRelation("EvaluateData", "Decide which update to run"),
        eventRelation("GetData", "Read the value before writing it elsewhere"),
        eventRelation("StartCountdownTimer", "Revert a state after a delay"),
        tileRelation("Button", "Takes enabled and loading"),
        tileRelation("TextField", "Takes text and enabled"),
    ),
)

private fun saveNoteUseCase() = ShowroomUseCase(
    title = "Save a note: a button that is only enabled when there is something to save",
    scenario = "Save starts disabled. Typing real text enables it and says there are unsaved changes, and clearing the field, or typing only spaces, disables it again. " +
        "Saving locks the field and the button for two seconds, which stands in for a request, so a second tap does nothing. After the save the button is disabled again until the next edit. Discard clears everything from any state.",
    code = """
        TextField(
            id = "note",
            label = "Note",
            events = {
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().isNotBlank(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSuccess(),
                            updates = {
                                update("save", inlineTileUpdateData("enabled" to true))
                                update("status", inlineTileUpdateData("text" to "Unsaved changes"))
                            }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onFailure(),
                            updates = {
                                update("save", inlineTileUpdateData("enabled" to false))
                                update("status", inlineTileUpdateData("text" to "Nothing to save"))
                            }
                        )
                    }
                )
            }
        )
        SimpleText(id = "status", text = "Nothing to save")
        Button(
            id = "save",
            text = "Save",
            enabled = false,
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("save", inlineTileUpdateData("loading" to true))
                        update("note", inlineTileUpdateData("enabled" to false))
                    },
                    events = {
                        StartCountdownTimer(
                            trigger = EventTriggers.onSuccess(),
                            timerData = seconds(initial = 2, step = 1),
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onTimeFinish(),
                                    updates = {
                                        update("save", inlineTileUpdateData("loading" to false))
                                        update("save", inlineTileUpdateData("enabled" to false))
                                        update("note", inlineTileUpdateData("enabled" to true))
                                        update("status", inlineTileUpdateData("text" to "Saved"))
                                    },
                                    events = { DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Note saved") }
                                )
                            }
                        )
                    }
                )
            }
        )
        Button(
            text = "Discard",
            buttonType = textButton(),
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("note", inlineTileUpdateData("value" to ""))
                        update("save", inlineTileUpdateData("enabled" to false))
                        update("status", inlineTileUpdateData("text" to "Nothing to save"))
                    }
                )
            }
        )
    """,
    demo = {
        TextField(
            id = "ut_a_note",
            label = "Note",
            supportingText = "Type something to enable Save",
            style = wide,
            events = {
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().isNotBlank(),
                    events = {
                        patch(EventTriggers.onSuccess(), FieldUpdate("ut_a_save", "enabled", true), FieldUpdate("ut_a_status", "text", "Unsaved changes"))
                        patch(EventTriggers.onFailure(), FieldUpdate("ut_a_save", "enabled", false), FieldUpdate("ut_a_status", "text", "Nothing to save"))
                    }
                )
            }
        )
        SimpleText(id = "ut_a_status", text = "Nothing to save", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
        FlowRow(style = wide, horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            Button(
                id = "ut_a_save",
                text = "Save",
                enabled = false,
                events = {
                    patch(
                        EventTriggers.onClick(),
                        FieldUpdate("ut_a_save", "loading", true),
                        FieldUpdate("ut_a_note", "enabled", false),
                        events = {
                            StartCountdownTimer(
                                trigger = EventTriggers.onSuccess(),
                                timerData = seconds(initial = 2, step = 1),
                                events = {
                                    patch(
                                        EventTriggers.onTimeFinish(),
                                        FieldUpdate("ut_a_save", "loading", false),
                                        FieldUpdate("ut_a_save", "enabled", false),
                                        FieldUpdate("ut_a_note", "enabled", true),
                                        FieldUpdate("ut_a_status", "text", "Saved"),
                                        events = { DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Note saved") }
                                    )
                                }
                            )
                        }
                    )
                }
            )
            Button(
                text = "Discard",
                buttonType = textButton(),
                events = {
                    patch(
                        EventTriggers.onClick(),
                        FieldUpdate("ut_a_note", "value", ""),
                        FieldUpdate("ut_a_save", "enabled", false),
                        FieldUpdate("ut_a_status", "text", "Nothing to save")
                    )
                }
            )
        }
    }
)

private fun orderTrackerUseCase() = ShowroomUseCase(
    title = "Order tracker: several tiles move together, in order",
    scenario = "A back-office panel advances an order through packed, shipped and delivered. Each button updates the status line, the progress bar and the next button in a single event, " +
        "so the panel never shows a half-updated state, and the steps can only be taken in order: Mark shipped stays disabled until the order is packed. Reset returns every tile to its first state from anywhere.",
    code = """
        SimpleText(id = "order_status", text = "Order #4821: placed")
        LinearProgressIndicator(id = "order_bar", progress = 0.25f)
        Button(
            id = "mark_packed",
            text = "Mark packed",
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("order_status", inlineTileUpdateData("text" to "Order #4821: packed"))
                        update("order_bar", inlineTileUpdateData("progress" to 0.5f))
                        update("mark_packed", inlineTileUpdateData("enabled" to false))
                        update("mark_shipped", inlineTileUpdateData("enabled" to true))
                    }
                )
            }
        )
        Button(
            id = "mark_shipped",
            text = "Mark shipped",
            enabled = false,
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("order_status", inlineTileUpdateData("text" to "Order #4821: shipped"))
                        update("order_bar", inlineTileUpdateData("progress" to 0.75f))
                        update("mark_shipped", inlineTileUpdateData("enabled" to false))
                        update("mark_delivered", inlineTileUpdateData("enabled" to true))
                    }
                )
            }
        )
        Button(
            id = "mark_delivered",
            text = "Mark delivered",
            enabled = false,
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("order_status", inlineTileUpdateData("text" to "Order #4821: delivered"))
                        update("order_bar", inlineTileUpdateData("progress" to 1f))
                        update("mark_delivered", inlineTileUpdateData("enabled" to false))
                    }
                )
            }
        )
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("order_status", inlineTileUpdateData("text" to "Order #4821: placed"))
                        update("order_bar", inlineTileUpdateData("progress" to 0.25f))
                        update("mark_packed", inlineTileUpdateData("enabled" to true))
                        update("mark_shipped", inlineTileUpdateData("enabled" to false))
                        update("mark_delivered", inlineTileUpdateData("enabled" to false))
                    }
                )
            }
        )
    """,
    demo = {
        SimpleText(id = "ut_b_status", text = ORDER_PLACED, typography = typographyTitleMedium())
        LinearProgressIndicator(id = "ut_b_bar", progress = 0.25f, style = wide)
        FlowRow(style = wide, horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            Button(
                id = "ut_b_packed",
                text = "Mark packed",
                events = {
                    patch(
                        EventTriggers.onClick(),
                        FieldUpdate("ut_b_status", "text", "Order #4821: packed"),
                        FieldUpdate("ut_b_bar", "progress", 0.5f),
                        FieldUpdate("ut_b_packed", "enabled", false),
                        FieldUpdate("ut_b_shipped", "enabled", true)
                    )
                }
            )
            Button(
                id = "ut_b_shipped",
                text = "Mark shipped",
                enabled = false,
                events = {
                    patch(
                        EventTriggers.onClick(),
                        FieldUpdate("ut_b_status", "text", "Order #4821: shipped"),
                        FieldUpdate("ut_b_bar", "progress", 0.75f),
                        FieldUpdate("ut_b_shipped", "enabled", false),
                        FieldUpdate("ut_b_delivered", "enabled", true)
                    )
                }
            )
            Button(
                id = "ut_b_delivered",
                text = "Mark delivered",
                enabled = false,
                events = {
                    patch(
                        EventTriggers.onClick(),
                        FieldUpdate("ut_b_status", "text", "Order #4821: delivered"),
                        FieldUpdate("ut_b_bar", "progress", 1f),
                        FieldUpdate("ut_b_delivered", "enabled", false)
                    )
                }
            )
            Button(
                text = "Reset",
                buttonType = textButton(),
                events = {
                    patch(
                        EventTriggers.onClick(),
                        FieldUpdate("ut_b_status", "text", ORDER_PLACED),
                        FieldUpdate("ut_b_bar", "progress", 0.25f),
                        FieldUpdate("ut_b_packed", "enabled", true),
                        FieldUpdate("ut_b_shipped", "enabled", false),
                        FieldUpdate("ut_b_delivered", "enabled", false)
                    )
                }
            )
        }
    }
)

private const val ORDER_PLACED = "Order #4821: placed"

private fun partialFailureUseCase() = ShowroomUseCase(
    title = "A section that may be missing: what onSuccess and onFailure tell you",
    scenario = "A dashboard patches two tiles, one of which was removed earlier. The first button patches a tile that exists, so onSuccess fires. The second patches that tile and one that is not on screen: " +
        "the existing tile is still updated, because every update is attempted, and onFailure fires once at the end. The result line shows which trigger ran.",
    code = """
        SimpleText(id = "tile_a", text = "Tile A: untouched")
        SimpleText(id = "result", text = "No update yet")
        Button(
            text = "Update A",
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("tile_a", inlineTileUpdateData("text" to "Tile A: updated"))
                    },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSuccess(),
                            updates = {
                                update("result", inlineTileUpdateData("text" to "onSuccess fired: every update applied"))
                            }
                        )
                    }
                )
            }
        )
        Button(
            text = "Update A and a missing tile",
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("tile_a", inlineTileUpdateData("text" to "Tile A: updated again"))
                        update("ghost", inlineTileUpdateData("text" to "never shown"))
                    },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onFailure(),
                            updates = {
                                update("result", inlineTileUpdateData("text" to "onFailure fired, and Tile A still changed"))
                            }
                        )
                    }
                )
            }
        )
    """,
    demo = {
        Column(style = wide, arrangement = arrangeVerticallySpacedBy(4)) {
            SimpleText(id = "ut_c_a", text = "Tile A: untouched", typography = typographyBodyLarge())
            SimpleText(id = "ut_c_result", text = "No update yet", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
        }
        FlowRow(style = wide, horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            Button(
                text = "Update A",
                buttonType = filledTonalButton(),
                events = {
                    UpdateTiles(
                        trigger = EventTriggers.onClick(),
                        updates = { update("ut_c_a", inlineTileUpdateData("text" to "Tile A: updated")) },
                        events = { setText(EventTriggers.onSuccess(), "ut_c_result", "onSuccess fired: every update applied") }
                    )
                }
            )
            Button(
                text = "Update A and a missing tile",
                buttonType = filledTonalButton(),
                events = {
                    UpdateTiles(
                        trigger = EventTriggers.onClick(),
                        updates = {
                            update("ut_c_a", inlineTileUpdateData("text" to "Tile A: updated again"))
                            update("ut_c_ghost", inlineTileUpdateData("text" to "never shown"))
                        },
                        events = { setText(EventTriggers.onFailure(), "ut_c_result", "onFailure fired, and Tile A still changed") }
                    )
                }
            )
            Button(
                text = "Reset",
                buttonType = textButton(),
                events = { patch(EventTriggers.onClick(), FieldUpdate("ut_c_a", "text", "Tile A: untouched"), FieldUpdate("ut_c_result", "text", "No update yet")) }
            )
        }
    }
)
