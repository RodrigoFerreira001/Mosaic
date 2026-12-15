package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.style.floatRange
import dev.catbit.mosaic.server.builder.style.toggleableIndeterminate
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.chips.AssistChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.FilterChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.InputChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.SuggestionChip
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Checkbox
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DatePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DateRangePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DropdownList
import dev.catbit.mosaic.server.builder.tile.builders.inputs.RadioButton
import dev.catbit.mosaic.server.builder.tile.builders.inputs.RangeSlider
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Slider
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Switch
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TimeInput
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TimePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TriStateCheckbox
import dev.catbit.mosaic.server.builder.tile.builders.inputs.selectOption
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

private val fullWidth: dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope.() -> Unit =
    { size(width = fillHorizontally(), height = wrapVertically()) }

internal fun chipsAndInputsEditorial() = mapOf(
    "AssistChip" to assistChipEditorial(),
    "FilterChip" to filterChipEditorial(),
    "InputChip" to inputChipEditorial(),
    "SuggestionChip" to suggestionChipEditorial(),
    "Checkbox" to checkboxEditorial(),
    "Switch" to switchEditorial(),
    "Slider" to sliderEditorial(),
    "RangeSlider" to rangeSliderEditorial(),
    "TriStateCheckbox" to triStateEditorial(),
    "RadioButton" to radioEditorial(),
    "DropdownList" to dropdownEditorial(),
    "DatePicker" to datePickerEditorial(),
    "TimePicker" to timePickerEditorial(),
    "TextField" to textFieldEditorial(),
    "DateRangePicker" to dateRangePickerEditorial(),
    "TimeInput" to timeInputEditorial(),
)

private fun assistChipEditorial() = ShowroomEditorial(
    summary = "A small, contextual shortcut: a smart action that helps the user with what they are looking at right now.",
    use = listOf(
        "Offering a next step next to content, such as Directions, Call or Add to calendar.",
        "Short actions that read as help rather than as the main task.",
        "A row of two to four quick shortcuts.",
    ),
    avoid = listOf(
        "The action is the primary one on the screen: use Button.",
        "The chip filters or toggles a state: use FilterChip.",
        "The chip is a piece of user input: use InputChip.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Quick actions under a restaurant listing",
            scenario = "A place card offers three shortcuts. Each chip has a leading icon and runs its own event.",
            code = """
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    AssistChip(text = "Directions", leadingIcon = icon("directions"), events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Opening maps") })
                    AssistChip(text = "Call", leadingIcon = icon("call"), events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Calling") })
                    AssistChip(text = "Share", leadingIcon = icon("share"), events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Sharing") })
                }
            """,
            demo = {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    AssistChip(text = "Directions", leadingIcon = icon("directions"), events = { toast(EventTriggers.onClick(), "Opening maps") })
                    AssistChip(text = "Call", leadingIcon = icon("call"), events = { toast(EventTriggers.onClick(), "Calling") })
                    AssistChip(text = "Share", leadingIcon = icon("share"), events = { toast(EventTriggers.onClick(), "Sharing") })
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("SuggestionChip", "Suggested replies and queries"),
        tileRelation("FilterChip", "Chips that filter"),
        tileRelation("Button", "Primary actions"),
        eventRelation("OpenExternalLink", "Open a phone link or URL"),
    ),
)

private fun filterChipEditorial() = ShowroomEditorial(
    summary = "A chip that turns a filter on or off. Several can be active at once, and the client flips each one instantly.",
    use = listOf(
        "Narrowing a list by attributes, such as Free shipping or In stock.",
        "More than one filter can apply together.",
        "The filters fit on one or two lines.",
    ),
    avoid = listOf(
        "Only one option may be active: use SingleChoiceSegmentedButtonRow.",
        "The chip runs a command: use AssistChip.",
        "The filter set is long: use a dialog or bottom sheet.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Product list filters",
            scenario = "Two filter chips are active and one is off. Every flip fires a trigger the server can use to refresh the list; here it updates a status line.",
            code = """
                SimpleText(id = "filter_status", text = "Showing: Free shipping, In stock")
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    FilterChip(text = "Free shipping", selected = true, events = { UpdateTiles(trigger = EventTriggers.onCheckChanged(), updates = { /* refresh */ }) })
                    FilterChip(text = "In stock", selected = true, events = { UpdateTiles(trigger = EventTriggers.onCheckChanged(), updates = { /* refresh */ }) })
                    FilterChip(text = "On sale", selected = false, events = { UpdateTiles(trigger = EventTriggers.onCheckChanged(), updates = { /* refresh */ }) })
                }
            """,
            demo = {
                SimpleText(id = "filter_status_demo", text = "Tap a chip to change the filters", typography = typographyBodyMedium())
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    listOf("Free shipping" to true, "In stock" to true, "On sale" to false).forEach { (label, on) ->
                        FilterChip(
                            text = label,
                            selected = on,
                            events = {
                                setText(EventTriggers.onCheck(), "filter_status_demo", "$label: on")
                                setText(EventTriggers.onUncheck(), "filter_status_demo", "$label: off")
                            }
                        )
                    }
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("InputChip", "Chips that hold user input"),
        tileRelation("MultiChoiceSegmentedButtonRow", "Connected on and off segments"),
        tileRelation("Checkbox", "Classic multi-select"),
    ),
)

private fun inputChipEditorial() = ShowroomEditorial(
    summary = "A compact piece of information the user entered or picked, such as a tag or a recipient, that can be removed.",
    use = listOf(
        "Showing the tags or recipients a user has added.",
        "Each item can carry an avatar or an icon and a remove control.",
        "The user builds a list one item at a time.",
    ),
    avoid = listOf(
        "The chip filters a list: use FilterChip.",
        "The chip suggests something: use SuggestionChip.",
        "Free text entry: use TextField.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Recipients of a message",
            scenario = "Three recipients appear as removable chips. The trailing close icon fires its own trigger, which the server can use to drop the person.",
            code = """
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    listOf("Ana", "Bruno", "Carla").forEach { name ->
                        InputChip(
                            text = name,
                            selected = false,
                            leadingIcon = icon("person"),
                            trailingIcon = icon("close", size = 18),
                            events = { DisplaySnackbar(trigger = EventTriggers.onTrailingIconClick(), message = "Removed ${'$'}name") }
                        )
                    }
                }
            """,
            demo = {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    listOf("Ana", "Bruno", "Carla").forEach { name ->
                        InputChip(
                            text = name,
                            selected = false,
                            leadingIcon = icon("person"),
                            trailingIcon = icon("close", size = 18),
                            events = { toast(EventTriggers.onTrailingIconClick(), "Removed $name") }
                        )
                    }
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("FilterChip", "Chips that filter"),
        tileRelation("SuggestionChip", "Chips that suggest"),
        tileRelation("TextField", "Where the items are typed"),
    ),
)

private fun suggestionChipEditorial() = ShowroomEditorial(
    summary = "A dynamic hint the user can accept with one tap: a reply, a query or a next step.",
    use = listOf(
        "Smart replies under a message.",
        "Search or prompt suggestions.",
        "Suggestions that change with context.",
    ),
    avoid = listOf(
        "The action is fixed and always shown: use AssistChip.",
        "The chip keeps a state: use FilterChip.",
        "There are many suggestions: use a list.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Smart replies",
            scenario = "Three suggested replies appear under a message. Tapping one fills the reply line, as a chat app would.",
            code = """
                SimpleText(id = "reply_line", text = "Reply: ")
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    SuggestionChip(text = "Sounds good", events = { UpdateTiles(trigger = EventTriggers.onClick(), updates = { /* text = Reply: Sounds good */ }) })
                    SuggestionChip(text = "Can we move it?", events = { UpdateTiles(trigger = EventTriggers.onClick(), updates = { /* text = Reply: Can we move it? */ }) })
                    SuggestionChip(text = "Thanks!", events = { UpdateTiles(trigger = EventTriggers.onClick(), updates = { /* text = Reply: Thanks! */ }) })
                }
            """,
            demo = {
                SimpleText(id = "reply_line_demo", text = "Reply: ", typography = typographyBodyMedium())
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                    listOf("Sounds good", "Can we move it?", "Thanks!").forEach { reply ->
                        SuggestionChip(
                            text = reply,
                            events = { setText(EventTriggers.onClick(), "reply_line_demo", "Reply: $reply") }
                        )
                    }
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("AssistChip", "Fixed contextual actions"),
        tileRelation("TextField", "Where the reply is edited"),
        tileRelation("FilterChip", "Chips that filter"),
    ),
)

private fun checkboxEditorial() = ShowroomEditorial(
    summary = "A box the user ticks. The standard control for accepting terms and choosing several items from a list.",
    use = listOf(
        "Accepting terms before continuing.",
        "Selecting several items from a list.",
        "An option that is saved only when the form is submitted.",
    ),
    avoid = listOf(
        "The change applies immediately, like a setting: use Switch.",
        "Exactly one option is allowed: use RadioButton.",
        "A parent controls many children: use TriStateCheckbox.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Terms of service gate",
            scenario = "Continue starts disabled. Ticking the box enables it and clearing the box disables it again, all through events on the server-built screen.",
            code = """
                Row(alignment = alignVerticallyToCenter()) {
                    Checkbox(
                        checked = false,
                        events = {
                            UpdateTiles(trigger = EventTriggers.onCheck(), updates = { update("continue_btn", inlineTileUpdateData("enabled" to true)) })
                            UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { update("continue_btn", inlineTileUpdateData("enabled" to false)) })
                        }
                    )
                    SimpleText(text = "I accept the terms of service")
                }
                Button(id = "continue_btn", text = "Continue", enabled = false)
            """,
            demo = {
                Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                    Checkbox(
                        checked = false,
                        events = {
                            setTileField(EventTriggers.onCheck(), "continue_btn_demo", "enabled", true)
                            setTileField(EventTriggers.onUncheck(), "continue_btn_demo", "enabled", false)
                        }
                    )
                    SimpleText(text = "I accept the terms of service", typography = typographyBodyMedium())
                }
                Button(id = "continue_btn_demo", text = "Continue", enabled = false)
            }
        ),
    ),
    related = listOf(
        tileRelation("TriStateCheckbox", "Parent of a group"),
        tileRelation("Switch", "Immediate on and off"),
        tileRelation("RadioButton", "Exactly one option"),
        eventRelation("UpdateTiles", "Enable the button"),
    ),
)

private fun switchEditorial() = ShowroomEditorial(
    summary = "An on and off setting that takes effect immediately.",
    use = listOf(
        "Settings that apply at once, such as notifications or airplane mode.",
        "A single binary preference.",
        "The state is easy to read from the thumb position.",
    ),
    avoid = listOf(
        "The choice is confirmed later with a Submit button: use Checkbox.",
        "More than two options: use RadioButton or a dropdown.",
        "The control needs a label shaped like a button: use ToggleButton.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Notification settings",
            scenario = "A switch turns notifications on or off. The status line mirrors the state through the check triggers.",
            code = """
                Row(alignment = alignVerticallyToCenter()) {
                    SimpleText(text = "Push notifications")
                    Switch(
                        checked = true,
                        thumbIcon = icon("check", size = 16),
                        events = {
                            UpdateTiles(trigger = EventTriggers.onCheck(), updates = { /* text = Notifications on */ })
                            UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { /* text = Notifications off */ })
                        }
                    )
                }
            """,
            demo = {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                    SimpleText(id = "switch_status_demo", text = "Push notifications: on", typography = typographyBodyMedium())
                    Switch(
                        checked = true,
                        thumbIcon = icon("check", size = 16),
                        events = {
                            setText(EventTriggers.onCheck(), "switch_status_demo", "Push notifications: on")
                            setText(EventTriggers.onUncheck(), "switch_status_demo", "Push notifications: off")
                        }
                    )
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("Checkbox", "Choice saved on submit"),
        tileRelation("ToggleButton", "Toggle with a button look"),
        tileRelation("RadioButton", "Exactly one option"),
    ),
)

private fun sliderEditorial() = ShowroomEditorial(
    summary = "Pick a value along a track. It reports every change while dragging and once more when the user lets go.",
    use = listOf(
        "Volume, brightness and other continuous values.",
        "A value where the exact number matters less than the position.",
        "Instant feedback while dragging.",
    ),
    avoid = listOf(
        "An exact number must be typed: use TextField.",
        "Selecting a range: use RangeSlider.",
        "A handful of fixed choices: use a segmented button.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Volume control with a live label",
            scenario = "The label follows the thumb while dragging, using the value that arrives as incoming data. The slow work, saving, waits for the finished trigger.",
            code = """
                SimpleText(id = "volume_label", text = "Volume: 40%")
                Slider(
                    value = 0.4f,
                    valueRange = floatRange(0f, 1f),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onValueChanged(),
                            updates = { update("volume_label", mappedIncomingTileUpdateData("text" to "Volume: <||>")) }
                        )
                        DisplaySnackbar(trigger = EventTriggers.onValueChangeFinished(), message = "Volume saved")
                    }
                )
            """,
            demo = {
                SimpleText(id = "volume_label_demo", text = "Volume: 0.4", typography = typographyBodyMedium())
                Slider(
                    value = 0.4f,
                    valueRange = floatRange(0f, 1f),
                    style = fullWidth,
                    events = {
                        setTextFromIncoming(EventTriggers.onValueChanged(), "volume_label_demo", "Volume: <||>")
                        toast(EventTriggers.onValueChangeFinished(), "Volume saved")
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("RangeSlider", "Two thumbs"),
        tileRelation("LinearProgressIndicator", "Read-only progress"),
        tileRelation("TextField", "Exact entry"),
    ),
)

private fun rangeSliderEditorial() = ShowroomEditorial(
    summary = "Choose a start and an end on the same track, such as a price or time window.",
    use = listOf(
        "Price, date or duration ranges in filters.",
        "A minimum and a maximum belong together.",
        "Direct manipulation matters more than exact numbers.",
    ),
    avoid = listOf(
        "A single value: use Slider.",
        "Exact bounds must be typed: use two TextFields.",
        "Calendar dates: use DateRangePicker.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Price filter",
            scenario = "A shopper narrows results between two prices. The expensive work, reloading results, runs only when the user lets go.",
            code = """
                RangeSlider(
                    value = floatRange(20f, 80f),
                    valueRange = floatRange(0f, 100f),
                    events = {
                        DisplaySnackbar(trigger = EventTriggers.onValueChangeFinished(), message = "Applying the price filter")
                    }
                )
            """,
            demo = {
                SimpleText(text = "Price range", typography = typographyBodyMedium())
                RangeSlider(
                    value = floatRange(20f, 80f),
                    valueRange = floatRange(0f, 100f),
                    style = fullWidth,
                    events = { toast(EventTriggers.onValueChangeFinished(), "Applying the price filter") }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("Slider", "Single value"),
        tileRelation("DateRangePicker", "A range of dates"),
        tileRelation("FilterChip", "Discrete filters"),
    ),
)

private fun triStateEditorial() = ShowroomEditorial(
    summary = "A checkbox with a third state, indeterminate, for a parent that stands for a group of children.",
    use = listOf(
        "A Select all control over a list.",
        "A parent whose state summarizes its children.",
        "You need the partly selected look.",
    ),
    avoid = listOf(
        "There are no children: use Checkbox.",
        "The setting applies immediately: use Switch.",
        "One of several: use RadioButton.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Select all notifications",
            scenario = "The parent starts indeterminate. Checking or clearing it sets both children, written as events on the server screen.",
            code = """
                TriStateCheckbox(
                    state = toggleableIndeterminate(),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onCheck(), updates = { /* children checked = true */ })
                        UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { /* children checked = false */ })
                    }
                )
                Checkbox(id = "email_opt", checked = true)
                Checkbox(id = "push_opt", checked = false)
            """,
            demo = {
                Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                    TriStateCheckbox(
                        state = toggleableIndeterminate(),
                        events = {
                            setTileField(EventTriggers.onCheck(), "tri_email", "checked", true)
                            setTileField(EventTriggers.onCheck(), "tri_push", "checked", true)
                            setTileField(EventTriggers.onUncheck(), "tri_email", "checked", false)
                            setTileField(EventTriggers.onUncheck(), "tri_push", "checked", false)
                        }
                    )
                    SimpleText(text = "All notifications", typography = typographyBodyMedium())
                }
                Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                    Checkbox(id = "tri_email", checked = true)
                    SimpleText(text = "Email", typography = typographyBodyMedium())
                }
                Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                    Checkbox(id = "tri_push", checked = false)
                    SimpleText(text = "Push", typography = typographyBodyMedium())
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("Checkbox", "A single option"),
        tileRelation("Switch", "Immediate setting"),
        eventRelation("UpdateTiles", "Update the children"),
    ),
)

private fun radioEditorial() = ShowroomEditorial(
    summary = "Choose exactly one option from a short, visible list.",
    use = listOf(
        "Two to five options the user should compare side by side.",
        "Plans, shipping methods or other exclusive choices.",
        "All the options must stay visible.",
    ),
    avoid = listOf(
        "More options than fit: use DropdownList.",
        "Several options may apply: use Checkbox.",
        "An on and off setting: use Switch.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Choose a plan",
            scenario = "Radio buttons share a groupId, so selecting one clears the others. Only the button that becomes selected fires OnSelect.",
            code = """
                SimpleText(id = "plan_label", text = "Plan: Free")
                Row { RadioButton(selected = true, groupId = "plan", events = { UpdateTiles(trigger = EventTriggers.onSelect(), updates = { /* Plan: Free */ }) }); SimpleText(text = "Free") }
                Row { RadioButton(selected = false, groupId = "plan", events = { UpdateTiles(trigger = EventTriggers.onSelect(), updates = { /* Plan: Pro */ }) }); SimpleText(text = "Pro") }
            """,
            demo = {
                SimpleText(id = "plan_label_demo", text = "Plan: Free", typography = typographyBodyMedium())
                listOf("Free", "Pro", "Team").forEachIndexed { index, plan ->
                    Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4)) {
                        RadioButton(
                            selected = index == 0,
                            groupId = "plan_demo",
                            events = { setText(EventTriggers.onSelect(), "plan_label_demo", "Plan: $plan") }
                        )
                        SimpleText(text = plan, typography = typographyBodyMedium())
                    }
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("DropdownList", "A longer list of options"),
        tileRelation("Checkbox", "Several options"),
        tileRelation("SingleChoiceSegmentedButtonRow", "Exclusive options as segments"),
    ),
)

private fun dropdownEditorial() = ShowroomEditorial(
    summary = "Pick one option from a menu that opens under the field. Good for long lists in a small space.",
    use = listOf(
        "Choosing from more than five options.",
        "Countries, categories or statuses.",
        "The list should not take room until needed.",
    ),
    avoid = listOf(
        "Two to five options: use RadioButton so they stay visible.",
        "Free text: use TextField.",
        "Choosing several: use FilterChip or Checkbox.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Country selector",
            scenario = "A labeled outlined field with icons on the options. Picking an item carries its id, and each option has its own trigger.",
            code = """
                DropdownList(
                    label = "Country",
                    kind = outlinedDropdownList(),
                    selectedOptionId = "br",
                    options = listOf(
                        selectOption("br", "Brazil", leadingIcon = icon("flag")),
                        selectOption("us", "United States", leadingIcon = icon("flag")),
                        selectOption("pt", "Portugal", leadingIcon = icon("flag")),
                    ),
                    events = {
                        DisplaySnackbar(trigger = EventTriggers.onDropdownListItemSelected("us"), message = "Shipping from the US")
                    }
                )
            """,
            demo = {
                DropdownList(
                    label = "Country",
                    selectedOptionId = "br",
                    options = listOf(
                        selectOption("br", "Brazil", leadingIcon = icon("flag")),
                        selectOption("us", "United States", leadingIcon = icon("flag")),
                        selectOption("pt", "Portugal", leadingIcon = icon("flag")),
                    ),
                    style = fullWidth,
                    events = {
                        toast(EventTriggers.onDropdownListItemSelected("br"), "Shipping from Brazil")
                        toast(EventTriggers.onDropdownListItemSelected("us"), "Shipping from the US")
                        toast(EventTriggers.onDropdownListItemSelected("pt"), "Shipping from Portugal")
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("RadioButton", "Short exclusive lists"),
        tileRelation("TextField", "Free text"),
        tileRelation("Menu", "A list of actions"),
    ),
)

private fun datePickerEditorial() = ShowroomEditorial(
    summary = "A field that opens a calendar dialog and returns the chosen date.",
    use = listOf(
        "Birthdays, deadlines and bookings.",
        "The date must be valid, not typed.",
        "You want the platform's calendar UI.",
    ),
    avoid = listOf(
        "A start and an end: use DateRangePicker.",
        "A time of day: use TimePicker.",
        "A date a few days away: use chips.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Choose a departure date",
            scenario = "The picked date arrives as an ISO string in the incoming data, so the label can quote it without any custom code.",
            code = """
                SimpleText(id = "departure_label", text = "Pick a departure date")
                DatePicker(
                    label = "Departure",
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onDateSelected(),
                            updates = { update("departure_label", mappedIncomingTileUpdateData("text" to "Departing on <||>")) }
                        )
                    }
                )
            """,
            demo = {
                SimpleText(id = "departure_label_demo", text = "Pick a departure date", typography = typographyBodyMedium())
                DatePicker(
                    label = "Departure",
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    style = fullWidth,
                    events = { setTextFromIncoming(EventTriggers.onDateSelected(), "departure_label_demo", "Departing on <||>") }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("DateRangePicker", "A start and an end"),
        tileRelation("TimePicker", "A time of day"),
        tileRelation("TextField", "Typed input"),
    ),
)

private fun timePickerEditorial() = ShowroomEditorial(
    summary = "A field that opens a clock dialog and returns the chosen time.",
    use = listOf(
        "Reminders, alarms and appointments.",
        "A time must be valid.",
        "Switching between 12 and 24 hour formats.",
    ),
    avoid = listOf(
        "Typing the time directly: use TimeInput.",
        "A date: use DatePicker.",
        "A duration: use Slider.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Set a reminder",
            scenario = "Confirming the dialog sends the ISO time as incoming data and the label shows it.",
            code = """
                SimpleText(id = "reminder_label", text = "No reminder set")
                TimePicker(
                    label = "Reminder",
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    is24Hour = false,
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onTimeSelected(),
                            updates = { update("reminder_label", mappedIncomingTileUpdateData("text" to "Reminder at <||>")) }
                        )
                    }
                )
            """,
            demo = {
                SimpleText(id = "reminder_label_demo", text = "No reminder set", typography = typographyBodyMedium())
                TimePicker(
                    label = "Reminder",
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    is24Hour = false,
                    style = fullWidth,
                    events = { setTextFromIncoming(EventTriggers.onTimeSelected(), "reminder_label_demo", "Reminder at <||>") }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("TimeInput", "Typing the time"),
        tileRelation("DatePicker", "A date"),
        tileRelation("Switch", "Enable the reminder"),
    ),
)

private fun textFieldEditorial() = ShowroomEditorial(
    summary = "Free text entry with a label, a placeholder, validation states and keyboard actions.",
    use = listOf(
        "Names, emails, passwords, search and messages.",
        "You need keyboard actions like Done or Search.",
        "The value must be sent to the server.",
    ),
    avoid = listOf(
        "A fixed list of choices: use DropdownList or RadioButton.",
        "A date or time: use DatePicker or TimePicker.",
        "Read-only text: use SimpleText.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Greeting that follows the input",
            scenario = "Each keystroke fires OnTextChanged with the new text as incoming data, which the greeting quotes live.",
            code = """
                SimpleText(id = "greeting", text = "Hello!")
                TextField(
                    label = "Your name",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onTextChanged(),
                            updates = { update("greeting", mappedIncomingTileUpdateData("text" to "Hello, <||>!")) }
                        )
                    }
                )
            """,
            demo = {
                SimpleText(id = "greeting_demo", text = "Hello!", typography = typographyBodyMedium())
                TextField(
                    label = "Your name",
                    style = fullWidth,
                    events = { setTextFromIncoming(EventTriggers.onTextChanged(), "greeting_demo", "Hello, <||>!") }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("DropdownList", "A fixed list"),
        tileRelation("SuggestionChip", "Suggested values"),
        eventRelation("SendNetworkRequest", "Submit the value"),
    ),
)

private fun dateRangePickerEditorial() = ShowroomEditorial(
    summary = "An inline calendar for choosing a start and an end date.",
    use = listOf(
        "Hotel stays, reports and time-off requests.",
        "The user needs to see the whole range.",
        "There is room for an inline calendar.",
    ),
    avoid = listOf(
        "A single date: use DatePicker.",
        "Space is tight: open a dialog with DatePicker.",
        "A numeric range: use RangeSlider.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Book a stay",
            scenario = "The picker reports the range every time the selection changes, so the server can price the stay as the user selects.",
            code = """
                DateRangePicker(
                    startDate = "2026-03-02",
                    endDate = "2026-03-08",
                    style = { size(width = fillHorizontally(), height = fixedVertically(520)) },
                    events = { DisplaySnackbar(trigger = EventTriggers.onDateRangeSelected(), message = "Range updated") }
                )
            """,
            demo = {
                DateRangePicker(
                    startDate = "2026-03-02",
                    endDate = "2026-03-08",
                    style = { size(width = fillHorizontally(), height = fixedVertically(520)) },
                    events = { toast(EventTriggers.onDateRangeSelected(), "Range updated") }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("DatePicker", "A single date"),
        tileRelation("RangeSlider", "A numeric range"),
        tileRelation("TimePicker", "A time of day"),
    ),
)

private fun timeInputEditorial() = ShowroomEditorial(
    summary = "Type a time directly into hour and minute fields.",
    use = listOf(
        "Keyboard-first entry of a time.",
        "Forms where the time is known to the user.",
        "Compact, inline time entry.",
    ),
    avoid = listOf(
        "The user prefers a clock face: use TimePicker.",
        "A date: use DatePicker.",
        "Any free text: use TextField.",
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Opening hours",
            scenario = "A manager types the opening time. Every change reports the new ISO time as incoming data.",
            code = """
                SimpleText(id = "opening_label", text = "Opens at 14:30")
                TimeInput(
                    time = "14:30",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onTimeSelected(),
                            updates = { update("opening_label", mappedIncomingTileUpdateData("text" to "Opens at <||>")) }
                        )
                    }
                )
            """,
            demo = {
                SimpleText(id = "opening_label_demo", text = "Opens at 14:30", typography = typographyBodyMedium())
                TimeInput(
                    time = "14:30",
                    events = { setTextFromIncoming(EventTriggers.onTimeSelected(), "opening_label_demo", "Opens at <||>") }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("TimePicker", "Clock dialog"),
        tileRelation("DatePicker", "A date"),
        tileRelation("TextField", "Free text"),
    ),
)
