package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSchemaDoc
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ButtonGroup
import dev.catbit.mosaic.server.builder.tile.builders.buttons.FloatingActionButtonMenu
import dev.catbit.mosaic.server.builder.tile.builders.buttons.MultiChoiceSegmentedButtonRow
import dev.catbit.mosaic.server.builder.tile.builders.buttons.SingleChoiceSegmentedButtonRow
import dev.catbit.mosaic.server.builder.tile.builders.buttons.SplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.elevatedSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.tonalSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge

internal fun buttonGroupsEditorial() = mapOf(
    "ButtonGroup" to buttonGroupEditorial(),
    "SingleChoiceSegmentedButtonRow" to singleChoiceEditorial(),
    "MultiChoiceSegmentedButtonRow" to multiChoiceEditorial(),
    "SplitButton" to splitButtonEditorial(),
    "FloatingActionButtonMenu" to fabMenuEditorial(),
)

private const val GROUP_TRY_DEFAULT = "Tap an item"

private fun buttonGroupEditorial() = ShowroomEditorial(
    summary = "A row of related buttons that behaves as one control, where the pressed item grows and the rest make room, with an overflow menu for what does not fit.",
    overview = "ButtonGroup is the Material 3 Expressive answer to a toolbar: several buttons that belong together, drawn as a unit, with " +
        "motion that ties them to each other. When one is pressed it grows by `expandedRatio` and its neighbours shrink to compensate, and " +
        "when the items no longer fit the width the last ones move into an overflow menu behind a more button. Nothing in the screen " +
        "needs to know about the overflow: it is decided by the available width at runtime.\n\n" +
        "Each item is declared with an id. `clickableItem` fires OnButtonGroupItemClick with that id, and `toggleableItem` keeps an " +
        "on and off state in the client and fires OnCheck, OnUncheck and OnCheckChanged with the id as incoming data. One tile, one event " +
        "block, many items: you wire the whole toolbar in a single place and tell the items apart by their id, with EvaluateData when " +
        "a shared trigger such as OnCheck needs a different reaction per item.",
    schemas = listOf(
        ShowroomSchemaDoc(
            name = "ButtonGroupItem",
            description = "One entry of `items`, declared with `clickableItem` or `toggleableItem` inside the items block.",
            rows = listOf(
                ShowroomProperty("id", "String", "required", "Identifies the item in the triggers it fires."),
                ShowroomProperty("label", "String", "required", "Text of the button."),
                ShowroomProperty("icon", "IconSchema?", "null", "Icon drawn before the label."),
                ShowroomProperty("checked", "Boolean?", "null", "`null` makes the item clickable. A value makes it toggleable and is its initial state; taps flip it in the client."),
                ShowroomProperty("weight", "Float?", "null", "Relative width of the item. `null` sizes it by its content."),
                ShowroomProperty("enabled", "Boolean?", "null", "`false` turns the item off, so it fires nothing. `null` is enabled."),
            )
        ),
    ),
    use = listOf(
        "A short toolbar of related actions, such as cut, copy and paste, or bold, italic and underline.",
        "Actions that belong together and should read as one unit, with motion that links them.",
        "You prefer to wire one event block, telling items apart by id, over one per button.",
        "The set may not fit on narrow windows and should degrade into an overflow menu by itself.",
    ),
    avoid = listOf(
        "The buttons are unrelated: lay out separate Button tiles, which can then differ in emphasis.",
        "Exactly one option must stay selected: SingleChoiceSegmentedButtonRow keeps that invariant for you.",
        "One action is clearly the default and the others are alternatives: SplitButton.",
        "There are many actions: a menu or a toolbar with overflow of its own.",
    ),
    mainDemo = {
        ButtonGroup(
            events = {
                setText(EventTriggers.onButtonGroupItemClick("cut"), "group_try_status", "You tapped Cut")
                setText(EventTriggers.onButtonGroupItemClick("copy"), "group_try_status", "You tapped Copy")
                setText(EventTriggers.onButtonGroupItemClick("paste"), "group_try_status", "You tapped Paste")
            }
        ) {
            clickableItem(id = "cut", label = "Cut", icon = icon("content_cut"))
            clickableItem(id = "copy", label = "Copy", icon = icon("content_copy"))
            clickableItem(id = "paste", label = "Paste", icon = icon("content_paste"))
        }
        SimpleText(id = "group_try_status", text = GROUP_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = { setText(EventTriggers.onClick(), "group_try_status", GROUP_TRY_DEFAULT) }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Formatting toolbar with a live state line per format",
            scenario = "Bold, Italic and Underline are toggleable items, so each one keeps its own on and off state in the client. They all " +
                "share the OnCheck and OnUncheck triggers, and the item id arrives as incoming data. An EvaluateData that compares the id " +
                "with each item turns one shared trigger into one reaction per item, and each reaction updates that format's line. " +
                "A Clear formatting button rewrites the three lines, so what the lines say and what the toolbar shows can always be " +
                "reconciled by pressing it.",
            code = """
                ButtonGroup(
                    events = {
                        EvaluateData(
                            trigger = EventTriggers.onCheck(),
                            expression = incomingData().isEqualsTo("bold"),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("fmt_bold", inlineTileUpdateData("text" to "Bold: on")) })
                            }
                        )
                        EvaluateData(
                            trigger = EventTriggers.onUncheck(),
                            expression = incomingData().isEqualsTo("bold"),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("fmt_bold", inlineTileUpdateData("text" to "Bold: off")) })
                            }
                        )
                    }
                ) {
                    toggleableItem(id = "bold", label = "Bold", icon = icon("format_bold"), checked = false)
                    toggleableItem(id = "italic", label = "Italic", icon = icon("format_italic"), checked = false)
                    toggleableItem(id = "underline", label = "Underline", icon = icon("format_underlined"), checked = false)
                }
                SimpleText(id = "fmt_bold", text = "Bold: off")
                SimpleText(id = "fmt_italic", text = "Italic: off")
                SimpleText(id = "fmt_underline", text = "Underline: off")
            """,
            demo = {
                ButtonGroup(
                    events = {
                        listOf("bold" to "Bold", "italic" to "Italic", "underline" to "Underline").forEach { (id, name) ->
                            whenIncomingIs(EventTriggers.onCheck(), id) {
                                patch(EventTriggers.onSuccess(), FieldUpdate("group_fmt_$id", "text", "$name: on"))
                            }
                            whenIncomingIs(EventTriggers.onUncheck(), id) {
                                patch(EventTriggers.onSuccess(), FieldUpdate("group_fmt_$id", "text", "$name: off"))
                            }
                        }
                    }
                ) {
                    toggleableItem(id = "bold", label = "Bold", icon = icon("format_bold"), checked = false)
                    toggleableItem(id = "italic", label = "Italic", icon = icon("format_italic"), checked = false)
                    toggleableItem(id = "underline", label = "Underline", icon = icon("format_underlined"), checked = false)
                }
                SimpleText(id = "group_fmt_bold", text = "Bold: off", typography = typographyBodyLarge())
                SimpleText(id = "group_fmt_italic", text = "Italic: off", typography = typographyBodyLarge())
                SimpleText(id = "group_fmt_underline", text = "Underline: off", typography = typographyBodyLarge())
            }
        ),
        ShowroomUseCase(
            title = "RSVP with a way to take the answer back",
            scenario = "An event invitation offers Yes, Maybe and No as clickable items. Each answer is written to a status line, and the line " +
                "is the single source of truth for what the user answered. A Clear answer button returns the line to No answer yet, so " +
                "the invitation can be answered, changed and cleared in any order, and the last action always wins.",
            code = """
                ButtonGroup(
                    events = {
                        UpdateTiles(trigger = EventTriggers.onButtonGroupItemClick("yes"), updates = { update("rsvp_status", inlineTileUpdateData("text" to "You are going")) })
                        UpdateTiles(trigger = EventTriggers.onButtonGroupItemClick("maybe"), updates = { update("rsvp_status", inlineTileUpdateData("text" to "You might go")) })
                        UpdateTiles(trigger = EventTriggers.onButtonGroupItemClick("no"), updates = { update("rsvp_status", inlineTileUpdateData("text" to "You are not going")) })
                    }
                ) {
                    clickableItem(id = "yes", label = "Yes", icon = icon("check"))
                    clickableItem(id = "maybe", label = "Maybe", icon = icon("help"))
                    clickableItem(id = "no", label = "No", icon = icon("close"))
                }
                SimpleText(id = "rsvp_status", text = "No answer yet")
                Button(
                    text = "Clear answer",
                    buttonType = textButton(),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("rsvp_status", inlineTileUpdateData("text" to "No answer yet")) })
                    }
                )
            """,
            demo = {
                ButtonGroup(
                    events = {
                        setText(EventTriggers.onButtonGroupItemClick("yes"), "group_rsvp_status", "You are going")
                        setText(EventTriggers.onButtonGroupItemClick("maybe"), "group_rsvp_status", "You might go")
                        setText(EventTriggers.onButtonGroupItemClick("no"), "group_rsvp_status", "You are not going")
                    }
                ) {
                    clickableItem(id = "yes", label = "Yes", icon = icon("check"))
                    clickableItem(id = "maybe", label = "Maybe", icon = icon("help"))
                    clickableItem(id = "no", label = "No", icon = icon("close"))
                }
                SimpleText(id = "group_rsvp_status", text = "No answer yet", typography = typographyBodyLarge())
                Button(
                    text = "Clear answer",
                    buttonType = textButton(),
                    events = { setText(EventTriggers.onClick(), "group_rsvp_status", "No answer yet") }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("SingleChoiceSegmentedButtonRow", "Exactly one selected at a time"),
        tileRelation("MultiChoiceSegmentedButtonRow", "Several selected at once"),
        tileRelation("SplitButton", "A default action plus alternatives"),
        tileRelation("ToggleButton", "A standalone toggle with a label"),
        eventRelation("EvaluateData", "Tell items apart when triggers are shared"),
        eventRelation("UpdateTiles", "React to an item by changing other tiles"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`clickableItem` fires OnButtonGroupItemClick with its id and keeps no state. `toggleableItem` fires OnCheck, OnUncheck and " +
                "OnCheckChanged with the id as incoming data, flips its state in the client without a server round trip, and also fires " +
                "OnButtonGroupItemClick."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "OnCheck and OnUncheck are shared by every toggleable item. Compare the incoming id with EvaluateData to react per item, as " +
                "the formatting toolbar does, or give each item its own tile when the reactions have nothing in common."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`expandedRatio` is how much the pressed item grows: `null` keeps the Compose default of 0.15, and 0 turns the animation off. " +
                "Items that do not fit move into an overflow menu behind a more button at the end of the row."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "A toggleable item starts at its own `checked` value and keeps its state in the client afterwards, so the toolbar itself is the " +
                "source of truth for what is on. Anything that mirrors it, such as a status line, has to be updated by the same triggers."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "A disabled item (`enabled = false`) fires nothing at all, including OnButtonGroupItemClick."
        ),
    ),
)

private const val SINGLE_TRY_DEFAULT = "Showing the week view"

private fun singleChoiceEditorial() = ShowroomEditorial(
    summary = "Pick exactly one option from a short set. The client keeps the selection, and the server learns which segment was tapped.",
    overview = "SingleChoiceSegmentedButtonRow draws its `items` as joined segments with one selected at a time. Tapping a segment selects " +
        "it and clears the previous one in the client at once, then fires OnSegmentedButtonItemClick with the segment id, so the interface " +
        "is instant and the screen reacts afterwards. Each segment takes the corner shape of its position: rounded at the start, square in the " +
        "middle, rounded at the end.\n\n" +
        "It is a control for changing how the same content is shown, such as a day, week or month view, or a map, satellite or terrain layer. " +
        "A server update of `selectedItemId` replaces the selection, which is how a Reset button restores the default.",
    schemas = listOf(
        ShowroomSchemaDoc(
            name = "SegmentedButtonItemSchema",
            description = "One segment, declared with `item` inside the items block. Both segmented rows share this schema.",
            rows = listOf(
                ShowroomProperty("id", "String", "required", "Identifies the segment in `selectedItemId`, `checkedItemIds` and the triggers."),
                ShowroomProperty("label", "String?", "null", "Text of the segment."),
                ShowroomProperty("icon", "IconSchema?", "null", "Drawn while the segment is not selected; a check mark replaces it when selected."),
                ShowroomProperty("enabled", "Boolean?", "null", "`false` turns the segment off, so it fires nothing."),
                ShowroomProperty("colors", "SegmentedButtonColorsSchema?", "null", "Color overrides, built with `segmentedButtonColors`."),
                ShowroomProperty("border", "BorderStrokeSchema?", "null", "Outline of the segment."),
                ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Inner padding of the segment."),
            )
        ),
    ),
    use = listOf(
        "Switching how the same content is shown: day, week or month; list or grid; map layers.",
        "Two to five mutually exclusive options that fit on one line.",
        "The choice should be visible at all times, which a dropdown hides.",
        "A choice that changes other tiles through OnSegmentedButtonItemClick.",
    ),
    avoid = listOf(
        "The options are not mutually exclusive: MultiChoiceSegmentedButtonRow.",
        "There are more than five options, or labels that do not fit: a dropdown or a list.",
        "The choice is an on and off setting: Switch or ToggleButton.",
        "The options navigate between whole sections: Tabs keep a scroll position and an indicator for that.",
    ),
    mainDemo = {
        SingleChoiceSegmentedButtonRow(
            id = "single_try",
            selectedItemId = "week",
            events = {
                setText(EventTriggers.onSegmentedButtonItemClick("day"), "single_try_status", "Showing the day view")
                setText(EventTriggers.onSegmentedButtonItemClick("week"), "single_try_status", SINGLE_TRY_DEFAULT)
                setText(EventTriggers.onSegmentedButtonItemClick("month"), "single_try_status", "Showing the month view")
            }
        ) {
            item(id = "day", label = "Day")
            item(id = "week", label = "Week")
            item(id = "month", label = "Month")
        }
        SimpleText(id = "single_try_status", text = SINGLE_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset to week",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("single_try", "selectedItemId", "week"),
                    FieldUpdate("single_try_status", "text", SINGLE_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Revenue dashboard with a period filter and a reset",
            scenario = "A dashboard shows revenue for the selected period. Each segment writes its own figure and its own comparison line, so " +
                "the two texts always belong to the same period. A Reset filters button patches the selection back to Week and rewrites both " +
                "lines to their week values in one event, so the screen is consistent however many times the user switched. Replace the " +
                "text updates with a SendNetworkRequest per period to load real figures.",
            code = """
                SingleChoiceSegmentedButtonRow(
                    id = "period",
                    selectedItemId = "week",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSegmentedButtonItemClick("day"),
                            updates = {
                                update("revenue", inlineTileUpdateData("text" to "1,240"))
                                update("revenue_trend", inlineTileUpdateData("text" to "+2% versus yesterday"))
                            }
                        )
                        // week and month follow the same shape with their own figures
                    }
                ) {
                    item(id = "day", label = "Day")
                    item(id = "week", label = "Week")
                    item(id = "month", label = "Month")
                }
                SimpleText(id = "revenue", text = "8,730")
                SimpleText(id = "revenue_trend", text = "+5% versus last week")
            """,
            demo = {
                SingleChoiceSegmentedButtonRow(
                    id = "single_period",
                    selectedItemId = "week",
                    events = {
                        patch(
                            EventTriggers.onSegmentedButtonItemClick("day"),
                            FieldUpdate("single_revenue", "text", "1,240"),
                            FieldUpdate("single_trend", "text", "+2% versus yesterday")
                        )
                        patch(
                            EventTriggers.onSegmentedButtonItemClick("week"),
                            FieldUpdate("single_revenue", "text", "8,730"),
                            FieldUpdate("single_trend", "text", "+5% versus last week")
                        )
                        patch(
                            EventTriggers.onSegmentedButtonItemClick("month"),
                            FieldUpdate("single_revenue", "text", "36,410"),
                            FieldUpdate("single_trend", "text", "-1% versus last month")
                        )
                    }
                ) {
                    item(id = "day", label = "Day")
                    item(id = "week", label = "Week")
                    item(id = "month", label = "Month")
                }
                SimpleText(id = "single_revenue", text = "8,730", typography = typographyBodyLarge())
                SimpleText(id = "single_trend", text = "+5% versus last week", typography = typographyBodyLarge())
                Button(
                    text = "Reset filters",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("single_period", "selectedItemId", "week"),
                            FieldUpdate("single_revenue", "text", "8,730"),
                            FieldUpdate("single_trend", "text", "+5% versus last week")
                        )
                    }
                )
            }
        ),
        ShowroomUseCase(
            title = "Payment method that must be chosen before paying",
            scenario = "A checkout starts with Card selected and shows its fee line. Choosing Pix or Cash rewrites the line, and pressing Pay " +
                "disables itself and writes the result. A New order button returns the selection to Card, enables " +
                "Pay again and restores the fee line. Between those two states, every combination of choices and presses leaves the " +
                "button and the line telling the same story.",
            code = """
                SingleChoiceSegmentedButtonRow(
                    id = "method",
                    selectedItemId = "card",
                    events = {
                        UpdateTiles(trigger = EventTriggers.onSegmentedButtonItemClick("card"), updates = { update("method_note", inlineTileUpdateData("text" to "Card: 2.9% fee")) })
                        UpdateTiles(trigger = EventTriggers.onSegmentedButtonItemClick("pix"), updates = { update("method_note", inlineTileUpdateData("text" to "Pix: no fee")) })
                        UpdateTiles(trigger = EventTriggers.onSegmentedButtonItemClick("cash"), updates = { update("method_note", inlineTileUpdateData("text" to "Cash: pay on delivery")) })
                    }
                ) {
                    item(id = "card", label = "Card", icon = icon("credit_card"))
                    item(id = "pix", label = "Pix", icon = icon("qr_code"))
                    item(id = "cash", label = "Cash", icon = icon("payments"))
                }
                SimpleText(id = "method_note", text = "Card: 2.9% fee")
                Button(
                    id = "method_pay",
                    text = "Pay",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("method_pay", inlineTileUpdateData("enabled" to false))
                                update("method_note", inlineTileUpdateData("text" to "Order paid"))
                            }
                        )
                    }
                )
            """,
            demo = {
                SingleChoiceSegmentedButtonRow(
                    id = "single_method",
                    selectedItemId = "card",
                    events = {
                        setText(EventTriggers.onSegmentedButtonItemClick("card"), "single_method_note", "Card: 2.9% fee")
                        setText(EventTriggers.onSegmentedButtonItemClick("pix"), "single_method_note", "Pix: no fee")
                        setText(EventTriggers.onSegmentedButtonItemClick("cash"), "single_method_note", "Cash: pay on delivery")
                    }
                ) {
                    item(id = "card", label = "Card", icon = icon("credit_card"))
                    item(id = "pix", label = "Pix", icon = icon("qr_code"))
                    item(id = "cash", label = "Cash", icon = icon("payments"))
                }
                SimpleText(id = "single_method_note", text = "Card: 2.9% fee", typography = typographyBodyLarge())
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        id = "single_method_pay",
                        text = "Pay",
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("single_method_pay", "enabled", false),
                                FieldUpdate("single_method_note", "text", "Order paid")
                            )
                        }
                    )
                    Button(
                        text = "New order",
                        buttonType = outlinedButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("single_method_pay", "enabled", true),
                                FieldUpdate("single_method", "selectedItemId", "card"),
                                FieldUpdate("single_method_note", "text", "Card: 2.9% fee")
                            )
                        }
                    )
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("MultiChoiceSegmentedButtonRow", "Any number of options at once"),
        tileRelation("ButtonGroup", "Related actions with no selection"),
        tileRelation("Tabs", "Switch between whole sections"),
        tileRelation("RadioButton", "A selection inside a form"),
        eventRelation("UpdateTiles", "Set `selectedItemId` and react to a segment"),
        eventRelation("SendNetworkRequest", "Load the content of each option"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "A tap selects the segment in the client at once, then fires OnSegmentedButtonItemClick with that segment's id. The interface does " +
                "not wait for the server, so slow handlers never make the control feel stuck."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Always start with `selectedItemId` set to an id the row actually has. A row that starts with `null` shows nothing selected, " +
                "which is a state the user can leave by tapping but never return to."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "To reset, patch `selectedItemId` with UpdateTiles. The server value replaces the client selection and rewrites the visible " +
                "state, so pair it with the text or tiles that depended on the old choice, as the dashboard does."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`space` is the overlap between neighbouring borders in dp. `null` keeps the Compose default. A segment whose icon is not selected " +
                "draws it, and a selected segment draws a check mark instead; the `icon()` helper sets size 24, so pass `size = null` " +
                "to fall back to the 18dp of Material 3."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Each segment's trigger carries its own id, so register one handler per id. There is no shared trigger that tells you which " +
                "segment was chosen."
        ),
    ),
)

private const val MULTI_TRY_DEFAULT = "Wi-Fi and GPS are on"

private fun multiChoiceEditorial() = ShowroomEditorial(
    summary = "Any number of options from a short set, drawn as joined segments. Each tap flips one segment, and the server hears which.",
    overview = "MultiChoiceSegmentedButtonRow is the independent sibling of the single choice row: every segment whose id is in " +
        "`checkedItemIds` is drawn checked, and a tap flips only the tapped one. The client keeps the new set at once and then fires " +
        "OnSegmentedButtonItemClick, followed by OnCheck or OnUncheck, then OnCheckChanged, each carrying the segment id as incoming data.\n\n" +
        "Because the whole selection is one list, a server update of `checkedItemIds` can set it to any value in one move: all ids " +
        "selects everything, an empty list clears it, and a smaller list restores a default. That makes Select all, Clear and Reset " +
        "single-event buttons that cannot leave the row half way.",
    use = listOf(
        "Several independent options that fit on one line, such as connectivity toggles or notification types.",
        "Filters where more than one can apply at once, with few enough values to show all of them.",
        "A selection that Select all, Clear and Reset buttons must be able to set as a whole.",
        "Settings that take effect on every tap and have no Apply step.",
    ),
    avoid = listOf(
        "Exactly one option is allowed: SingleChoiceSegmentedButtonRow.",
        "There are many filters, or labels that do not fit: FilterChip inside a FlowRow wraps onto several lines.",
        "A single on and off setting: Switch or ToggleButton.",
        "The set is a form value that is submitted later: Checkbox is the control people expect.",
    ),
    mainDemo = {
        MultiChoiceSegmentedButtonRow(
            id = "multi_try",
            checkedItemIds = listOf("wifi", "gps"),
            events = {
                setTextFromIncoming(EventTriggers.onCheck(), "multi_try_status", "<||> turned on")
                setTextFromIncoming(EventTriggers.onUncheck(), "multi_try_status", "<||> turned off")
            }
        ) {
            item(id = "wifi", label = "Wi-Fi")
            item(id = "bluetooth", label = "Bluetooth")
            item(id = "gps", label = "GPS")
        }
        SimpleText(id = "multi_try_status", text = MULTI_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset to defaults",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("multi_try", "checkedItemIds", listOf("wifi", "gps")),
                    FieldUpdate("multi_try_status", "text", MULTI_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Notification types with select all and clear",
            scenario = "Three notification types can be on in any combination. Select all patches `checkedItemIds` to every id and Clear to an " +
                "empty list, each in one event, and both also rewrite the summary line, so the summary and the row cannot disagree. " +
                "Toggling a single segment writes which one changed. Because the buttons set the whole list instead of toggling segments " +
                "one by one, they are idempotent: pressing Select all twice is the same as pressing it once.",
            code = """
                MultiChoiceSegmentedButtonRow(
                    id = "notif",
                    checkedItemIds = listOf("mentions"),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onCheck(),
                            updates = { update("notif_status", mappedIncomingTileUpdateData("text" to "<||> on")) }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onUncheck(),
                            updates = { update("notif_status", mappedIncomingTileUpdateData("text" to "<||> off")) }
                        )
                    }
                ) {
                    item(id = "mentions", label = "Mentions")
                    item(id = "replies", label = "Replies")
                    item(id = "digest", label = "Digest")
                }
                SimpleText(id = "notif_status", text = "Only mentions are on")
                Row {
                    Button(
                        text = "Select all",
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("notif", inlineTileUpdateData("checkedItemIds" to listOf("mentions", "replies", "digest")))
                                    update("notif_status", inlineTileUpdateData("text" to "Everything is on"))
                                }
                            )
                        }
                    )
                    Button(
                        text = "Clear",
                        buttonType = outlinedButton(),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("notif", inlineTileUpdateData("checkedItemIds" to emptyList<String>()))
                                    update("notif_status", inlineTileUpdateData("text" to "Everything is off"))
                                }
                            )
                        }
                    )
                }
            """,
            demo = {
                MultiChoiceSegmentedButtonRow(
                    id = "multi_notif",
                    checkedItemIds = listOf("mentions"),
                    events = {
                        setTextFromIncoming(EventTriggers.onCheck(), "multi_notif_status", "<||> on")
                        setTextFromIncoming(EventTriggers.onUncheck(), "multi_notif_status", "<||> off")
                    }
                ) {
                    item(id = "mentions", label = "Mentions")
                    item(id = "replies", label = "Replies")
                    item(id = "digest", label = "Digest")
                }
                SimpleText(id = "multi_notif_status", text = "Only mentions are on", typography = typographyBodyLarge())
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        text = "Select all",
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("multi_notif", "checkedItemIds", listOf("mentions", "replies", "digest")),
                                FieldUpdate("multi_notif_status", "text", "Everything is on")
                            )
                        }
                    )
                    Button(
                        text = "Clear",
                        buttonType = outlinedButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("multi_notif", "checkedItemIds", emptyList<String>()),
                                FieldUpdate("multi_notif_status", "text", "Everything is off")
                            )
                        }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Pizza extras with a per-extra line and a reset",
            scenario = "An order screen lets people add any of three extras. Each extra owns a line that says whether it is included, kept in " +
                "step with the row by comparing the incoming id with EvaluateData, which turns the shared OnCheck and OnUncheck into one " +
                "reaction per extra. Back to plain restores the default row, which starts empty, and rewrites the three lines, so the " +
                "order can be reset after any sequence of choices.",
            code = """
                MultiChoiceSegmentedButtonRow(
                    id = "extras",
                    checkedItemIds = emptyList(),
                    events = {
                        EvaluateData(
                            trigger = EventTriggers.onCheck(),
                            expression = incomingData().isEqualsTo("cheese"),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("extra_cheese", inlineTileUpdateData("text" to "Extra cheese: included")) })
                            }
                        )
                        EvaluateData(
                            trigger = EventTriggers.onUncheck(),
                            expression = incomingData().isEqualsTo("cheese"),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("extra_cheese", inlineTileUpdateData("text" to "Extra cheese: not included")) })
                            }
                        )
                        // bacon and egg repeat the pair with their own id and line
                    }
                ) {
                    item(id = "cheese", label = "Cheese")
                    item(id = "bacon", label = "Bacon")
                    item(id = "egg", label = "Egg")
                }
                SimpleText(id = "extra_cheese", text = "Extra cheese: not included")
                SimpleText(id = "extra_bacon", text = "Extra bacon: not included")
                SimpleText(id = "extra_egg", text = "Extra egg: not included")
            """,
            demo = {
                MultiChoiceSegmentedButtonRow(
                    id = "multi_extras",
                    checkedItemIds = emptyList(),
                    events = {
                        listOf("cheese" to "cheese", "bacon" to "bacon", "egg" to "egg").forEach { (id, name) ->
                            whenIncomingIs(EventTriggers.onCheck(), id) {
                                patch(EventTriggers.onSuccess(), FieldUpdate("multi_extra_$id", "text", "Extra $name: included"))
                            }
                            whenIncomingIs(EventTriggers.onUncheck(), id) {
                                patch(EventTriggers.onSuccess(), FieldUpdate("multi_extra_$id", "text", "Extra $name: not included"))
                            }
                        }
                    }
                ) {
                    item(id = "cheese", label = "Cheese")
                    item(id = "bacon", label = "Bacon")
                    item(id = "egg", label = "Egg")
                }
                SimpleText(id = "multi_extra_cheese", text = "Extra cheese: not included", typography = typographyBodyLarge())
                SimpleText(id = "multi_extra_bacon", text = "Extra bacon: not included", typography = typographyBodyLarge())
                SimpleText(id = "multi_extra_egg", text = "Extra egg: not included", typography = typographyBodyLarge())
                Button(
                    text = "Back to plain",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("multi_extras", "checkedItemIds", emptyList<String>()),
                            FieldUpdate("multi_extra_cheese", "text", "Extra cheese: not included"),
                            FieldUpdate("multi_extra_bacon", "text", "Extra bacon: not included"),
                            FieldUpdate("multi_extra_egg", "text", "Extra egg: not included")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("SingleChoiceSegmentedButtonRow", "Exactly one option"),
        tileRelation("FilterChip", "Filters that wrap onto several lines"),
        tileRelation("Switch", "A single on and off setting"),
        tileRelation("Checkbox", "A form value to submit"),
        eventRelation("EvaluateData", "React per segment to a shared trigger"),
        eventRelation("UpdateTiles", "Set `checkedItemIds` as a whole"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "A tap fires OnSegmentedButtonItemClick, then OnCheck or OnUncheck, then OnCheckChanged, all carrying the segment id as " +
                "incoming data. Listen to OnCheck and OnUncheck when the two directions differ."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "`checkedItemIds` is replaced as a whole. Select all is the full list, Clear is an empty list and Reset is the default list, so " +
                "none of them depends on the current state and each is safe to press repeatedly."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The change is kept in the client without a server round trip, and a server update replaces it. Use that to fix a selection that " +
                "became invalid, for example by dropping an option that is no longer available."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "OnCheck and OnUncheck are shared by all segments. Tell them apart with EvaluateData on the incoming id, or with " +
                "`mappedIncomingTileUpdateData`, which writes the id into the text, as the first example does."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The segment schema is the same as in the single choice row: `label`, `icon`, `enabled`, `colors`, `border` and `contentPadding`."
        ),
    ),
)

private const val SPLIT_TRY_DEFAULT = "Tap the main button or open the menu"

private fun splitButtonEditorial() = ShowroomEditorial(
    summary = "One main action plus a menu of related alternatives, in a single connected control that comes in four styles and five sizes.",
    overview = "SplitButton joins two buttons with SplitButtonLayout. The leading one, with `text` and an optional `icon`, runs the default " +
        "action and fires OnClick. The trailing one is an arrow that flips while its menu is open, and the menu lists `items`, each a " +
        "label with an optional icon that fires OnSplitButtonItemClick with its id and closes the menu. The menu state is kept in the client.\n\n" +
        "It is the right control when one action covers most uses and a few variants exist: Save and Save as, Send and Schedule, " +
        "Buy now and Add to cart. `buttonType` picks the style (filled, tonal, elevated or outlined) and `size` the height, shapes and " +
        "padding set from extra small to extra large. `enabled = false` disables both halves at once, which is how a flow stops the user " +
        "from sending twice.",
    schemas = listOf(
        ShowroomSchemaDoc(
            name = "SplitButtonItem",
            description = "One entry of the menu, declared with `item` inside the items block.",
            rows = listOf(
                ShowroomProperty("id", "String", "required", "Carried by OnSplitButtonItemClick."),
                ShowroomProperty("label", "String", "required", "Text of the entry."),
                ShowroomProperty("icon", "IconSchema?", "null", "Icon drawn before the label."),
                ShowroomProperty("enabled", "Boolean?", "null", "`false` turns the entry off, so it fires nothing."),
            )
        ),
    ),
    use = listOf(
        "There is a safe default action and a few variants, such as Save and Save as, or Send and Schedule send.",
        "You want to offer alternatives without adding more buttons to the screen.",
        "The default covers most users and the menu is for the rest.",
        "A flow must disable the whole control at once while it runs.",
    ),
    avoid = listOf(
        "All the actions have equal weight: ButtonGroup shows them side by side.",
        "There is no clear default: a menu of its own is more honest.",
        "There is only one action: a plain Button.",
        "The alternatives are destructive: they are one tap away from the default, so keep those elsewhere.",
    ),
    mainDemo = {
        SplitButton(
            id = "split_try",
            text = "Save",
            buttonType = tonalSplitButton(),
            events = {
                setText(EventTriggers.onClick(), "split_try_status", "Saved")
                setTextFromIncoming(EventTriggers.onSplitButtonItemClick("save_as"), "split_try_status", "Chose: <||>")
                setTextFromIncoming(EventTriggers.onSplitButtonItemClick("export"), "split_try_status", "Chose: <||>")
            }
        ) {
            item(id = "save_as", label = "Save as", icon = icon("save_as"))
            item(id = "export", label = "Export", icon = icon("download"))
        }
        SimpleText(id = "split_try_status", text = SPLIT_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = { setText(EventTriggers.onClick(), "split_try_status", SPLIT_TRY_DEFAULT) }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Document save that tracks unsaved changes",
            scenario = "An editor shows whether the document is saved. Pressing Edit marks it as having unsaved changes. Save, Save as and " +
                "Export each write their own confirmation, and the status line always reflects the last thing that happened. Editing " +
                "again puts the line back to unsaved, so the flow is a loop: edit, save, edit, export, as many times as you like.",
            code = """
                SimpleText(id = "doc_state", text = "All changes saved")
                Button(
                    text = "Edit",
                    buttonType = outlinedButton(),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("doc_state", inlineTileUpdateData("text" to "Unsaved changes")) })
                    }
                )
                SplitButton(
                    text = "Save",
                    events = {
                        UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("doc_state", inlineTileUpdateData("text" to "All changes saved")) })
                        UpdateTiles(trigger = EventTriggers.onSplitButtonItemClick("save_as"), updates = { update("doc_state", inlineTileUpdateData("text" to "Saved as a copy")) })
                        UpdateTiles(trigger = EventTriggers.onSplitButtonItemClick("export"), updates = { update("doc_state", inlineTileUpdateData("text" to "Exported as PDF")) })
                    }
                ) {
                    item(id = "save_as", label = "Save as")
                    item(id = "export", label = "Export", icon = icon("download"))
                }
            """,
            demo = {
                SimpleText(id = "split_doc_state", text = "All changes saved", typography = typographyBodyLarge())
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                    Button(
                        text = "Edit",
                        buttonType = outlinedButton(),
                        events = { setText(EventTriggers.onClick(), "split_doc_state", "Unsaved changes") }
                    )
                    SplitButton(
                        text = "Save",
                        events = {
                            setText(EventTriggers.onClick(), "split_doc_state", "All changes saved")
                            setText(EventTriggers.onSplitButtonItemClick("save_as"), "split_doc_state", "Saved as a copy")
                            setText(EventTriggers.onSplitButtonItemClick("export"), "split_doc_state", "Exported as PDF")
                        }
                    ) {
                        item(id = "save_as", label = "Save as")
                        item(id = "export", label = "Export", icon = icon("download"))
                    }
                }
            }
        ),
        ShowroomUseCase(
            title = "Send with a schedule option and an undo",
            scenario = "A mail composer has Send as its main action and Schedule send in the menu. Sending disables the whole split button and " +
                "reveals an Undo send button, so the message cannot be sent twice and the user keeps a way back. Scheduling writes its own " +
                "status. Undo send enables the control again and restores the draft line. Every path from a send or a schedule ends " +
                "in a state with one way back.",
            code = """
                SplitButton(
                    id = "mail_send",
                    text = "Send",
                    icon = icon("send"),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("mail_send", inlineTileUpdateData("enabled" to false))
                                update("mail_status", inlineTileUpdateData("text" to "Message sent"))
                                update("mail_undo", inlineTileUpdateData("visibility" to "VISIBLE"))
                            }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onSplitButtonItemClick("schedule"),
                            updates = {
                                update("mail_status", inlineTileUpdateData("text" to "Scheduled for tomorrow, 9:00"))
                                update("mail_undo", inlineTileUpdateData("visibility" to "VISIBLE"))
                            }
                        )
                    }
                ) {
                    item(id = "schedule", label = "Schedule send", icon = icon("schedule"))
                }
                SimpleText(id = "mail_status", text = "Draft")
                Button(
                    id = "mail_undo",
                    text = "Undo send",
                    visibility = gone(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("mail_send", inlineTileUpdateData("enabled" to true))
                                update("mail_status", inlineTileUpdateData("text" to "Draft"))
                                update("mail_undo", inlineTileUpdateData("visibility" to "GONE"))
                            }
                        )
                    }
                )
            """,
            demo = {
                SplitButton(
                    id = "split_mail_send",
                    text = "Send",
                    icon = icon("send"),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("split_mail_send", "enabled", false),
                            FieldUpdate("split_mail_status", "text", "Message sent"),
                            shown("split_mail_undo")
                        )
                        patch(
                            EventTriggers.onSplitButtonItemClick("schedule"),
                            FieldUpdate("split_mail_send", "enabled", false),
                            FieldUpdate("split_mail_status", "text", "Scheduled for tomorrow, 9:00"),
                            shown("split_mail_undo")
                        )
                    }
                ) {
                    item(id = "schedule", label = "Schedule send", icon = icon("schedule"))
                }
                SimpleText(id = "split_mail_status", text = "Draft", typography = typographyBodyLarge())
                Button(
                    id = "split_mail_undo",
                    text = "Undo send",
                    buttonType = textButton(),
                    visibility = gone(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("split_mail_send", "enabled", true),
                            FieldUpdate("split_mail_status", "text", "Draft"),
                            hidden("split_mail_undo")
                        )
                    }
                )
            }
        ),
        ShowroomUseCase(
            title = "The four styles at the same size",
            scenario = "The same Share action in each style, from the most to the least emphasized. All four share one status line, and Reset " +
                "returns it to the prompt, so the comparison can be repeated.",
            code = """
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    SplitButton(text = "Filled") { item(id = "copy", label = "Copy link") }
                    SplitButton(text = "Tonal", buttonType = tonalSplitButton()) { item(id = "copy", label = "Copy link") }
                    SplitButton(text = "Elevated", buttonType = elevatedSplitButton()) { item(id = "copy", label = "Copy link") }
                    SplitButton(text = "Outlined", buttonType = outlinedSplitButton()) { item(id = "copy", label = "Copy link") }
                }
            """,
            demo = {
                Column(arrangement = arrangeVerticallySpacedBy(8)) {
                    SplitButton(
                        text = "Filled",
                        events = { setText(EventTriggers.onClick(), "split_styles_status", "Filled: highest emphasis") }
                    ) { item(id = "copy", label = "Copy link") }
                    SplitButton(
                        text = "Tonal",
                        buttonType = tonalSplitButton(),
                        events = { setText(EventTriggers.onClick(), "split_styles_status", "Tonal: medium emphasis") }
                    ) { item(id = "copy", label = "Copy link") }
                    SplitButton(
                        text = "Elevated",
                        buttonType = elevatedSplitButton(),
                        events = { setText(EventTriggers.onClick(), "split_styles_status", "Elevated: lifted off a busy background") }
                    ) { item(id = "copy", label = "Copy link") }
                    SplitButton(
                        text = "Outlined",
                        buttonType = outlinedSplitButton(),
                        events = { setText(EventTriggers.onClick(), "split_styles_status", "Outlined: lowest emphasis") }
                    ) { item(id = "copy", label = "Copy link") }
                }
                SimpleText(id = "split_styles_status", text = "Tap a style", typography = typographyBodyLarge())
                Button(
                    text = "Reset",
                    buttonType = textButton(),
                    events = { setText(EventTriggers.onClick(), "split_styles_status", "Tap a style") }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("Button", "A single action"),
        tileRelation("ButtonGroup", "Related actions side by side"),
        tileRelation("ExtendedFloatingActionButton", "The main action of a screen, floating"),
        tileRelation("Menu", "A plain list of actions"),
        eventRelation("UpdateTiles", "Disable the control while a flow runs"),
        eventRelation("EvaluateData", "Branch on the menu item that was chosen"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The leading button fires OnClick. A menu entry fires OnSplitButtonItemClick with its id and closes the menu. The menu state " +
                "is kept in the client, so a flow cannot open or close it from an event."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "`enabled = false` disables both halves, the main button and the arrow. Use it for the whole duration of a flow that must not " +
                "run twice, and write down which event turns it back on before you add the one that turns it off."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`size` selects the height, shapes and padding Compose defines for each of extra small, small, medium, large and extra large. " +
                "Small is the default."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "A disabled menu entry fires nothing, but the entry still shows. Remove an option that is unavailable instead of disabling it " +
                "when it will not become available again."
        ),
    ),
)

private const val FAB_MENU_TRY_DEFAULT = "Open the menu and pick an action"

private fun fabMenuEditorial() = ShowroomEditorial(
    summary = "A floating action button that opens into a short list of related actions, each with an icon and a label.",
    overview = "FloatingActionButtonMenu replaces one floating action with a small family of them. A toggle button, which shows `icon` while " +
        "the menu is closed and `checkedIcon` (a close icon by default) while it is open, expands a column of labeled items. A tap on the toggle " +
        "opens or closes the menu in the client and fires OnCheck or OnUncheck, and a tap on an item closes it and fires OnFabMenuItemClick with " +
        "the item id.\n\n" +
        "The one thing to plan is room. The tile draws the open menu inside its own bounds, so give it height for the toggle and every " +
        "item. And because a server update of `expanded` replaces the client state, an event can open the menu for the user, which is how " +
        "an onboarding hint points at it, or close it as part of a reset.",
    schemas = listOf(
        ShowroomSchemaDoc(
            name = "FabMenuItem",
            description = "One entry of the menu, declared with `item` inside the items block.",
            rows = listOf(
                ShowroomProperty("id", "String", "required", "Carried by OnFabMenuItemClick."),
                ShowroomProperty("label", "String", "required", "Text of the entry."),
                ShowroomProperty("icon", "IconSchema", "required", "Icon of the entry."),
                ShowroomProperty("containerColor", "ColorSchema?", "null", "Color of the entry. `null` keeps the Compose color."),
                ShowroomProperty("contentColor", "ColorSchema?", "null", "Color of the entry content. `null` contrasts with the container."),
            )
        ),
    ),
    use = listOf(
        "The primary action has two to six closely related variants, such as photo, video and file.",
        "You want one floating entry point instead of several competing buttons.",
        "The actions create content in the current context.",
        "An event should be able to open the menu, for example to introduce it to a new user.",
    ),
    avoid = listOf(
        "There is one action: FloatingActionButton.",
        "The actions are unrelated or numerous: a toolbar menu is the usual home for them.",
        "The label matters on the closed state: ExtendedFloatingActionButton keeps it visible.",
        "You cannot give the tile enough height: the open menu would not fit.",
    ),
    mainDemo = {
        FloatingActionButtonMenu(
            id = "fab_menu_try",
            icon = icon("add"),
            checkedIcon = icon("close"),
            style = { size(width = fillHorizontally(), height = fixedVertically(280)) },
            events = {
                setTextFromIncoming(EventTriggers.onFabMenuItemClick("photo"), "fab_menu_try_status", "Chose: <||>")
                setTextFromIncoming(EventTriggers.onFabMenuItemClick("video"), "fab_menu_try_status", "Chose: <||>")
                setTextFromIncoming(EventTriggers.onFabMenuItemClick("file"), "fab_menu_try_status", "Chose: <||>")
            }
        ) {
            item(id = "photo", label = "Photo", icon = icon("photo_camera"))
            item(id = "video", label = "Video", icon = icon("videocam"))
            item(id = "file", label = "File", icon = icon("attach_file"))
        }
        SimpleText(id = "fab_menu_try_status", text = FAB_MENU_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("fab_menu_try", "expanded", false),
                    FieldUpdate("fab_menu_try_status", "text", FAB_MENU_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Attach to a message, with a remove button",
            scenario = "A chat composer opens an attach menu. Choosing Photo, Video or File writes what was attached and reveals a Remove " +
                "attachment button; choosing another type replaces the line, because there is one attachment slot. Remove clears the line " +
                "and hides the button again, so the composer can be filled and emptied indefinitely and the button is only visible when " +
                "there is something to remove.",
            code = """
                FloatingActionButtonMenu(
                    icon = icon("attach_file"),
                    checkedIcon = icon("close"),
                    style = { size(width = fillHorizontally(), height = fixedVertically(280)) },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onFabMenuItemClick("photo"),
                            updates = {
                                update("attached", inlineTileUpdateData("text" to "Attached: photo"))
                                update("attached_remove", inlineTileUpdateData("visibility" to "VISIBLE"))
                            }
                        )
                        // video and file repeat the same shape with their own text
                    }
                ) {
                    item(id = "photo", label = "Photo", icon = icon("photo_camera"))
                    item(id = "video", label = "Video", icon = icon("videocam"))
                    item(id = "file", label = "File", icon = icon("attach_file"))
                }
                SimpleText(id = "attached", text = "Nothing attached")
                Button(
                    id = "attached_remove",
                    text = "Remove attachment",
                    visibility = gone(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("attached", inlineTileUpdateData("text" to "Nothing attached"))
                                update("attached_remove", inlineTileUpdateData("visibility" to "GONE"))
                            }
                        )
                    }
                )
            """,
            demo = {
                FloatingActionButtonMenu(
                    icon = icon("attach_file"),
                    checkedIcon = icon("close"),
                    style = { size(width = fillHorizontally(), height = fixedVertically(280)) },
                    events = {
                        listOf("photo" to "photo", "video" to "video", "file" to "file").forEach { (id, name) ->
                            patch(
                                EventTriggers.onFabMenuItemClick(id),
                                FieldUpdate("fab_attached", "text", "Attached: $name"),
                                shown("fab_attached_remove")
                            )
                        }
                    }
                ) {
                    item(id = "photo", label = "Photo", icon = icon("photo_camera"))
                    item(id = "video", label = "Video", icon = icon("videocam"))
                    item(id = "file", label = "File", icon = icon("attach_file"))
                }
                SimpleText(id = "fab_attached", text = "Nothing attached", typography = typographyBodyLarge())
                Button(
                    id = "fab_attached_remove",
                    text = "Remove attachment",
                    buttonType = outlinedButton(),
                    visibility = gone(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("fab_attached", "text", "Nothing attached"),
                            hidden("fab_attached_remove")
                        )
                    }
                )
            }
        ),
        ShowroomUseCase(
            title = "Onboarding hint that opens the menu for the user",
            scenario = "A first-run screen has a Show me button. It opens the FAB menu by patching `expanded` to true and writes a tip next to it, " +
                "so a new user sees what the plus button holds without having to guess. Got it closes the menu and hides the tip again. " +
                "The tip is visible only while the menu is open from this button, and the user can also close the menu with its own " +
                "toggle without breaking the tip, since Got it is idempotent.",
            code = """
                Button(
                    text = "Show me",
                    buttonType = outlinedButton(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("hint_menu", inlineTileUpdateData("expanded" to true))
                                update("hint_text", inlineTileUpdateData("visibility" to "VISIBLE"))
                            }
                        )
                    }
                )
                SimpleText(id = "hint_text", text = "Tap an action to create something new", visibility = gone())
                FloatingActionButtonMenu(
                    id = "hint_menu",
                    icon = icon("add"),
                    checkedIcon = icon("close"),
                    style = { size(width = fillHorizontally(), height = fixedVertically(280)) }
                ) {
                    item(id = "note", label = "Note", icon = icon("edit"))
                    item(id = "task", label = "Task", icon = icon("check_circle"))
                }
                Button(
                    text = "Got it",
                    buttonType = textButton(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("hint_menu", inlineTileUpdateData("expanded" to false))
                                update("hint_text", inlineTileUpdateData("visibility" to "GONE"))
                            }
                        )
                    }
                )
            """,
            demo = {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                    Button(
                        text = "Show me",
                        buttonType = outlinedButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("fab_hint_menu", "expanded", true),
                                shown("fab_hint_text")
                            )
                        }
                    )
                    Button(
                        text = "Got it",
                        buttonType = textButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("fab_hint_menu", "expanded", false),
                                hidden("fab_hint_text")
                            )
                        }
                    )
                }
                SimpleText(
                    id = "fab_hint_text",
                    text = "Tap an action to create something new",
                    typography = typographyBodyLarge(),
                    visibility = gone()
                )
                FloatingActionButtonMenu(
                    id = "fab_hint_menu",
                    icon = icon("add"),
                    checkedIcon = icon("close"),
                    style = { size(width = fillHorizontally(), height = fixedVertically(280)) },
                    events = {
                        patch(EventTriggers.onUncheck(), hidden("fab_hint_text"))
                    }
                ) {
                    item(id = "note", label = "Note", icon = icon("edit"))
                    item(id = "task", label = "Task", icon = icon("check_circle"))
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("FloatingActionButton", "A single floating action"),
        tileRelation("ExtendedFloatingActionButton", "A floating action with a label"),
        tileRelation("SplitButton", "A default action with alternatives, in content"),
        tileRelation("Menu", "A plain menu anchored to a button"),
        eventRelation("UpdateTiles", "Open and close the menu with `expanded`"),
        eventRelation("EvaluateData", "Branch on the item that was chosen"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "The open menu is drawn inside the tile. Without a height the tile wraps only the toggle and the items have nowhere to go. Give it " +
                "a fixed or generous vertical size, as the demos do, and keep other tiles out of that area."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "OnCheck fires when the menu opens and OnUncheck when it closes, including when an item closes it. A tap on an item fires " +
                "OnFabMenuItemClick with the item id."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "A server update of `expanded` replaces the client state, so an event can open the menu, as the hint does, and close it again. " +
                "Closing is also the cheapest reset: patch `expanded` to false."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`checkedIcon` is the toggle icon while open and defaults to the Compose close icon. `size` is default, medium or large, and " +
                "`itemsAlignment` aligns the items horizontally, to the end by default."
        ),
    ),
)
