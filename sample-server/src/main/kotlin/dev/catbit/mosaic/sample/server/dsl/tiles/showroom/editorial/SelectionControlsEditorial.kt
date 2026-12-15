package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.data.tile
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.EvaluateData
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.data.GetDataReadingBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.isFalse
import dev.catbit.mosaic.server.builder.event.builders.data.isTrue
import dev.catbit.mosaic.server.builder.event.builders.data.and
import dev.catbit.mosaic.server.builder.event.builders.data.incomingData
import dev.catbit.mosaic.server.builder.event.builders.data.listContains
import dev.catbit.mosaic.server.builder.event.builders.data.not
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Checkbox
import dev.catbit.mosaic.server.builder.tile.builders.inputs.RadioButton
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Switch
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TriStateCheckbox
import dev.catbit.mosaic.server.builder.style.toggleableIndeterminate
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun selectionControlsEditorial() = mapOf(
    "Checkbox" to checkboxEditorial(),
    "Switch" to switchEditorial(),
    "TriStateCheckbox" to triStateEditorial(),
    "RadioButton" to radioEditorial(),
)

private fun EventSchemaBuilderScope.syncTriState(
    childId: String,
    childIds: List<String>,
    parentId: String,
    whenAll: List<FieldUpdate> = emptyList(),
    whenNone: List<FieldUpdate> = emptyList(),
    whenSome: List<FieldUpdate> = emptyList(),
) {
    val others = childIds.filter { it != childId }
    val allOthersChecked = if (others.size == 1) {
        incomingData().isTrue()
    } else {
        incomingData().listContains(true) and not(incomingData().listContains(false))
    }
    val noOtherChecked = if (others.size == 1) incomingData().isFalse() else not(incomingData().listContains(true))
    val readOthers: GetDataReadingBuilderScope.() -> Unit = {
        others.forEachIndexed { index, otherId ->
            reading(dataSource = tile(otherId, "v$index"), accessMode = singleAccessMode("v$index"))
        }
    }
    GetData(
        trigger = EventTriggers.onCheck(),
        readings = readOthers,
        events = {
            EvaluateData(
                trigger = EventTriggers.onSuccess(),
                expression = allOthersChecked,
                events = {
                    patch(EventTriggers.onSuccess(), FieldUpdate(parentId, "state", "on"), *whenAll.toTypedArray())
                    patch(EventTriggers.onFailure(), FieldUpdate(parentId, "state", "indeterminate"), *whenSome.toTypedArray())
                }
            )
        }
    )
    GetData(
        trigger = EventTriggers.onUncheck(),
        readings = readOthers,
        events = {
            EvaluateData(
                trigger = EventTriggers.onSuccess(),
                expression = noOtherChecked,
                events = {
                    patch(EventTriggers.onSuccess(), FieldUpdate(parentId, "state", "off"), *whenNone.toTypedArray())
                    patch(EventTriggers.onFailure(), FieldUpdate(parentId, "state", "indeterminate"), *whenSome.toTypedArray())
                }
            )
        }
    )
}

private const val CHECK_TRY_DEFAULT = "Nothing changed yet"

private fun checkboxEditorial() = ShowroomEditorial(
    summary = "The standard yes or no for a form: a box that is checked or not, with no label of its own.",
    overview = "Checkbox draws only the box. There is no label, so you pair it with a SimpleText or a RichText in a Row, and the pair is " +
        "what the user reads as one control. A tap flips `checked` in the client first, so the box responds instantly, and then fires " +
        "OnCheck or OnUncheck followed by OnCheckChanged. The holder exposes the current value under the tile's id, so GetData and " +
        "EvaluateData can read it from any other event without a trigger having delivered it.\n\n" +
        "Checkboxes become useful once they control something: a button that stays disabled until a confirmation is ticked, or an " +
        "option that only makes sense when another one is on. The point of both is the way back. A confirmation that has been used " +
        "has to be re-armed, and a dependent option that has been switched off has to be cleared so it cannot stay checked while it " +
        "is unavailable.",
    use = listOf(
        "A yes or no that is part of a form and is submitted with it, such as consent or an option.",
        "A confirmation the user must tick before a destructive or irreversible action.",
        "Independent options where any combination is valid.",
        "An option that depends on another one and must follow it.",
    ),
    avoid = listOf(
        "The setting takes effect at once, like an airplane mode: Switch says that better.",
        "Exactly one of several options: RadioButton or SingleChoiceSegmentedButtonRow.",
        "A parent that summarizes several children: TriStateCheckbox has the partial state.",
        "The control has no label next to it: it will not be understood.",
    ),
    mainDemo = {
        listOf("email" to "Email me weekly", "sms" to "Text me reminders", "push" to "Send push alerts").forEach { (id, label) ->
            Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                Checkbox(
                    id = "check_try_$id",
                    events = {
                        setText(EventTriggers.onCheck(), "check_try_status", "$label: on")
                        setText(EventTriggers.onUncheck(), "check_try_status", "$label: off")
                    }
                )
                SimpleText(text = label, typography = typographyBodyLarge())
            }
        }
        SimpleText(id = "check_try_status", text = CHECK_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("check_try_email", "checked", false),
                    FieldUpdate("check_try_sms", "checked", false),
                    FieldUpdate("check_try_push", "checked", false),
                    FieldUpdate("check_try_status", "text", CHECK_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Delete confirmation that re-arms itself",
            scenario = "A danger zone offers Delete account, disabled until the checkbox next to I understand this cannot be undone is ticked. " +
                "Unticking disables the button again. Pressing Delete writes the result, disables the button and locks the checkbox. A Restore " +
                "button then puts the checkbox, the button and the line back to the start, so the guard can be used again. At no point is " +
                "the destructive button enabled without a ticked box.",
            code = """
                Row(alignment = alignVerticallyToCenter()) {
                    Checkbox(
                        id = "danger_check",
                        events = {
                            UpdateTiles(trigger = EventTriggers.onCheck(), updates = { update("danger_delete", inlineTileUpdateData("enabled" to true)) })
                            UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { update("danger_delete", inlineTileUpdateData("enabled" to false)) })
                        }
                    )
                    SimpleText(text = "I understand this cannot be undone")
                }
                Button(
                    id = "danger_delete",
                    text = "Delete account",
                    enabled = false,
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("danger_delete", inlineTileUpdateData("enabled" to false))
                                update("danger_check", inlineTileUpdateData("enabled" to false))
                                update("danger_line", inlineTileUpdateData("text" to "Account deleted"))
                                update("danger_restore", inlineTileUpdateData("visibility" to "VISIBLE"))
                            }
                        )
                    }
                )
                SimpleText(id = "danger_line", text = "Nothing deleted")
                Button(id = "danger_restore", text = "Restore", visibility = gone(), events = { /* re-arms the checkbox, button and line */ })
            """,
            demo = {
                Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                    Checkbox(
                        id = "check_danger",
                        events = {
                            setTileField(EventTriggers.onCheck(), "check_danger_delete", "enabled", true)
                            setTileField(EventTriggers.onUncheck(), "check_danger_delete", "enabled", false)
                        }
                    )
                    SimpleText(text = "I understand this cannot be undone", typography = typographyBodyLarge())
                }
                Button(
                    id = "check_danger_delete",
                    text = "Delete account",
                    enabled = false,
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("check_danger_delete", "enabled", false),
                            FieldUpdate("check_danger", "enabled", false),
                            FieldUpdate("check_danger_line", "text", "Account deleted"),
                            shown("check_danger_restore")
                        )
                    }
                )
                SimpleText(id = "check_danger_line", text = "Nothing deleted", typography = typographyBodyLarge())
                Button(
                    id = "check_danger_restore",
                    text = "Restore",
                    buttonType = outlinedButton(),
                    visibility = gone(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("check_danger", "checked", false),
                            FieldUpdate("check_danger", "enabled", true),
                            FieldUpdate("check_danger_delete", "enabled", false),
                            FieldUpdate("check_danger_line", "text", "Nothing deleted"),
                            hidden("check_danger_restore")
                        )
                    }
                )
            }
        ),
        ShowroomUseCase(
            title = "Reading the checkbox inside its own event",
            scenario = "The line under the box is written by a GetData that reads the checkbox's own checked value from inside its OnCheckChanged. " +
                "The client updates the checkbox before its events run, so the line always shows the value the box has now: tick it and the line says true, " +
                "untick it and it says false, never the value from before the tap.",
            code = """
                Checkbox(
                    id = "own_state",
                    events = {
                        GetData(
                            trigger = EventTriggers.onCheckChanged(),
                            readings = { reading(dataSource = tile("own_state", "checked"), accessMode = singleAccessMode("checked")) },
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onSuccess(),
                                    updates = { update("own_state_line", mappedIncomingTileUpdateData("text" to "Read inside the event: <||>")) }
                                )
                            }
                        )
                    }
                )
                SimpleText(id = "own_state_line", text = "Tap the box")
            """,
            demo = {
                Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                    Checkbox(
                        id = "check_own_state",
                        events = {
                            GetData(
                                trigger = EventTriggers.onCheckChanged(),
                                readings = { reading(dataSource = tile("check_own_state", "checked"), accessMode = singleAccessMode("checked")) },
                                events = { setTextFromIncoming(EventTriggers.onSuccess(), "check_own_state_line", "Read inside the event: <||>") }
                            )
                        }
                    )
                    SimpleText(text = "Tap the box", typography = typographyBodyLarge())
                }
                SimpleText(id = "check_own_state_line", text = "Nothing read yet", typography = typographyBodyMedium())
            }
        ),
        ShowroomUseCase(
            title = "Sign-in options where one depends on the other",
            scenario = "Remember me is the master option, and Stay signed in for 30 days only makes sense with it. Ticking the master enables the " +
                "dependent box. Unticking it clears the dependent box and disables it in the same event, so a dependent option can never " +
                "stay checked while its master is off. The status line says which combination is active, and Reset returns all three " +
                "to their start.",
            code = """
                Checkbox(
                    id = "remember",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onCheck(),
                            updates = {
                                update("stay", inlineTileUpdateData("enabled" to true))
                                update("signin_line", inlineTileUpdateData("text" to "This device will remember you"))
                            }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onUncheck(),
                            updates = {
                                update("stay", inlineTileUpdateData("checked" to false, "enabled" to false))
                                update("signin_line", inlineTileUpdateData("text" to "You will sign in every time"))
                            }
                        )
                    }
                )
                Checkbox(
                    id = "stay",
                    enabled = false,
                    events = {
                        UpdateTiles(trigger = EventTriggers.onCheck(), updates = { update("signin_line", inlineTileUpdateData("text" to "Signed in for 30 days")) })
                        UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { update("signin_line", inlineTileUpdateData("text" to "This device will remember you")) })
                    }
                )
                SimpleText(id = "signin_line", text = "You will sign in every time")
            """,
            demo = {
                Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                    Checkbox(
                        id = "check_remember",
                        events = {
                            patch(
                                EventTriggers.onCheck(),
                                FieldUpdate("check_stay", "enabled", true),
                                FieldUpdate("check_signin_line", "text", "This device will remember you")
                            )
                            patch(
                                EventTriggers.onUncheck(),
                                FieldUpdate("check_stay", "checked", false),
                                FieldUpdate("check_stay", "enabled", false),
                                FieldUpdate("check_signin_line", "text", "You will sign in every time")
                            )
                        }
                    )
                    SimpleText(text = "Remember me", typography = typographyBodyLarge())
                }
                Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                    Checkbox(
                        id = "check_stay",
                        enabled = false,
                        events = {
                            setText(EventTriggers.onCheck(), "check_signin_line", "Signed in for 30 days")
                            setText(EventTriggers.onUncheck(), "check_signin_line", "This device will remember you")
                        }
                    )
                    SimpleText(text = "Stay signed in for 30 days", typography = typographyBodyLarge())
                }
                SimpleText(id = "check_signin_line", text = "You will sign in every time", typography = typographyBodyLarge())
                Button(
                    text = "Reset",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("check_remember", "checked", false),
                            FieldUpdate("check_stay", "checked", false),
                            FieldUpdate("check_stay", "enabled", false),
                            FieldUpdate("check_signin_line", "text", "You will sign in every time")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("Switch", "An option that takes effect at once"),
        tileRelation("TriStateCheckbox", "A parent for several checkboxes"),
        tileRelation("RadioButton", "Exactly one of several"),
        tileRelation("RichText", "A label with links, next to the box"),
        eventRelation("UpdateTiles", "Set `checked` and `enabled` from an event"),
        eventRelation("GetData", "Read a checkbox from any other event"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "A tap flips `checked` in the client first. OnCheck or OnUncheck then fire, followed by OnCheckChanged. The holder exposes " +
                "`checked` under the tile's id, so GetData and EvaluateData can read it with the Tile data source."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "No label is drawn. Put a SimpleText or RichText next to the box in a Row, and keep the pair together, or the box is unreadable."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "When you disable a dependent option, clear it in the same UpdateTiles. A box that is checked but disabled looks like a decision " +
                "the user cannot change."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`colors` takes `checkboxColors(...)`: checkmark, box, border and disabled colors per state. Each color you set replaces the " +
                "matching default, and the rest keep theirs."
        ),
    ),
)

private const val SWITCH_TRY_DEFAULT = "No switch changed yet"

private fun switchEditorial() = ShowroomEditorial(
    summary = "An on and off setting that takes effect immediately, drawn as a track with a thumb that can carry an icon.",
    overview = "A switch is the control for settings that apply the moment they are flipped, with no Save step: notifications, airplane mode, " +
        "auto-save. Its meaning is a state, not a value to submit, and that is what separates it from a checkbox. Like the checkbox it draws " +
        "no label, so it sits in a Row with text, and a tap flips `checked` in the client first and then fires OnCheck, OnUncheck and " +
        "OnCheckChanged.\n\n" +
        "Because the effect is immediate, a switch should say what happened. The two patterns that make a switch trustworthy are " +
        "showing that the change is being saved, by disabling the switch until the work is done, and making a master switch drive its " +
        "dependents in both directions. Both are events on the same triggers, and both must end in a state the user can read.",
    use = listOf(
        "A setting that takes effect immediately, without a Save button.",
        "A feature the user turns on and off, such as notifications or location.",
        "A master switch that controls several others.",
        "A control whose thumb can carry an icon to reinforce its state, using `thumbIcon`.",
    ),
    avoid = listOf(
        "The value is submitted later with a form: Checkbox is the convention there.",
        "The user picks one of several options: RadioButton or a segmented row.",
        "The control starts an action: Button.",
        "There is no label next to it: the switch alone says nothing.",
    ),
    mainDemo = {
        listOf("wifi" to "Wi-Fi", "bluetooth" to "Bluetooth").forEach { (id, label) ->
            FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                Switch(
                    id = "switch_try_$id",
                    checked = id == "wifi",
                    thumbIcon = icon("check"),
                    events = {
                        setText(EventTriggers.onCheck(), "switch_try_status", "$label is on")
                        setText(EventTriggers.onUncheck(), "switch_try_status", "$label is off")
                    }
                )
                SimpleText(text = label, typography = typographyBodyLarge())
            }
        }
        SimpleText(id = "switch_try_status", text = SWITCH_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("switch_try_wifi", "checked", true),
                    FieldUpdate("switch_try_bluetooth", "checked", false),
                    FieldUpdate("switch_try_status", "text", SWITCH_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Setting that saves itself and tells you when it is done",
            scenario = "Turning on Auto-save disables the switch and writes Saving, so a second flip cannot cross the first. A countdown stands " +
                "in for the request, and when it ends the switch is enabled again and the line says Saved. The same two events run for " +
                "turning it off, with their own text, so the switch is never changeable while a change is still being saved. Swap the " +
                "countdown for a SendNetworkRequest and write the failure on its onFailure trigger, restoring `checked`, in production.",
            code = """
                Switch(
                    id = "autosave",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onCheck(),
                            updates = {
                                update("autosave", inlineTileUpdateData("enabled" to false))
                                update("autosave_line", inlineTileUpdateData("text" to "Saving..."))
                            },
                            events = {
                                StartCountdownTimer(
                                    trigger = EventTriggers.onSuccess(),
                                    timerData = seconds(initial = 2, step = 1),
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onTimeFinish(),
                                            updates = {
                                                update("autosave", inlineTileUpdateData("enabled" to true))
                                                update("autosave_line", inlineTileUpdateData("text" to "Auto-save is on"))
                                            }
                                        )
                                    }
                                )
                            }
                        )
                        // OnUncheck repeats the chain with its own text
                    }
                )
                SimpleText(id = "autosave_line", text = "Auto-save is off")
            """,
            demo = {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                    Switch(
                        id = "switch_autosave",
                        events = {
                            listOf(EventTriggers.onCheck() to "on", EventTriggers.onUncheck() to "off").forEach { (trigger, word) ->
                                patch(
                                    trigger,
                                    FieldUpdate("switch_autosave", "enabled", false),
                                    FieldUpdate("switch_autosave_line", "text", "Saving..."),
                                    events = {
                                        afterSeconds(EventTriggers.onSuccess(), 2) {
                                            patch(
                                                EventTriggers.onTimeFinish(),
                                                FieldUpdate("switch_autosave", "enabled", true),
                                                FieldUpdate("switch_autosave_line", "text", "Auto-save is $word")
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    )
                    SimpleText(text = "Auto-save", typography = typographyBodyLarge())
                }
                SimpleText(id = "switch_autosave_line", text = "Auto-save is off", typography = typographyBodyLarge())
            }
        ),
        ShowroomUseCase(
            title = "Airplane mode that drives the radios both ways",
            scenario = "Wi-Fi and Bluetooth start on. Airplane mode turns both off and disables them, and says so. Turning it off enables them " +
                "again, leaving them off for the user to choose, which is what a real device does. Each radio writes its own line when " +
                "it is switched by hand. A Reset button returns all three to the start, so the combination Airplane on and a radio on " +
                "can never be reached.",
            code = """
                Switch(
                    id = "airplane",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onCheck(),
                            updates = {
                                update("radio_wifi", inlineTileUpdateData("checked" to false, "enabled" to false))
                                update("radio_bt", inlineTileUpdateData("checked" to false, "enabled" to false))
                                update("radio_line", inlineTileUpdateData("text" to "Airplane mode: radios are off"))
                            }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onUncheck(),
                            updates = {
                                update("radio_wifi", inlineTileUpdateData("enabled" to true))
                                update("radio_bt", inlineTileUpdateData("enabled" to true))
                                update("radio_line", inlineTileUpdateData("text" to "Radios are available"))
                            }
                        )
                    }
                )
                Switch(id = "radio_wifi", checked = true)
                Switch(id = "radio_bt", checked = true)
                SimpleText(id = "radio_line", text = "Radios are available")
            """,
            demo = {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                    Switch(
                        id = "switch_airplane",
                        thumbIcon = icon("flight"),
                        events = {
                            patch(
                                EventTriggers.onCheck(),
                                FieldUpdate("switch_radio_wifi", "checked", false),
                                FieldUpdate("switch_radio_wifi", "enabled", false),
                                FieldUpdate("switch_radio_bt", "checked", false),
                                FieldUpdate("switch_radio_bt", "enabled", false),
                                FieldUpdate("switch_radio_line", "text", "Airplane mode: radios are off")
                            )
                            patch(
                                EventTriggers.onUncheck(),
                                FieldUpdate("switch_radio_wifi", "enabled", true),
                                FieldUpdate("switch_radio_bt", "enabled", true),
                                FieldUpdate("switch_radio_line", "text", "Radios are available")
                            )
                        }
                    )
                    SimpleText(text = "Airplane mode", typography = typographyBodyLarge())
                }
                listOf("wifi" to "Wi-Fi", "bt" to "Bluetooth").forEach { (id, label) ->
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        Switch(
                            id = "switch_radio_$id",
                            checked = true,
                            events = {
                                setText(EventTriggers.onCheck(), "switch_radio_line", "$label is on")
                                setText(EventTriggers.onUncheck(), "switch_radio_line", "$label is off")
                            }
                        )
                        SimpleText(text = label, typography = typographyBodyLarge())
                    }
                }
                SimpleText(id = "switch_radio_line", text = "Radios are available", typography = typographyBodyLarge())
                Button(
                    text = "Reset",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("switch_airplane", "checked", false),
                            FieldUpdate("switch_radio_wifi", "checked", true),
                            FieldUpdate("switch_radio_wifi", "enabled", true),
                            FieldUpdate("switch_radio_bt", "checked", true),
                            FieldUpdate("switch_radio_bt", "enabled", true),
                            FieldUpdate("switch_radio_line", "text", "Radios are available")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("Checkbox", "A value that is submitted with a form"),
        tileRelation("ToggleButton", "A toggle with a label in the button"),
        tileRelation("IconToggleButton", "An icon with two states"),
        tileRelation("ListItem", "A row that holds a switch as its trailing control"),
        eventRelation("UpdateTiles", "Set `checked` and `enabled` from an event"),
        eventRelation("StartCountdownTimer", "Stand in for a request that takes time"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "A tap flips `checked` in the client first, then fires OnCheck or OnUncheck, then OnCheckChanged. The holder exposes `checked` " +
                "under the tile's id for GetData and EvaluateData."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "A switch applies its change at once, so show that the change landed. Disabling it while the work runs, and enabling it from " +
                "the end of the chain, is the cheapest way to prevent two overlapping changes."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`thumbIcon` draws one icon inside the thumb in both states. The thumb is sized for a small icon, so use a simple glyph, and " +
                "leave it `null` for a plain thumb."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "A master switch must settle its dependents in both directions. Turning it on changes them, and turning it off must restore " +
                "their availability, or they stay disabled for good."
        ),
    ),
)

private fun triStateEditorial() = ShowroomEditorial(
    summary = "A checkbox with a third, partial state: the parent of a group whose children are partly checked.",
    overview = "TriStateCheckbox draws one of three states from `state`: on with a check mark, off with an empty box, or indeterminate with a " +
        "dash. It is the Select all of a list, and the dash is what tells the user that some of the items below are chosen and some are " +
        "not. A tap advances the state in the client without a round trip: off or indeterminate becomes on, and on becomes off. OnCheck, " +
        "OnUncheck and OnCheckChanged then fire.\n\n" +
        "The control only draws and reports a state. The rule that ties it to its children is yours, and it runs in both directions. " +
        "Tapping the parent sets every child, which is an UpdateTiles on OnCheck and OnUncheck. Tapping a child must recompute the " +
        "parent: the child's own OnCheck or OnUncheck says what it just became, a GetData reads the other children's `checked` values " +
        "through the Tile data source, and EvaluateData decides between all, none and some. That second half is the part people " +
        "forget, and without it the parent lies.",
    use = listOf(
        "Select all above a list of checkboxes or rows.",
        "A group of options where the parent should show that some are on.",
        "A bulk action that is enabled only when something is selected.",
        "Permissions or features grouped under a category.",
    ),
    avoid = listOf(
        "There is only one box: Checkbox.",
        "The children are not checkboxes: the parent has nothing to summarize.",
        "The choice is exclusive: RadioButton.",
        "The partial state would never be reached: a plain Checkbox is clearer.",
    ),
    mainDemo = {
        Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
            TriStateCheckbox(
                id = "tri_try_all",
                state = toggleableIndeterminate(),
                events = {
                    patch(
                        EventTriggers.onCheck(),
                        FieldUpdate("tri_try_email", "checked", true),
                        FieldUpdate("tri_try_push", "checked", true),
                        FieldUpdate("tri_try_status", "text", "Everything is on")
                    )
                    patch(
                        EventTriggers.onUncheck(),
                        FieldUpdate("tri_try_email", "checked", false),
                        FieldUpdate("tri_try_push", "checked", false),
                        FieldUpdate("tri_try_status", "text", "Everything is off")
                    )
                }
            )
            SimpleText(text = "All notifications", typography = typographyBodyLarge())
        }
        listOf("email" to "Email", "push" to "Push").forEach { (id, label) ->
            Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                Checkbox(
                    id = "tri_try_$id",
                    checked = id == "email",
                    events = {
                        syncTriState(
                            childId = "tri_try_$id",
                            childIds = listOf("tri_try_email", "tri_try_push"),
                            parentId = "tri_try_all",
                            whenAll = listOf(FieldUpdate("tri_try_status", "text", "Everything is on")),
                            whenNone = listOf(FieldUpdate("tri_try_status", "text", "Everything is off")),
                            whenSome = listOf(FieldUpdate("tri_try_status", "text", "Only some are on"))
                        )
                    }
                )
                SimpleText(text = label, typography = typographyBodyLarge())
            }
        }
        SimpleText(id = "tri_try_status", text = "Only some are on", typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("tri_try_email", "checked", true),
                    FieldUpdate("tri_try_push", "checked", false),
                    FieldUpdate("tri_try_all", "state", "indeterminate"),
                    FieldUpdate("tri_try_status", "text", "Only some are on")
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Select all that stays truthful in both directions",
            scenario = "The parent starts indeterminate because Email is on and Push is off. Tapping the parent sets both children to the " +
                "same value. Tapping a child reads the other children with GetData and decides with EvaluateData: the tapped child's own new value " +
                "is known from the trigger that fired, OnCheck or OnUncheck, so the parent is on when every other child is on too, off when " +
                "none of the others is, and the dash otherwise. The parent is therefore always a summary of what is really checked, in any order.",
            code = """
                TriStateCheckbox(
                    id = "all",
                    state = toggleableIndeterminate(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onCheck(),
                            updates = {
                                update("email", inlineTileUpdateData("checked" to true))
                                update("push", inlineTileUpdateData("checked" to true))
                            }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onUncheck(),
                            updates = {
                                update("email", inlineTileUpdateData("checked" to false))
                                update("push", inlineTileUpdateData("checked" to false))
                            }
                        )
                    }
                )
                Checkbox(id = "email", checked = true, events = { syncParent(other = "push") })
                Checkbox(id = "push", checked = false, events = { syncParent(other = "email") })

                fun EventSchemaBuilderScope.syncParent(other: String) {
                    GetData(
                        trigger = EventTriggers.onCheck(),
                        readings = { reading(dataSource = tile(other, "other"), accessMode = singleAccessMode("other")) },
                        events = {
                            EvaluateData(
                                trigger = EventTriggers.onSuccess(),
                                expression = incomingData().isTrue(),
                                events = {
                                    UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("all", inlineTileUpdateData("state" to "on")) })
                                    UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("all", inlineTileUpdateData("state" to "indeterminate")) })
                                }
                            )
                        }
                    )
                    // OnUncheck is the mirror: read the other child, and when it is false too the parent is "off"
                }
            """,
            demo = {
                Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                    TriStateCheckbox(
                        id = "tri_all",
                        state = toggleableIndeterminate(),
                        events = {
                            patch(
                                EventTriggers.onCheck(),
                                FieldUpdate("tri_email", "checked", true),
                                FieldUpdate("tri_push", "checked", true)
                            )
                            patch(
                                EventTriggers.onUncheck(),
                                FieldUpdate("tri_email", "checked", false),
                                FieldUpdate("tri_push", "checked", false)
                            )
                        }
                    )
                    SimpleText(text = "Select all", typography = typographyBodyLarge())
                }
                listOf("email" to "Email", "push" to "Push").forEach { (id, label) ->
                    Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                        Checkbox(
                            id = "tri_$id",
                            checked = id == "email",
                            events = {
                                syncTriState("tri_$id", listOf("tri_email", "tri_push"), "tri_all")
                            }
                        )
                        SimpleText(text = label, typography = typographyBodyLarge())
                    }
                }
                Button(
                    text = "Reset",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("tri_email", "checked", true),
                            FieldUpdate("tri_push", "checked", false),
                            FieldUpdate("tri_all", "state", "indeterminate")
                        )
                    }
                )
            }
        ),
        ShowroomUseCase(
            title = "Bulk delete that is only enabled when something is selected",
            scenario = "A list of three files has a Select all parent and a Delete selected button that starts disabled. The same recomputation " +
                "that sets the parent also sets the button: enabled when all or some files are checked, disabled when none is. Delete " +
                "selected hides the whole list, shows an Undo button and disables itself; Undo restores the list with nothing selected, " +
                "the parent off and the button disabled again, so the screen can be run any number of times from a known state.",
            code = """
                // the parent and the children follow the previous example,
                // and syncParent also patches the button for each outcome:
                //   all or some selected  -> update("bulk_delete", inlineTileUpdateData("enabled" to true))
                //   none selected         -> update("bulk_delete", inlineTileUpdateData("enabled" to false))
                Button(
                    id = "bulk_delete",
                    text = "Delete selected",
                    enabled = false,
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("files", inlineTileUpdateData("visibility" to "GONE"))
                                update("bulk_delete", inlineTileUpdateData("enabled" to false))
                                update("bulk_undo", inlineTileUpdateData("visibility" to "VISIBLE"))
                            }
                        )
                    }
                )
            """,
            demo = {
                val files = listOf("tri_f1" to "report.pdf", "tri_f2" to "photo.png", "tri_f3" to "notes.txt")
                val fileIds = files.map { it.first }
                val enable = listOf(FieldUpdate("tri_bulk_delete", "enabled", true))
                val disable = listOf(FieldUpdate("tri_bulk_delete", "enabled", false))
                Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                    TriStateCheckbox(
                        id = "tri_bulk_all",
                        events = {
                            patch(
                                EventTriggers.onCheck(),
                                *fileIds.map { FieldUpdate(it, "checked", true) }.toTypedArray(),
                                *enable.toTypedArray()
                            )
                            patch(
                                EventTriggers.onUncheck(),
                                *fileIds.map { FieldUpdate(it, "checked", false) }.toTypedArray(),
                                *disable.toTypedArray()
                            )
                        }
                    )
                    SimpleText(text = "Select all", typography = typographyBodyLarge())
                }
                Column(id = "tri_files", arrangement = arrangeVerticallySpacedBy(4)) {
                    files.forEach { (id, name) ->
                        Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                            Checkbox(
                                id = id,
                                events = {
                                    syncTriState(
                                        childId = id,
                                        childIds = fileIds,
                                        parentId = "tri_bulk_all",
                                        whenAll = enable,
                                        whenNone = disable,
                                        whenSome = enable
                                    )
                                }
                            )
                            SimpleText(text = name, typography = typographyBodyLarge())
                        }
                    }
                }
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        id = "tri_bulk_delete",
                        text = "Delete selected",
                        enabled = false,
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                hidden("tri_files"),
                                hidden("tri_bulk_all"),
                                FieldUpdate("tri_bulk_delete", "enabled", false),
                                shown("tri_bulk_undo")
                            )
                        }
                    )
                    Button(
                        id = "tri_bulk_undo",
                        text = "Undo",
                        buttonType = outlinedButton(),
                        visibility = gone(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                shown("tri_files"),
                                shown("tri_bulk_all"),
                                FieldUpdate("tri_bulk_all", "state", "off"),
                                *fileIds.map { FieldUpdate(it, "checked", false) }.toTypedArray(),
                                hidden("tri_bulk_undo")
                            )
                        }
                    )
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("Checkbox", "The children of the parent"),
        tileRelation("Switch", "An on and off with immediate effect"),
        tileRelation("RadioButton", "Exactly one of several"),
        tileRelation("ListItem", "A row that can hold a checkbox"),
        eventRelation("GetData", "Read the children through the Tile data source"),
        eventRelation("EvaluateData", "Decide between all, none and some"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "A tap advances the state in the client: off or indeterminate becomes on, and on becomes off. The parent never returns to " +
                "indeterminate by tapping, so the dash is always written by an event that looked at the children."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Do not stop at the parent's own OnCheck and OnUncheck. Without a recomputation on the children's OnCheck and OnUncheck the parent " +
                "stays on after a child is unchecked."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The holder exposes the state by the tile's id as the text on, off or indeterminate, and `state` is patched with the same words."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Recomputing the parent from OnCheckChanged by reading every child works: the tapped child is already updated when its events run. " +
                "Keep the read cheap, because it runs on every tap of every child."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`enabled = null` keeps the Compose default (enabled), and `false` makes the control ignore taps and fire nothing."
        ),
    ),
)

private const val RADIO_TRY_DEFAULT = "Standard is selected"

private fun radioEditorial() = ShowroomEditorial(
    summary = "One choice from a group, where choosing a radio button clears the others without any event from the server.",
    overview = "RadioButton is the classic exclusive choice. You give related buttons the same `groupId`, and a tap on one broadcasts a group " +
        "event that every button with that id reacts to, flipping its own `selected`. The others clear themselves on the client, with no " +
        "round trip and no UpdateTiles, and the buttons do not need to be siblings or even in the same container: only the group id matters. " +
        "OnSelect fires on the button that became selected, and on that one only.\n\n" +
        "That also defines what the server has to do. Reacting to a choice is one event per button on OnSelect. Reading the current " +
        "choice is a GetData of each button's `selected`. And resetting is a patch of `selected` on every button of the group, " +
        "because patching only the button you want leaves the others as they were.",
    use = listOf(
        "Exactly one of a few options that should all be visible, such as a shipping method or a plan.",
        "A choice that is part of a form and is confirmed later.",
        "Options laid out in different containers, such as cards, that still form one group.",
        "A default that must be selected from the start and restored by a reset.",
    ),
    avoid = listOf(
        "The options are not exclusive: Checkbox.",
        "The choice is a compact view switcher: SingleChoiceSegmentedButtonRow.",
        "There are many options: a DropdownList keeps the screen short.",
        "The control has no label next to it: nobody can tell what it chooses.",
    ),
    mainDemo = {
        listOf("standard" to "Standard (3 days)", "express" to "Express (1 day)", "pickup" to "Pickup (free)").forEach { (id, label) ->
            Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                RadioButton(
                    id = "radio_try_$id",
                    groupId = "radio_try_group",
                    selected = id == "standard",
                    events = { setText(EventTriggers.onSelect(), "radio_try_status", "$label is selected") }
                )
                SimpleText(text = label, typography = typographyBodyLarge())
            }
        }
        SimpleText(id = "radio_try_status", text = RADIO_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("radio_try_standard", "selected", true),
                    FieldUpdate("radio_try_express", "selected", false),
                    FieldUpdate("radio_try_pickup", "selected", false),
                    FieldUpdate("radio_try_status", "text", RADIO_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Shipping method that updates the total and locks after ordering",
            scenario = "Each shipping method writes its own price into the total line when it is selected. Place order disables itself and " +
                "every radio button, so the choice cannot change after the order is placed, and writes the final line. New order patches the " +
                "whole group back, with the first option selected and the others cleared, enables everything and restores the total, so the " +
                "flow can be run again from the same defaults.",
            code = """
                RadioButton(
                    id = "ship_standard",
                    groupId = "shipping",
                    selected = true,
                    events = { UpdateTiles(trigger = EventTriggers.onSelect(), updates = { update("ship_total", inlineTileUpdateData("text" to "Total: 54.90")) }) }
                )
                RadioButton(
                    id = "ship_express",
                    groupId = "shipping",
                    events = { UpdateTiles(trigger = EventTriggers.onSelect(), updates = { update("ship_total", inlineTileUpdateData("text" to "Total: 64.90")) }) }
                )
                RadioButton(
                    id = "ship_pickup",
                    groupId = "shipping",
                    events = { UpdateTiles(trigger = EventTriggers.onSelect(), updates = { update("ship_total", inlineTileUpdateData("text" to "Total: 49.90")) }) }
                )
                SimpleText(id = "ship_total", text = "Total: 54.90")
                Button(
                    id = "ship_order",
                    text = "Place order",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("ship_order", inlineTileUpdateData("enabled" to false))
                                update("ship_standard", inlineTileUpdateData("enabled" to false))
                                update("ship_express", inlineTileUpdateData("enabled" to false))
                                update("ship_pickup", inlineTileUpdateData("enabled" to false))
                                update("ship_total", inlineTileUpdateData("text" to "Order placed"))
                            }
                        )
                    }
                )
            """,
            demo = {
                val methods = listOf(
                    Triple("standard", "Standard (3 days)", "54.90"),
                    Triple("express", "Express (1 day)", "64.90"),
                    Triple("pickup", "Pickup (free)", "49.90")
                )
                methods.forEach { (id, label, total) ->
                    Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                        RadioButton(
                            id = "radio_ship_$id",
                            groupId = "radio_shipping",
                            selected = id == "standard",
                            events = { setText(EventTriggers.onSelect(), "radio_ship_total", "Total: $total") }
                        )
                        SimpleText(text = label, typography = typographyBodyLarge())
                    }
                }
                SimpleText(id = "radio_ship_total", text = "Total: 54.90", typography = typographyBodyLarge())
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        id = "radio_ship_order",
                        text = "Place order",
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("radio_ship_order", "enabled", false),
                                *methods.map { FieldUpdate("radio_ship_${it.first}", "enabled", false) }.toTypedArray(),
                                FieldUpdate("radio_ship_total", "text", "Order placed")
                            )
                        }
                    )
                    Button(
                        text = "New order",
                        buttonType = outlinedButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("radio_ship_order", "enabled", true),
                                *methods.flatMap {
                                    listOf(
                                        FieldUpdate("radio_ship_${it.first}", "enabled", true),
                                        FieldUpdate("radio_ship_${it.first}", "selected", it.first == "standard")
                                    )
                                }.toTypedArray(),
                                FieldUpdate("radio_ship_total", "text", "Total: 54.90")
                            )
                        }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Plan cards that form one group across containers",
            scenario = "Each plan sits in its own Column with a title and a description, and the radio buttons live in different containers. Because " +
                "mutual exclusion depends only on `groupId`, choosing a plan clears the other two with no event at all. OnSelect writes the " +
                "chosen plan and a Back to Free button restores the default by patching all three, which a group needs, since patching " +
                "only the Free radio would leave the previous plan selected.",
            code = """
                Column {
                    RadioButton(id = "plan_free", groupId = "plan", selected = true, events = { /* writes Free */ })
                    SimpleText(text = "Free: 1 project")
                }
                Column {
                    RadioButton(id = "plan_pro", groupId = "plan", events = { /* writes Pro */ })
                    SimpleText(text = "Pro: unlimited projects")
                }
                Column {
                    RadioButton(id = "plan_team", groupId = "plan", events = { /* writes Team */ })
                    SimpleText(text = "Team: shared workspace")
                }
                Button(
                    text = "Back to Free",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("plan_free", inlineTileUpdateData("selected" to true))
                                update("plan_pro", inlineTileUpdateData("selected" to false))
                                update("plan_team", inlineTileUpdateData("selected" to false))
                                update("plan_line", inlineTileUpdateData("text" to "Plan: Free"))
                            }
                        )
                    }
                )
            """,
            demo = {
                val plans = listOf(
                    Triple("free", "Free", "1 project"),
                    Triple("pro", "Pro", "unlimited projects"),
                    Triple("team", "Team", "a shared workspace")
                )
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    plans.forEach { (id, name, perk) ->
                        Column(arrangement = arrangeVerticallySpacedBy(4)) {
                            RadioButton(
                                id = "radio_plan_$id",
                                groupId = "radio_plan",
                                selected = id == "free",
                                events = { setText(EventTriggers.onSelect(), "radio_plan_line", "Plan: $name") }
                            )
                            SimpleText(text = name, typography = typographyBodyLarge())
                            SimpleText(text = perk, typography = typographyBodyLarge())
                        }
                    }
                }
                SimpleText(id = "radio_plan_line", text = "Plan: Free", typography = typographyBodyLarge())
                Button(
                    text = "Back to Free",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            *plans.map { FieldUpdate("radio_plan_${it.first}", "selected", it.first == "free") }.toTypedArray(),
                            FieldUpdate("radio_plan_line", "text", "Plan: Free")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("SingleChoiceSegmentedButtonRow", "A compact exclusive choice"),
        tileRelation("DropdownList", "Many options in little space"),
        tileRelation("Checkbox", "Independent options"),
        tileRelation("Card", "A container for an option with more to say"),
        eventRelation("UpdateTiles", "Reset a whole group by patching every button"),
        eventRelation("GetData", "Read which button is selected"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "Exclusion is handled entirely on the client: a tap broadcasts a group event, and every button with the same `groupId` flips " +
                "its own `selected`. The buttons do not need to be siblings."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "OnSelect fires only on the button that became selected. Tapping a button that is already selected fires nothing, and the " +
                "buttons that lose the selection fire nothing either, so a handler cannot tell what was deselected."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "To reset a group, patch `selected` on every button, true on the default and false on the rest. Patching only the default " +
                "leaves the others as they were."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`groupId` is required. Two groups on one screen need two different ids, or choosing in one clears the other."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`colors` takes `radioButtonColors(...)` for the selected, unselected and disabled colors, and the holder exposes `selected` " +
                "by the tile's id for GetData and EvaluateData."
        ),
    ),
)
