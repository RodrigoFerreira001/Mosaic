package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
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
import dev.catbit.mosaic.server.builder.event.builders.data.incomingData
import dev.catbit.mosaic.server.builder.event.builders.data.isBlank
import dev.catbit.mosaic.server.builder.event.builders.data.isLengthBiggerThanOrEquals
import dev.catbit.mosaic.server.builder.event.builders.data.isNotBlank
import dev.catbit.mosaic.server.builder.event.builders.data.isWeekend
import dev.catbit.mosaic.server.builder.event.builders.data.matchesRegex
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.style.floatRange
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DatePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DateRangePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DropdownList
import dev.catbit.mosaic.server.builder.tile.builders.inputs.RangeSlider
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Slider
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TimeInput
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TimePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardImeActionSend
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardOptions
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypeEmail
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypePassword
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardVisualTransformationPassword
import dev.catbit.mosaic.server.builder.tile.builders.inputs.selectOption
import dev.catbit.mosaic.server.builder.tile.builders.inputs.errorDropdownList
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge

internal fun inputControlsEditorial() = mapOf(
    "Slider" to sliderEditorial(),
    "RangeSlider" to rangeSliderEditorial(),
    "DropdownList" to dropdownEditorial(),
    "DatePicker" to datePickerEditorial(),
    "TimePicker" to timePickerEditorial(),
    "TextField" to textFieldEditorial(),
    "DateRangePicker" to dateRangePickerEditorial(),
    "TimeInput" to timeInputEditorial(),
)

private val wide: dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope.() -> Unit =
    { size(width = fillHorizontally(), height = wrapVertically()) }

private fun range(start: Float, end: Float) = mapOf("start" to start, "end" to end)

private const val SLIDER_TRY_DEFAULT = "Volume: 40.0"

private fun sliderEditorial() = ShowroomEditorial(
    summary = "Pick one number from a range by dragging a thumb. The value follows the finger with no round trip.",
    overview = "Slider holds a single number between the ends of `valueRange`, from 0 to 1 unless you say otherwise. Dragging moves the thumb in " +
        "the client at once, and the tile fires two triggers with the number as incoming data: OnValueChanged on every step of the drag, and " +
        "OnValueChangeFinished once when the user lets go. With `steps` the slider snaps to discrete stops, and with `enabled = false` it " +
        "ignores touch and fires nothing.\n\n" +
        "The split between the two triggers is the whole design. A label that follows the thumb belongs on OnValueChanged, which is cheap. " +
        "Anything that costs something, such as saving, filtering or calling a service, belongs on OnValueChangeFinished, or it runs dozens " +
        "of times per drag. Because a server update of `value` replaces the thumb, a Reset or a Mute button can move it without a gesture.",
    use = listOf(
        "A numeric setting with a natural range: volume, brightness, a budget.",
        "A value where approximate is fine and the feel of dragging matters.",
        "A live readout that follows the thumb, using OnValueChanged.",
        "A costly action that should run once on release, using OnValueChangeFinished.",
    ),
    avoid = listOf(
        "The user needs an exact number: TextField with a numeric keyboard is more precise.",
        "Two ends of a range are needed: RangeSlider.",
        "There are only a few named options: segmented buttons or radio buttons say what each value means.",
        "The value drives a costly call on every step: use OnValueChangeFinished instead of OnValueChanged.",
    ),
    mainDemo = {
        Slider(
            id = "slider_try",
            value = 40f,
            valueRange = floatRange(0f, 100f),
            style = wide,
            events = { setTextFromIncoming(EventTriggers.onValueChanged(), "slider_try_label", "Volume: <||>") }
        )
        SimpleText(id = "slider_try_label", text = SLIDER_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("slider_try", "value", 40f),
                    FieldUpdate("slider_try_label", "text", SLIDER_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Volume with a mute toggle that restores a sensible level",
            scenario = "The label follows the thumb on every step. Mute moves the thumb to zero, disables the slider and says Muted, all in " +
                "one event; unmuting enables the slider and puts it back to 40, so a mute can never leave the slider locked or " +
                "at a value it cannot leave. The slider and the label are patched together in both directions, so they cannot disagree.",
            code = """
                ToggleButton(
                    checked = false,
                    text = "Mute",
                    icon = icon("volume_off"),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onCheck(),
                            updates = {
                                update("volume", inlineTileUpdateData("value" to 0f, "enabled" to false))
                                update("volume_label", inlineTileUpdateData("text" to "Muted"))
                            }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onUncheck(),
                            updates = {
                                update("volume", inlineTileUpdateData("value" to 40f, "enabled" to true))
                                update("volume_label", inlineTileUpdateData("text" to "Volume: 40.0"))
                            }
                        )
                    }
                )
                Slider(
                    id = "volume",
                    value = 40f,
                    valueRange = floatRange(0f, 100f),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onValueChanged(),
                            updates = { update("volume_label", mappedIncomingTileUpdateData("text" to "Volume: <||>")) }
                        )
                    }
                )
                SimpleText(id = "volume_label", text = "Volume: 40.0")
            """,
            demo = {
                ToggleButton(
                    checked = false,
                    text = "Mute",
                    icon = icon("volume_off"),
                    events = {
                        patch(
                            EventTriggers.onCheck(),
                            FieldUpdate("slider_volume", "value", 0f),
                            FieldUpdate("slider_volume", "enabled", false),
                            FieldUpdate("slider_volume_label", "text", "Muted")
                        )
                        patch(
                            EventTriggers.onUncheck(),
                            FieldUpdate("slider_volume", "value", 40f),
                            FieldUpdate("slider_volume", "enabled", true),
                            FieldUpdate("slider_volume_label", "text", "Volume: 40.0")
                        )
                    }
                )
                Slider(
                    id = "slider_volume",
                    value = 40f,
                    valueRange = floatRange(0f, 100f),
                    style = wide,
                    events = { setTextFromIncoming(EventTriggers.onValueChanged(), "slider_volume_label", "Volume: <||>") }
                )
                SimpleText(id = "slider_volume_label", text = "Volume: 40.0", typography = typographyBodyLarge())
            }
        ),
        ShowroomUseCase(
            title = "Budget that applies only when the thumb is released",
            scenario = "Dragging writes the amount live, which is cheap. Releasing runs the expensive part once: the results line says " +
                "Searching, a countdown stands in for the query and the line then says what was found for that budget. Reset moves the " +
                "thumb back to 50 and restores both lines. Using OnValueChangeFinished for the query means one request per drag, not " +
                "one per pixel.",
            code = """
                Slider(
                    id = "budget",
                    value = 50f,
                    valueRange = floatRange(0f, 100f),
                    steps = 9,
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onValueChanged(),
                            updates = { update("budget_label", mappedIncomingTileUpdateData("text" to "Budget: up to <||>")) }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onValueChangeFinished(),
                            updates = { update("budget_results", inlineTileUpdateData("text" to "Searching...")) },
                            events = {
                                StartCountdownTimer(
                                    trigger = EventTriggers.onSuccess(),
                                    timerData = seconds(initial = 2, step = 1),
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onTimeFinish(),
                                            updates = { update("budget_results", inlineTileUpdateData("text" to "12 results in this range")) }
                                        )
                                    }
                                )
                            }
                        )
                    }
                )
                SimpleText(id = "budget_label", text = "Budget: up to 50.0")
                SimpleText(id = "budget_results", text = "Release to search")
            """,
            demo = {
                Slider(
                    id = "slider_budget",
                    value = 50f,
                    valueRange = floatRange(0f, 100f),
                    steps = 9,
                    style = wide,
                    events = {
                        setTextFromIncoming(EventTriggers.onValueChanged(), "slider_budget_label", "Budget: up to <||>")
                        patch(
                            EventTriggers.onValueChangeFinished(),
                            FieldUpdate("slider_budget_results", "text", "Searching..."),
                            events = {
                                afterSeconds(EventTriggers.onSuccess(), 2) {
                                    patch(
                                        EventTriggers.onTimeFinish(),
                                        FieldUpdate("slider_budget_results", "text", "12 results in this range")
                                    )
                                }
                            }
                        )
                    }
                )
                SimpleText(id = "slider_budget_label", text = "Budget: up to 50.0", typography = typographyBodyLarge())
                SimpleText(id = "slider_budget_results", text = "Release to search", typography = typographyBodyLarge())
                Button(
                    text = "Reset",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("slider_budget", "value", 50f),
                            FieldUpdate("slider_budget_label", "text", "Budget: up to 50.0"),
                            FieldUpdate("slider_budget_results", "text", "Release to search")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("RangeSlider", "Two thumbs for a start and an end"),
        tileRelation("TextField", "An exact number typed in"),
        tileRelation("LinearProgressIndicator", "Show a value without editing it"),
        tileRelation("SingleChoiceSegmentedButtonRow", "A few named levels"),
        eventRelation("UpdateTiles", "Move the thumb by patching `value`"),
        eventRelation("GetData", "Read the current value on demand"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "OnValueChanged fires on every step of a drag with the new number as incoming data, and OnValueChangeFinished once on release with " +
                "the final number. Neither fires while `enabled` is false."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Put anything costly on OnValueChangeFinished. A request or a save on OnValueChanged runs on every drag step."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`value` is coerced into `valueRange`. `steps = 4` gives five positions with the ends included, and `null` or 0 is continuous."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Patch the label together with `value` whenever you move the thumb from an event. A patched thumb is not dragged, so the label " +
                "will not follow it by itself."
        ),
    ),
)

private const val RANGE_TRY_DEFAULT = "Range: 20 to 80"

private fun rangeSliderEditorial() = ShowroomEditorial(
    summary = "Pick a start and an end with two thumbs and an active track between them.",
    overview = "RangeSlider is a Slider with two thumbs. `value` is a start and an end made with `floatRange(start, end)`, both coerced into " +
        "`valueRange`, and the tile fires the same two triggers: OnValueChanged on every step and OnValueChangeFinished on release, now with " +
        "the range as a list of two numbers, start first, as incoming data. The client keeps the thumbs, so the interface never waits.\n\n" +
        "It suits every filter that is an interval: price, age, duration. The patterns are the Slider's, with one difference in the " +
        "reset: a patch of `value` takes a start and an end together, so Any price, Reset and a preset such as Under 50 are each a single " +
        "event that moves both thumbs and rewrites the readout in the same step.",
    use = listOf(
        "An interval filter such as price, age, duration or distance.",
        "Presets that move both ends at once, such as Under 50 or Any price.",
        "A live readout of both ends using OnValueChanged.",
        "A costly query that should run once on release.",
    ),
    avoid = listOf(
        "Only one number is needed: Slider.",
        "The ends must be exact: two TextFields are more precise.",
        "The two ends have different meanings, such as a minimum and a maximum with separate rules.",
        "There are only named ranges: segmented buttons.",
    ),
    mainDemo = {
        RangeSlider(
            id = "range_try",
            value = floatRange(20f, 80f),
            valueRange = floatRange(0f, 100f),
            style = wide,
            events = { setTextFromIncoming(EventTriggers.onValueChanged(), "range_try_label", "Range: <||>") }
        )
        SimpleText(id = "range_try_label", text = RANGE_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("range_try", "value", range(20f, 80f)),
                    FieldUpdate("range_try_label", "text", RANGE_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Price filter with presets and a release-time query",
            scenario = "The readout follows both thumbs while dragging and the query runs once on release. Under 50 and Any price are presets " +
                "that patch both ends and the readout together, so a preset and a drag always agree. A single reset path, Any price, " +
                "returns the filter to its widest state from anywhere.",
            code = """
                RangeSlider(
                    id = "price",
                    value = floatRange(0f, 100f),
                    valueRange = floatRange(0f, 100f),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onValueChanged(),
                            updates = { update("price_label", mappedIncomingTileUpdateData("text" to "Price: <||>")) }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onValueChangeFinished(),
                            updates = { update("price_results", inlineTileUpdateData("text" to "Filter applied")) }
                        )
                    }
                )
                Button(
                    text = "Under 50",
                    buttonType = outlinedButton(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("price", inlineTileUpdateData("value" to mapOf("start" to 0f, "end" to 50f)))
                                update("price_label", inlineTileUpdateData("text" to "Price: under 50"))
                            }
                        )
                    }
                )
            """,
            demo = {
                RangeSlider(
                    id = "range_price",
                    value = floatRange(0f, 100f),
                    valueRange = floatRange(0f, 100f),
                    style = wide,
                    events = {
                        setTextFromIncoming(EventTriggers.onValueChanged(), "range_price_label", "Price: <||>")
                        setText(EventTriggers.onValueChangeFinished(), "range_price_results", "Filter applied")
                    }
                )
                SimpleText(id = "range_price_label", text = "Price: any", typography = typographyBodyLarge())
                SimpleText(id = "range_price_results", text = "Drag to filter", typography = typographyBodyLarge())
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        text = "Under 50",
                        buttonType = outlinedButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("range_price", "value", range(0f, 50f)),
                                FieldUpdate("range_price_label", "text", "Price: under 50"),
                                FieldUpdate("range_price_results", "text", "Filter applied")
                            )
                        }
                    )
                    Button(
                        text = "Any price",
                        buttonType = textButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("range_price", "value", range(0f, 100f)),
                                FieldUpdate("range_price_label", "text", "Price: any"),
                                FieldUpdate("range_price_results", "text", "Drag to filter")
                            )
                        }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Age range that can be locked while it is being applied",
            scenario = "A recommendations screen filters by age. Releasing a thumb disables the slider and writes Updating, a countdown stands " +
                "in for the request and, when it ends, the slider is enabled again with the result line updated. The lock means a second " +
                "drag cannot start before the first result lands. A Reset button restores the range to 18 to 65 and the line to its start.",
            code = """
                RangeSlider(
                    id = "age",
                    value = floatRange(18f, 65f),
                    valueRange = floatRange(0f, 100f),
                    steps = 99,
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onValueChangeFinished(),
                            updates = {
                                update("age", inlineTileUpdateData("enabled" to false))
                                update("age_line", inlineTileUpdateData("text" to "Updating..."))
                            },
                            events = {
                                StartCountdownTimer(
                                    trigger = EventTriggers.onSuccess(),
                                    timerData = seconds(initial = 2, step = 1),
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onTimeFinish(),
                                            updates = {
                                                update("age", inlineTileUpdateData("enabled" to true))
                                                update("age_line", inlineTileUpdateData("text" to "Recommendations updated"))
                                            }
                                        )
                                    }
                                )
                            }
                        )
                    }
                )
                SimpleText(id = "age_line", text = "Ages 18 to 65")
            """,
            demo = {
                RangeSlider(
                    id = "range_age",
                    value = floatRange(18f, 65f),
                    valueRange = floatRange(0f, 100f),
                    steps = 99,
                    style = wide,
                    events = {
                        patch(
                            EventTriggers.onValueChangeFinished(),
                            FieldUpdate("range_age", "enabled", false),
                            FieldUpdate("range_age_line", "text", "Updating..."),
                            events = {
                                afterSeconds(EventTriggers.onSuccess(), 2) {
                                    patch(
                                        EventTriggers.onTimeFinish(),
                                        FieldUpdate("range_age", "enabled", true),
                                        FieldUpdate("range_age_line", "text", "Recommendations updated")
                                    )
                                }
                            }
                        )
                    }
                )
                SimpleText(id = "range_age_line", text = "Ages 18 to 65", typography = typographyBodyLarge())
                Button(
                    text = "Reset",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("range_age", "value", range(18f, 65f)),
                            FieldUpdate("range_age", "enabled", true),
                            FieldUpdate("range_age_line", "text", "Ages 18 to 65")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("Slider", "A single number"),
        tileRelation("TextField", "Exact values typed in"),
        tileRelation("DateRangePicker", "An interval of dates"),
        tileRelation("FilterChip", "Presets as chips"),
        eventRelation("UpdateTiles", "Move both thumbs with one patch of `value`"),
        eventRelation("EvaluateData", "Branch on the range that arrives"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The incoming data of both triggers is a list of two numbers, start first. The holder exposes the same list under the tile's id."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "`value` is a start and an end together, so a preset is one patch that moves both thumbs, as `{ start, end }`."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "A patched range does not fire the drag triggers, so write any readout in the same UpdateTiles."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`valueRange`, `steps` and `enabled` mean what they mean on Slider. `colors` is the same `sliderColors(...)` schema."
        ),
    ),
)

private const val DROPDOWN_TRY_DEFAULT = "Shipping from Brazil"

private fun dropdownEditorial() = ShowroomEditorial(
    summary = "Pick one option from a list that stays hidden until the field is tapped, with a label, helper text and an error state.",
    overview = "DropdownList is an exposed dropdown menu: a read-only field that shows the selected option's label, and a menu with every entry " +
        "of `options`. The field is the Material 3 text field in its filled or outlined form, so it takes the same label, placeholder, " +
        "supporting text and error state, and the menu and its items have their own `menu...` and `item...` parameters. Each option has an " +
        "id, a label and optional icons, and choosing one fires OnDropdownListItemSelected for that id: listen with `onDropdownListItemSelected(id)`, one event per option. It carries no incoming data. OnDropdownListOpen and " +
        "OnDropdownListClose fire around it, and selecting and closing happen in the client.\n\n" +
        "It is the control for a long list of mutually exclusive options in a small space, and a form field that can be wrong. The error " +
        "state is the part to design: a required dropdown starts on a placeholder and in error, becomes valid the moment something is chosen, and " +
        "goes back to the start on Reset. `selectedOptionId` must match one of the options, so a required field starts on a placeholder option such as `none`.",
    use = listOf(
        "One of many options, such as a country, a time zone or a category.",
        "A form field that is required and must show an error until it is filled.",
        "A choice with icons or a short label per option.",
        "A selection that other tiles react to through OnDropdownListItemSelected.",
    ),
    avoid = listOf(
        "Two to four options: segmented buttons or radio buttons show them all at once.",
        "The user may pick several: FilterChip or checkboxes.",
        "The user needs to type to search a very long list: a TextField with suggestions.",
        "The options change from one response to the next: send a new tile, since `options` is part of the tile.",
    ),
    mainDemo = {
        DropdownList(
            id = "dropdown_try",
            label = "Ship from",
            selectedOptionId = "br",
            style = wide,
            options = listOf(
                selectOption("br", "Brazil", leadingIcon = icon("flag")),
                selectOption("us", "United States", leadingIcon = icon("flag")),
                selectOption("pt", "Portugal", leadingIcon = icon("flag")),
            ),
            events = {
                setText(EventTriggers.onDropdownListItemSelected("br"), "dropdown_try_label", "Shipping from Brazil")
                setText(EventTriggers.onDropdownListItemSelected("us"), "dropdown_try_label", "Shipping from the United States")
                setText(EventTriggers.onDropdownListItemSelected("pt"), "dropdown_try_label", "Shipping from Portugal")
            }
        )
        SimpleText(id = "dropdown_try_label", text = DROPDOWN_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("dropdown_try", "selectedOptionId", "br"),
                    FieldUpdate("dropdown_try_label", "text", DROPDOWN_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Required field that starts in error and clears itself",
            scenario = "A checkout asks for the country. The dropdown starts on a Select a country placeholder option and in error with the helper Choose a country, and Continue " +
                "is disabled. Choosing an option switches the field to normal, clears the helper and enables Continue. Clear selection " +
                "puts the field back to the placeholder and the error state and disables Continue again, so the form is valid exactly when something is chosen.",
            code = """
                DropdownList(
                    id = "country",
                    label = "Country",
                    selectedOptionId = "none",
                    state = errorDropdownList(),
                    supportingText = "Choose a country",
                    options = listOf(selectOption("none", "Select a country"), selectOption("br", "Brazil"), selectOption("us", "United States"), selectOption("pt", "Portugal")),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onDropdownListItemSelected("br"),
                            updates = {
                                update("country", inlineTileUpdateData("state" to "NORMAL", "supportingText" to ""))
                                update("country_continue", inlineTileUpdateData("enabled" to true))
                            }
                        )
                        // us and pt repeat the same update
                    }
                )
                Button(id = "country_continue", text = "Continue", enabled = false)
            """,
            demo = {
                val options = listOf("br" to "Brazil", "us" to "United States", "pt" to "Portugal")
                DropdownList(
                    id = "dropdown_country",
                    label = "Country",
                    selectedOptionId = "none",
                    state = errorDropdownList(),
                    supportingText = "Choose a country",
                    style = wide,
                    options = listOf(selectOption("none", "Select a country")) + options.map { selectOption(it.first, it.second) },
                    events = {
                        options.forEach { (id, _) ->
                            patch(
                                EventTriggers.onDropdownListItemSelected(id),
                                FieldUpdate("dropdown_country", "state", "NORMAL"),
                                FieldUpdate("dropdown_country", "supportingText", ""),
                                FieldUpdate("dropdown_continue", "enabled", true)
                            )
                        }
                    }
                )
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(id = "dropdown_continue", text = "Continue", enabled = false, events = { toast(EventTriggers.onClick(), "Continuing") })
                    Button(
                        text = "Clear selection",
                        buttonType = textButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("dropdown_country", "selectedOptionId", "none"),
                                FieldUpdate("dropdown_country", "state", "ERROR"),
                                FieldUpdate("dropdown_country", "supportingText", "Choose a country"),
                                FieldUpdate("dropdown_continue", "enabled", false)
                            )
                        }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Delivery slot that locks once confirmed",
            scenario = "Three delivery windows feed a summary line. Confirm writes the slot as final and disables the dropdown and the button, " +
                "so it cannot change after it was confirmed. Change slot enables both again and restores the default window. " +
                "The state is the same before and after every cycle.",
            code = """
                DropdownList(
                    id = "slot",
                    label = "Delivery window",
                    selectedOptionId = "morning",
                    options = listOf(selectOption("morning", "Morning"), selectOption("afternoon", "Afternoon"), selectOption("evening", "Evening")),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onDropdownListItemSelected("afternoon"), updates = { update("slot_line", inlineTileUpdateData("text" to "Afternoon selected")) })
                        // morning and evening repeat the line
                    }
                )
                Button(
                    id = "slot_confirm",
                    text = "Confirm",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("slot", inlineTileUpdateData("enabled" to false))
                                update("slot_confirm", inlineTileUpdateData("enabled" to false))
                                update("slot_line", inlineTileUpdateData("text" to "Slot confirmed"))
                            }
                        )
                    }
                )
            """,
            demo = {
                val slots = listOf("morning" to "Morning", "afternoon" to "Afternoon", "evening" to "Evening")
                DropdownList(
                    id = "dropdown_slot",
                    label = "Delivery window",
                    selectedOptionId = "morning",
                    style = wide,
                    options = slots.map { selectOption(it.first, it.second) },
                    events = {
                        slots.forEach { (id, name) ->
                            setText(EventTriggers.onDropdownListItemSelected(id), "dropdown_slot_line", "$name selected")
                        }
                    }
                )
                SimpleText(id = "dropdown_slot_line", text = "Morning selected", typography = typographyBodyLarge())
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        id = "dropdown_slot_confirm",
                        text = "Confirm",
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("dropdown_slot", "enabled", false),
                                FieldUpdate("dropdown_slot_confirm", "enabled", false),
                                FieldUpdate("dropdown_slot_line", "text", "Slot confirmed")
                            )
                        }
                    )
                    Button(
                        text = "Change slot",
                        buttonType = outlinedButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("dropdown_slot", "enabled", true),
                                FieldUpdate("dropdown_slot", "selectedOptionId", "morning"),
                                FieldUpdate("dropdown_slot_confirm", "enabled", true),
                                FieldUpdate("dropdown_slot_line", "text", "Morning selected")
                            )
                        }
                    )
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("TextField", "The field the anchor is built from"),
        tileRelation("RadioButton", "A few options shown at once"),
        tileRelation("SingleChoiceSegmentedButtonRow", "Compact exclusive choice"),
        tileRelation("Menu", "Actions rather than a selection"),
        eventRelation("UpdateTiles", "Set `selectedOptionId`, `state` and `supportingText`"),
        eventRelation("EvaluateData", "Branch on the id that was chosen"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The triggers fire in order: OnDropdownListOpen when the anchor is tapped, OnDropdownListItemSelected for the picked id, then " +
                "OnDropdownListClose, which fires whenever the menu closes, including by tapping outside it."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "`selectedOptionId` must match the id of one of the options, or the builder rejects the tile. Start a required field on a " +
                "placeholder option such as \"none\" and treat that id as not chosen."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Clearing a field means clearing its error as well. Patch `state` and `supportingText` with the selection, and do it in both " +
                "directions, or the field says Choose a country next to a country."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`kind` is outlined by default. The anchor keeps the TextField names (`label`, `placeholder`, `shape`, `colors`), the menu takes " +
                "the `menu...` fields and each item the `item...` fields."
        ),
    ),
)

private const val DATE_TRY_DEFAULT = "No date chosen"

private fun datePickerEditorial() = ShowroomEditorial(
    summary = "A read-only field that opens a calendar dialog and returns the chosen date as an ISO string.",
    overview = "DatePicker shows a text field with a calendar icon, and tapping it opens a Material 3 date dialog. The field cannot be typed " +
        "in. The date is always an ISO `yyyy-MM-dd` string, both in `selectedDate` and in the incoming data of OnDateSelected, which fires " +
        "only when the confirm button is pressed. OnDatePickerOpen and OnDatePickerClose fire around the dialog, and Close fires on every " +
        "way out, including cancel, so only OnDateSelected means that a date was chosen. The confirm button is disabled until a date is " +
        "picked, so a confirmation always carries a date.\n\n" +
        "Because the value is a plain ISO string, EvaluateData can reason about it with the date operations: before, after, equal, weekday and " +
        "weekend. That makes the server the place for business rules, such as No delivery on weekends, written as one branch with an error " +
        "state on the field, since the client's selectable-dates predicate cannot be serialized.",
    use = listOf(
        "A single date such as a birthday, a deadline or a delivery day.",
        "A date that business rules must validate, with the error state on the field.",
        "A start date that unlocks a dependent field, such as a return date.",
        "A year range limited with `yearRange`.",
    ),
    avoid = listOf(
        "The user needs a start and an end: DateRangePicker or two linked DatePickers.",
        "The date is typed by hand: a TextField with a mask.",
        "A date and a time together: pair DatePicker with TimePicker.",
        "A date rule that depends on selectable days: it cannot be serialized, so validate on the server after the selection.",
    ),
    mainDemo = {
        DatePicker(
            id = "date_try",
            label = "Departure",
            confirmLabel = "OK",
            cancelLabel = "Cancel",
            style = wide,
            events = { setTextFromIncoming(EventTriggers.onDateSelected(), "date_try_label", "Departing on <||>") }
        )
        SimpleText(id = "date_try_label", text = DATE_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("date_try", "selectedDate", ""),
                    FieldUpdate("date_try_label", "text", DATE_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Delivery date that rejects weekends",
            scenario = "A store delivers only on weekdays. The date the user confirms goes into EvaluateData with the isWeekend operation: on a " +
                "weekend the field turns to its error state with a helper that says why and the Schedule button stays disabled; on a weekday " +
                "the error clears, the helper confirms the day and Schedule is enabled. Because both branches rewrite the field and the " +
                "button, choosing a weekday after a weekend recovers fully, and Reset restores the empty start.",
            code = """
                DatePicker(
                    id = "delivery_date",
                    label = "Delivery date",
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    events = {
                        EvaluateData(
                            trigger = EventTriggers.onDateSelected(),
                            expression = incomingData().isWeekend(),
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onSuccess(),
                                    updates = {
                                        update("delivery_date", inlineTileUpdateData("state" to "ERROR", "supportingText" to "We do not deliver on weekends"))
                                        update("delivery_schedule", inlineTileUpdateData("enabled" to false))
                                    }
                                )
                                UpdateTiles(
                                    trigger = EventTriggers.onFailure(),
                                    updates = {
                                        update("delivery_date", inlineTileUpdateData("state" to "NORMAL", "supportingText" to "Delivery on a weekday"))
                                        update("delivery_schedule", inlineTileUpdateData("enabled" to true))
                                    }
                                )
                            }
                        )
                    }
                )
                Button(id = "delivery_schedule", text = "Schedule delivery", enabled = false)
            """,
            demo = {
                DatePicker(
                    id = "date_delivery",
                    label = "Delivery date",
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    style = wide,
                    events = {
                        EvaluateData(
                            trigger = EventTriggers.onDateSelected(),
                            expression = incomingData().isWeekend(),
                            events = {
                                patch(
                                    EventTriggers.onSuccess(),
                                    FieldUpdate("date_delivery", "state", "ERROR"),
                                    FieldUpdate("date_delivery", "supportingText", "We do not deliver on weekends"),
                                    FieldUpdate("date_delivery_schedule", "enabled", false)
                                )
                                patch(
                                    EventTriggers.onFailure(),
                                    FieldUpdate("date_delivery", "state", "NORMAL"),
                                    FieldUpdate("date_delivery", "supportingText", "Delivery on a weekday"),
                                    FieldUpdate("date_delivery_schedule", "enabled", true)
                                )
                            }
                        )
                    }
                )
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        id = "date_delivery_schedule",
                        text = "Schedule delivery",
                        enabled = false,
                        events = { toast(EventTriggers.onClick(), "Delivery scheduled") }
                    )
                    Button(
                        text = "Reset",
                        buttonType = textButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("date_delivery", "selectedDate", ""),
                                FieldUpdate("date_delivery", "state", "NORMAL"),
                                FieldUpdate("date_delivery", "supportingText", ""),
                                FieldUpdate("date_delivery_schedule", "enabled", false)
                            )
                        }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Return date that unlocks after the departure",
            scenario = "A trip form has a Departure field and a Return field that starts disabled. Confirming a departure writes the date in a " +
                "line, enables the Return field and tells the user it must be after the departure. Clear dates disables Return again and " +
                "empties both fields and the line. The Return field can never be used before a departure exists.",
            code = """
                DatePicker(
                    id = "trip_from",
                    label = "Departure",
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onDateSelected(),
                            updates = {
                                update("trip_to", inlineTileUpdateData("enabled" to true))
                                update("trip_line", mappedIncomingTileUpdateData("text" to "Departing on <||>, choose a return date"))
                            }
                        )
                    }
                )
                DatePicker(id = "trip_to", label = "Return", enabled = false, confirmLabel = "OK", cancelLabel = "Cancel")
                SimpleText(id = "trip_line", text = "Choose a departure date")
            """,
            demo = {
                DatePicker(
                    id = "date_trip_from",
                    label = "Departure",
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    style = wide,
                    events = {
                        patch(EventTriggers.onDateSelected(), FieldUpdate("date_trip_to", "enabled", true))
                        setTextFromIncoming(EventTriggers.onDateSelected(), "date_trip_line", "Departing on <||>, choose a return date")
                    }
                )
                DatePicker(
                    id = "date_trip_to",
                    label = "Return",
                    enabled = false,
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    style = wide,
                    events = { setTextFromIncoming(EventTriggers.onDateSelected(), "date_trip_line", "Returning on <||>") }
                )
                SimpleText(id = "date_trip_line", text = "Choose a departure date", typography = typographyBodyLarge())
                Button(
                    text = "Clear dates",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("date_trip_from", "selectedDate", ""),
                            FieldUpdate("date_trip_to", "selectedDate", ""),
                            FieldUpdate("date_trip_to", "enabled", false),
                            FieldUpdate("date_trip_line", "text", "Choose a departure date")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("DateRangePicker", "A start and an end in one calendar"),
        tileRelation("TimePicker", "The time that goes with a date"),
        tileRelation("TextField", "The field the anchor is built from"),
        tileRelation("DropdownList", "A list instead of a calendar"),
        eventRelation("EvaluateData", "Weekend, weekday, before and after rules"),
        eventRelation("UpdateTiles", "Set `selectedDate`, `state` and `supportingText`"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "OnDateSelected fires only when confirm is pressed, with the ISO `yyyy-MM-dd` date as incoming data. OnDatePickerClose fires on " +
                "every way out of the dialog, so do not use it to mean a date was chosen."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Compose's selectable-dates predicate is a function and is not carried. Every date in `yearRange` can be picked, so enforce " +
                "rules after the selection and show them through the field's error state."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "`confirmLabel` and `cancelLabel` are required. The confirm button stays disabled until a date is picked, so a confirmation " +
                "always yields a date."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`selectedDate` produces no GetData or EvaluateData entry while it is null. All of open, confirm and cancel is handled in " +
                "the client."
        ),
    ),
)

private const val TIME_TRY_DEFAULT = "No time chosen"

private fun timePickerEditorial() = ShowroomEditorial(
    summary = "A read-only field that opens a clock dialog and returns the chosen time as an HH:mm string.",
    overview = "TimePicker is the time sibling of DatePicker: a field with an alarm icon that opens a Material 3 time dialog, 24-hour and " +
        "vertical unless `is24Hour` and `pickerLayoutType` say otherwise. Whatever format the dialog shows, the confirmed time is always the " +
        "ISO `HH:mm` string, and OnTimeSelected carries it as incoming data on confirm only, while OnTimePickerClose fires on every way out.\n\n" +
        "Because the value is a plain string, a rule such as Appointments between 09:00 and 17:59 is one regular expression in " +
        "EvaluateData, with the error state of the field as feedback. That is the shape of every time rule: the dialog returns a time, " +
        "the server decides whether it is acceptable, and both branches write the field and the dependent button.",
    use = listOf(
        "A time of day such as a reminder, an alarm or an appointment.",
        "A time that must fall inside opening hours or another rule.",
        "A 12-hour clock with AM and PM, using `is24Hour = false`.",
        "A time paired with a date, one after the other.",
    ),
    avoid = listOf(
        "The user types the time by hand: TimeInput puts the fields inline.",
        "A duration rather than a time of day: a Slider or a TextField.",
        "A date: DatePicker.",
        "The dialog must be preconfigured with unavailable hours: that is not carried, so validate after the selection.",
    ),
    mainDemo = {
        TimePicker(
            id = "time_try",
            label = "Reminder",
            confirmLabel = "OK",
            cancelLabel = "Cancel",
            is24Hour = false,
            style = wide,
            events = { setTextFromIncoming(EventTriggers.onTimeSelected(), "time_try_label", "Reminder at <||>") }
        )
        SimpleText(id = "time_try_label", text = TIME_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("time_try", "selectedTime", ""),
                    FieldUpdate("time_try_label", "text", TIME_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Appointment that must fall inside opening hours",
            scenario = "A clinic takes appointments from 09:00 to 17:59. The confirmed time is matched against a regular expression: inside the " +
                "range the field is normal and Book is enabled; outside it the field shows an error with the opening hours and Book is " +
                "disabled. Either branch rewrites both the field and the button, so correcting a bad time recovers fully, and Reset " +
                "returns the form to its empty, disabled state.",
            code = """
                TimePicker(
                    id = "appt_time",
                    label = "Appointment",
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    events = {
                        EvaluateData(
                            trigger = EventTriggers.onTimeSelected(),
                            expression = incomingData().matchesRegex("^(09|1[0-7]):[0-5][0-9]${'$'}"),
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onSuccess(),
                                    updates = {
                                        update("appt_time", inlineTileUpdateData("state" to "NORMAL", "supportingText" to "Open hours: 09:00 to 17:59"))
                                        update("appt_book", inlineTileUpdateData("enabled" to true))
                                    }
                                )
                                UpdateTiles(
                                    trigger = EventTriggers.onFailure(),
                                    updates = {
                                        update("appt_time", inlineTileUpdateData("state" to "ERROR", "supportingText" to "We are open from 09:00 to 17:59"))
                                        update("appt_book", inlineTileUpdateData("enabled" to false))
                                    }
                                )
                            }
                        )
                    }
                )
                Button(id = "appt_book", text = "Book", enabled = false)
            """,
            demo = {
                TimePicker(
                    id = "time_appt",
                    label = "Appointment",
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    supportingText = "Open hours: 09:00 to 17:59",
                    style = wide,
                    events = {
                        EvaluateData(
                            trigger = EventTriggers.onTimeSelected(),
                            expression = incomingData().matchesRegex("^(09|1[0-7]):[0-5][0-9]$"),
                            events = {
                                patch(
                                    EventTriggers.onSuccess(),
                                    FieldUpdate("time_appt", "state", "NORMAL"),
                                    FieldUpdate("time_appt", "supportingText", "Open hours: 09:00 to 17:59"),
                                    FieldUpdate("time_appt_book", "enabled", true)
                                )
                                patch(
                                    EventTriggers.onFailure(),
                                    FieldUpdate("time_appt", "state", "ERROR"),
                                    FieldUpdate("time_appt", "supportingText", "We are open from 09:00 to 17:59"),
                                    FieldUpdate("time_appt_book", "enabled", false)
                                )
                            }
                        )
                    }
                )
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        id = "time_appt_book",
                        text = "Book",
                        enabled = false,
                        events = { toast(EventTriggers.onClick(), "Appointment booked") }
                    )
                    Button(
                        text = "Reset",
                        buttonType = textButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("time_appt", "selectedTime", ""),
                                FieldUpdate("time_appt", "state", "NORMAL"),
                                FieldUpdate("time_appt", "supportingText", "Open hours: 09:00 to 17:59"),
                                FieldUpdate("time_appt_book", "enabled", false)
                            )
                        }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Alarm that can be set and removed",
            scenario = "Choosing a time writes the alarm line and reveals a Remove alarm button. Remove clears the field, hides the button and " +
                "restores the line. Choosing a new time replaces the previous alarm, because there is one slot, so pressing Remove " +
                "is only visible when there is something to remove.",
            code = """
                TimePicker(
                    id = "alarm_time",
                    label = "Alarm",
                    confirmLabel = "Set",
                    cancelLabel = "Cancel",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onTimeSelected(),
                            updates = {
                                update("alarm_line", mappedIncomingTileUpdateData("text" to "Alarm set for <||>"))
                                update("alarm_remove", inlineTileUpdateData("visibility" to "VISIBLE"))
                            }
                        )
                    }
                )
                SimpleText(id = "alarm_line", text = "No alarm")
                Button(id = "alarm_remove", text = "Remove alarm", visibility = gone())
            """,
            demo = {
                TimePicker(
                    id = "time_alarm",
                    label = "Alarm",
                    confirmLabel = "Set",
                    cancelLabel = "Cancel",
                    style = wide,
                    events = {
                        setTextFromIncoming(EventTriggers.onTimeSelected(), "time_alarm_line", "Alarm set for <||>")
                        patch(EventTriggers.onTimeSelected(), shown("time_alarm_remove"))
                    }
                )
                SimpleText(id = "time_alarm_line", text = "No alarm", typography = typographyBodyLarge())
                Button(
                    id = "time_alarm_remove",
                    text = "Remove alarm",
                    buttonType = outlinedButton(),
                    visibility = gone(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("time_alarm", "selectedTime", ""),
                            FieldUpdate("time_alarm_line", "text", "No alarm"),
                            hidden("time_alarm_remove")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("TimeInput", "Hour and minute fields inline"),
        tileRelation("DatePicker", "The date that goes with a time"),
        tileRelation("TextField", "The field the anchor is built from"),
        tileRelation("DropdownList", "A list of fixed time slots"),
        eventRelation("EvaluateData", "Validate the time with a regular expression"),
        eventRelation("UpdateTiles", "Set `selectedTime`, `state` and `supportingText`"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "OnTimeSelected fires on confirm only, with an ISO `HH:mm` string, whatever format the dialog shows. OnTimePickerClose fires on " +
                "every way out of the dialog."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "`is24Hour = false` shows a 12-hour clock with AM and PM. The value that reaches the server is still `HH:mm` in 24-hour form."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "The dialog cannot disable hours. Validate with EvaluateData after the selection and write the error state of the field, on both " +
                "branches, so the error disappears when the time is corrected."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The dialog opens at 00:00 when `selectedTime` is null. `dialogTitle`, `pickerLayoutType` and the dismiss flags configure the " +
                "dialog, and the mode toggle is not carried."
        ),
    ),
)

private fun textFieldEditorial() = ShowroomEditorial(
    summary = "A Material 3 text input with a label, helper text, icons, an error state, keyboard actions and every text style option.",
    overview = "TextField is the field everything else is measured against. It is filled or outlined, it can carry a label, a placeholder, a prefix and a " +
        "suffix, a helper line and a leading or trailing icon, and it has an error state. `value` is the text, and a patch of `value` changes " +
        "it from an event. OnTextChanged fires on every keystroke where the text actually changes, with the new text as incoming data; the " +
        "keyboard action configured in `keyboardOptions` fires exactly one of OnKeyboardDone, Go, Next, Previous, Search or Send; and the " +
        "icons fire OnLeadingIconClick and OnTrailingIconClick when they are clickable.\n\n" +
        "What makes a field trustworthy is how it handles the states a user will actually produce. A value that is empty or only spaces, " +
        "a value that is invalid and then corrected, a submit that clears the field and a field that must not submit when it is empty. " +
        "Each of those is an EvaluateData with the string operations, and each branch writes the field state, the helper text and the " +
        "buttons that depend on it, so that every path ends in a screen that is consistent.",
    use = listOf(
        "Any single or multi-line text the user types: names, searches, messages, notes.",
        "A field with validation that must show its error and clear it again.",
        "A chat or search box whose keyboard action submits and then clears it.",
        "A password, email or numeric field, using `keyboardOptions` and `visualTransformation`.",
    ),
    avoid = listOf(
        "The options are known and few: DropdownList or radio buttons.",
        "The value is a date or a time: DatePicker and TimePicker.",
        "The text is display only: SimpleText.",
        "A number in a range where precision is not needed: Slider.",
    ),
    mainDemo = {
        TextField(
            label = "Write a message",
            supportingText = "Clear the field and the line below resets",
            style = wide,
            events = { mirrorText(EventTriggers.onTextChanged(), "textfield_try_line", "You typed: <||>", "Nothing typed yet") }
        )
        SimpleText(id = "textfield_try_line", text = "Nothing typed yet", typography = typographyBodyLarge())
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Sign-in form where the button depends on both fields",
            scenario = "The email must match a pattern and the password must have at least eight characters. Each field validates itself on " +
                "OnTextChanged: it writes its own error state and helper, then reads the other field's current value to decide whether Sign in " +
                "can be enabled. The same two chains run for every keystroke, so fixing either field after an error recovers: the " +
                "helper disappears and the button enables exactly when both are valid, in either order of typing.",
            code = """
                TextField(
                    id = "login_email",
                    label = "Email",
                    keyboardOptions = keyboardOptions(keyboardType = keyboardTypeEmail()),
                    events = {
                        EvaluateData(
                            trigger = EventTriggers.onTextChanged(),
                            expression = incomingData().matchesRegex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+${'$'}"),
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onSuccess(),
                                    updates = { update("login_email", inlineTileUpdateData("state" to "NORMAL", "supportingText" to "")) },
                                    events = {
                                        GetData(
                                            trigger = EventTriggers.onSuccess(),
                                            readings = { reading(dataSource = tile("login_password", "value"), accessMode = singleAccessMode("value")) },
                                            events = {
                                                EvaluateData(
                                                    trigger = EventTriggers.onSuccess(),
                                                    expression = incomingData().isLengthBiggerThanOrEquals(8),
                                                    events = {
                                                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("login_submit", inlineTileUpdateData("enabled" to true)) })
                                                        UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("login_submit", inlineTileUpdateData("enabled" to false)) })
                                                    }
                                                )
                                            }
                                        )
                                    }
                                )
                                UpdateTiles(
                                    trigger = EventTriggers.onFailure(),
                                    updates = {
                                        update("login_email", inlineTileUpdateData("state" to "ERROR", "supportingText" to "Enter a valid email"))
                                        update("login_submit", inlineTileUpdateData("enabled" to false))
                                    }
                                )
                            }
                        )
                    }
                )
                // the password field mirrors this: its own length rule, then the email read
            """,
            demo = {
                TextField(
                    id = "tf_login_email",
                    label = "Email",
                    keyboardOptions = keyboardOptions(keyboardType = keyboardTypeEmail()),
                    style = wide,
                    events = {
                        EvaluateData(
                            trigger = EventTriggers.onTextChanged(),
                            expression = incomingData().matchesRegex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"),
                            events = {
                                patch(
                                    EventTriggers.onSuccess(),
                                    FieldUpdate("tf_login_email", "state", "NORMAL"),
                                    FieldUpdate("tf_login_email", "supportingText", ""),
                                    events = {
                                        GetData(
                                            trigger = EventTriggers.onSuccess(),
                                            readings = {
                                                reading(dataSource = tile("tf_login_password", "value"), accessMode = singleAccessMode("value"))
                                            },
                                            events = {
                                                EvaluateData(
                                                    trigger = EventTriggers.onSuccess(),
                                                    expression = incomingData().isLengthBiggerThanOrEquals(8),
                                                    events = {
                                                        patch(EventTriggers.onSuccess(), FieldUpdate("tf_login_submit", "enabled", true))
                                                        patch(EventTriggers.onFailure(), FieldUpdate("tf_login_submit", "enabled", false))
                                                    }
                                                )
                                            }
                                        )
                                    }
                                )
                                patch(
                                    EventTriggers.onFailure(),
                                    FieldUpdate("tf_login_email", "state", "ERROR"),
                                    FieldUpdate("tf_login_email", "supportingText", "Enter a valid email"),
                                    FieldUpdate("tf_login_submit", "enabled", false)
                                )
                            }
                        )
                    }
                )
                TextField(
                    id = "tf_login_password",
                    label = "Password",
                    supportingText = "At least 8 characters",
                    keyboardOptions = keyboardOptions(keyboardType = keyboardTypePassword()),
                    visualTransformation = keyboardVisualTransformationPassword(),
                    style = wide,
                    events = {
                        EvaluateData(
                            trigger = EventTriggers.onTextChanged(),
                            expression = incomingData().isLengthBiggerThanOrEquals(8),
                            events = {
                                patch(
                                    EventTriggers.onSuccess(),
                                    FieldUpdate("tf_login_password", "state", "NORMAL"),
                                    events = {
                                        GetData(
                                            trigger = EventTriggers.onSuccess(),
                                            readings = {
                                                reading(dataSource = tile("tf_login_email", "value"), accessMode = singleAccessMode("value"))
                                            },
                                            events = {
                                                EvaluateData(
                                                    trigger = EventTriggers.onSuccess(),
                                                    expression = incomingData().matchesRegex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"),
                                                    events = {
                                                        patch(EventTriggers.onSuccess(), FieldUpdate("tf_login_submit", "enabled", true))
                                                        patch(EventTriggers.onFailure(), FieldUpdate("tf_login_submit", "enabled", false))
                                                    }
                                                )
                                            }
                                        )
                                    }
                                )
                                patch(
                                    EventTriggers.onFailure(),
                                    FieldUpdate("tf_login_password", "state", "ERROR"),
                                    FieldUpdate("tf_login_submit", "enabled", false)
                                )
                            }
                        )
                    }
                )
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        id = "tf_login_submit",
                        text = "Sign in",
                        enabled = false,
                        events = { toast(EventTriggers.onClick(), "Signed in") }
                    )
                    Button(
                        text = "Clear form",
                        buttonType = textButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("tf_login_email", "value", ""),
                                FieldUpdate("tf_login_email", "state", "NORMAL"),
                                FieldUpdate("tf_login_email", "supportingText", ""),
                                FieldUpdate("tf_login_password", "value", ""),
                                FieldUpdate("tf_login_password", "state", "NORMAL"),
                                FieldUpdate("tf_login_submit", "enabled", false)
                            )
                        }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Chat composer that never sends an empty message",
            scenario = "The keyboard Send action and the Send button run the same chain: read the field, check that it is not blank, and only then " +
                "write the message to the log and clear the field. A blank or space-only message takes the failure branch and shows a hint " +
                "instead, so nothing empty is ever sent. The trailing icon clears the field by hand. After a send the field is empty and " +
                "the hint is restored, so the next message starts from the same state.",
            code = """
                TextField(
                    id = "composer",
                    label = "Message",
                    keyboardOptions = keyboardOptions(imeAction = keyboardImeActionSend()),
                    maxLines = 1,
                    trailingIcon = icon("close"),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onTrailingIconClick(), updates = { update("composer", inlineTileUpdateData("value" to "")) })
                        GetData(
                            trigger = EventTriggers.onKeyboardSend(),
                            readings = { reading(dataSource = tile("composer", "value"), accessMode = singleAccessMode("value")) },
                            events = {
                                EvaluateData(
                                    trigger = EventTriggers.onSuccess(),
                                    expression = incomingData().isNotBlank(),
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onSuccess(),
                                            updates = {
                                                update("composer_log", mappedIncomingTileUpdateData("text" to "You: <||>"))
                                                update("composer", inlineTileUpdateData("value" to ""))
                                            }
                                        )
                                        UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("composer_log", inlineTileUpdateData("text" to "Type a message first")) })
                                    }
                                )
                            }
                        )
                    }
                )
            """,
            demo = {
                TextField(
                    id = "tf_composer",
                    label = "Message",
                    keyboardOptions = keyboardOptions(imeAction = keyboardImeActionSend()),
                    maxLines = 1,
                    trailingIcon = icon("close"),
                    style = wide,
                    events = {
                        setTileField(EventTriggers.onTrailingIconClick(), "tf_composer", "value", "")
                        GetData(
                            trigger = EventTriggers.onKeyboardSend(),
                            readings = {
                                reading(dataSource = tile("tf_composer", "value"), accessMode = singleAccessMode("value"))
                            },
                            events = {
                                EvaluateData(
                                    trigger = EventTriggers.onSuccess(),
                                    expression = incomingData().isNotBlank(),
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onSuccess(),
                                            updates = {
                                                update("tf_composer_log", mappedIncomingTileUpdateData("text" to "You: <||>"))
                                                update("tf_composer", inlineTileUpdateData("value" to ""))
                                            }
                                        )
                                        setText(EventTriggers.onFailure(), "tf_composer_log", "Type a message first")
                                    }
                                )
                            }
                        )
                    }
                )
                SimpleText(id = "tf_composer_log", text = "Press Send on the keyboard", typography = typographyBodyLarge())
                Button(
                    text = "Reset log",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("tf_composer", "value", ""),
                            FieldUpdate("tf_composer_log", "text", "Press Send on the keyboard")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("DropdownList", "A closed list instead of free text"),
        tileRelation("SearchBar", "A search field with suggestions and a view"),
        tileRelation("SuggestionChip", "Suggestions that fill the field"),
        tileRelation("Slider", "A number without typing"),
        eventRelation("EvaluateData", "Validate the text with string operations"),
        eventRelation("GetData", "Read the current value of another field"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "OnTextChanged fires on every keystroke where the text really changes, with the new text as incoming data. The `imeAction` in " +
                "`keyboardOptions` decides which single OnKeyboard trigger fires: Done, Go, Next, Previous, Search or Send."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "A line that mirrors a field must handle blank text. Branch with `isNotBlank()` and write the placeholder on the failure branch, " +
                "so clearing the field, or typing only spaces, never leaves the line empty."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "To react to a change from another field, read it with GetData and the Tile data source under the key `value`. Validate each " +
                "field from its own incoming text instead of reading it back, because a read of the field that just changed can lag one step."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`clickableTrailingIcon` is true by default and `clickableLeadingIcon` is false: the right-hand icon is meant as a clear " +
                "button, and a click fires OnTrailingIconClick."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "There is no `singleLine`: `maxLines = 1` limits the line count but does not scroll horizontally. The ten text style fields " +
                "are the same as on SimpleText."
        ),
    ),
)

private const val RANGE_PICK_DEFAULT = "Choose a start and an end"

private fun dateRangePickerEditorial() = ShowroomEditorial(
    summary = "An inline calendar where the user picks a start and an end date, with the selection reported on every change.",
    overview = "DateRangePicker is part of the layout: no field and no dialog, just a calendar, or the date fields when `displayMode` is input. " +
        "`startDate` and `endDate` are ISO dates and both optional. Every change of the selection fires OnDateRangeSelected with a list of " +
        "the start and the end as ISO dates, and the end is null until the user picks it, so a handler runs for the first tap as well as " +
        "for the completed range. The user's picks stay in the client, and a server update of the dates replaces the selection.\n\n" +
        "That also describes the reset: patching `startDate` and `endDate` moves the selection from an event. Since the picker occupies " +
        "space, give it a fixed height in `style`, and remember the second tap is what finishes the range, so anything that needs a full " +
        "range should be written to wait for it, not to assume it.",
    use = listOf(
        "A start and an end together, such as a stay, a vacation or a report period.",
        "An inline calendar the user is expected to spend time in.",
        "A range that other tiles summarize as it changes.",
        "Presets such as Last 7 days that patch the dates.",
    ),
    avoid = listOf(
        "A single date: DatePicker is a field and a dialog.",
        "Space is tight: the picker needs a few hundred dp of height.",
        "The two dates have different rules: two DatePickers can validate each.",
        "A range of numbers: RangeSlider.",
    ),
    mainDemo = {
        DateRangePicker(
            id = "range_pick_try",
            startDate = "2026-03-02",
            endDate = "2026-03-08",
            style = { size(width = fillHorizontally(), height = fixedVertically(520)) },
            events = { setTextFromIncoming(EventTriggers.onDateRangeSelected(), "range_pick_try_line", "Selected: <||>") }
        )
        SimpleText(id = "range_pick_try_line", text = "Selected: 2026-03-02 to 2026-03-08", typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("range_pick_try", "startDate", "2026-03-02"),
                    FieldUpdate("range_pick_try", "endDate", "2026-03-08"),
                    FieldUpdate("range_pick_try_line", "text", "Selected: 2026-03-02 to 2026-03-08")
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Vacation request with presets and a clear",
            scenario = "The calendar reports every change in a line. Two presets, First week and Second week, patch both dates at once and rewrite " +
                "the line, and Clear removes the selection. Every action ends in a line that matches the calendar, whether the dates came from " +
                "a tap or from a button.",
            code = """
                DateRangePicker(
                    id = "leave",
                    style = { size(width = fillHorizontally(), height = fixedVertically(520)) },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onDateRangeSelected(),
                            updates = { update("leave_line", mappedIncomingTileUpdateData("text" to "Selected: <||>")) }
                        )
                    }
                )
                Button(
                    text = "First week",
                    buttonType = outlinedButton(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("leave", inlineTileUpdateData("startDate" to "2026-07-01", "endDate" to "2026-07-07"))
                                update("leave_line", inlineTileUpdateData("text" to "Selected: first week of July"))
                            }
                        )
                    }
                )
            """,
            demo = {
                DateRangePicker(
                    id = "range_pick_leave",
                    style = { size(width = fillHorizontally(), height = fixedVertically(520)) },
                    events = { setTextFromIncoming(EventTriggers.onDateRangeSelected(), "range_pick_leave_line", "Selected: <||>") }
                )
                SimpleText(id = "range_pick_leave_line", text = RANGE_PICK_DEFAULT, typography = typographyBodyLarge())
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        text = "First week",
                        buttonType = outlinedButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("range_pick_leave", "startDate", "2026-07-01"),
                                FieldUpdate("range_pick_leave", "endDate", "2026-07-07"),
                                FieldUpdate("range_pick_leave_line", "text", "Selected: first week of July")
                            )
                        }
                    )
                    Button(
                        text = "Second week",
                        buttonType = outlinedButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("range_pick_leave", "startDate", "2026-07-08"),
                                FieldUpdate("range_pick_leave", "endDate", "2026-07-14"),
                                FieldUpdate("range_pick_leave_line", "text", "Selected: second week of July")
                            )
                        }
                    )
                    Button(
                        text = "Clear",
                        buttonType = textButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("range_pick_leave", "startDate", ""),
                                FieldUpdate("range_pick_leave", "endDate", ""),
                                FieldUpdate("range_pick_leave_line", "text", RANGE_PICK_DEFAULT)
                            )
                        }
                    )
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("DatePicker", "A single date in a field and a dialog"),
        tileRelation("RangeSlider", "A numeric interval"),
        tileRelation("TimeInput", "A time typed inline"),
        tileRelation("TextField", "Dates typed as text"),
        eventRelation("UpdateTiles", "Set `startDate` and `endDate` together"),
        eventRelation("EvaluateData", "Check the range that arrives"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "OnDateRangeSelected fires on every change the user makes, never on a server update, with a list of the start and the end as ISO dates. The end is null until it is chosen, " +
                "so the first tap fires it with an incomplete range."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Do not treat the first event as a finished range. Wait for an end before enabling anything that needs both dates."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "The picker takes the space you give it. Set a fixed height in `style`, around 520dp for the calendar, or it collapses."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`displayMode` starts the picker as a calendar or as text fields, `yearRange` limits the years (one that ends before it starts is ignored) and `showModeToggle = false` hides " +
                "the switch between them. The tile produces no data entry while no start date is chosen."
        ),
    ),
)

private const val TIME_INPUT_DEFAULT = "Time: 14:30"

private fun timeInputEditorial() = ShowroomEditorial(
    summary = "Hour and minute fields to type a time, laid out inline with no dialog and no clock face.",
    overview = "TimeInput draws the typed form of the Material 3 time picker directly in the layout: two fields for hours and minutes, and an AM and " +
        "PM selector when `is24Hour` is false. `time` is an ISO `HH:mm` string, and it is midnight when it is null or is not a time of the day. " +
        "Every change the user makes to the time fires OnTimeSelected with the new `HH:mm` string, so a handler runs while the user types, not " +
        "once at the end. The input stays in the client, and a server update of `time` replaces it without firing anything.\n\n" +
        "It is the control for places where a dialog is too heavy and the user knows the time they want, such as a schedule row. " +
        "Because the trigger fires on every change, a rule is written to be cheap and to speak in both directions: the line says " +
        "whether the time is acceptable now, and a Reset or a preset patches `time` and the line together.",
    use = listOf(
        "A time typed inside a form or a schedule row.",
        "Presets such as 09:00 or 18:00 that patch `time`.",
        "A live line that reacts to every change of the entered time.",
        "A 12-hour entry with AM and PM, using `is24Hour = false`.",
    ),
    avoid = listOf(
        "The user prefers to pick on a clock: TimePicker.",
        "Only a few fixed times exist: DropdownList.",
        "A duration or a countdown: a Slider or a TextField.",
        "The handler is expensive: it fires on every change of the entered time.",
    ),
    mainDemo = {
        TimeInput(
            id = "time_input_try",
            time = "14:30",
            events = { setTextFromIncoming(EventTriggers.onTimeSelected(), "time_input_try_line", "Time: <||>") }
        )
        SimpleText(id = "time_input_try_line", text = TIME_INPUT_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("time_input_try", "time", "14:30"),
                    FieldUpdate("time_input_try_line", "text", TIME_INPUT_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Opening hours row with presets",
            scenario = "A business sets the time it opens. The line follows every change of the input and two presets, Morning and Evening, " +
                "patch `time` and the line together so the row and its text always agree. Reset returns to the default. Since the input " +
                "fires on every change, the line is a plain text write and nothing costly runs while the user types.",
            code = """
                TimeInput(
                    id = "opens",
                    time = "09:00",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onTimeSelected(),
                            updates = { update("opens_line", mappedIncomingTileUpdateData("text" to "Opens at <||>")) }
                        )
                    }
                )
                Button(
                    text = "Evening",
                    buttonType = outlinedButton(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("opens", inlineTileUpdateData("time" to "18:00"))
                                update("opens_line", inlineTileUpdateData("text" to "Opens at 18:00"))
                            }
                        )
                    }
                )
            """,
            demo = {
                TimeInput(
                    id = "time_input_opens",
                    time = "09:00",
                    events = { setTextFromIncoming(EventTriggers.onTimeSelected(), "time_input_opens_line", "Opens at <||>") }
                )
                SimpleText(id = "time_input_opens_line", text = "Opens at 09:00", typography = typographyBodyLarge())
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        text = "Morning",
                        buttonType = outlinedButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("time_input_opens", "time", "07:00"),
                                FieldUpdate("time_input_opens_line", "text", "Opens at 07:00")
                            )
                        }
                    )
                    Button(
                        text = "Evening",
                        buttonType = outlinedButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("time_input_opens", "time", "18:00"),
                                FieldUpdate("time_input_opens_line", "text", "Opens at 18:00")
                            )
                        }
                    )
                    Button(
                        text = "Reset",
                        buttonType = textButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("time_input_opens", "time", "09:00"),
                                FieldUpdate("time_input_opens_line", "text", "Opens at 09:00")
                            )
                        }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Twelve-hour entry that reports the 24-hour value",
            scenario = "People type 2:30 PM, and the server gets 14:30. The input shows the 12-hour form with an AM and PM selector, and the line " +
                "shows the value that would be stored, which is always HH:mm. Reset puts the input back to 09:15.",
            code = """
                TimeInput(
                    id = "twelve",
                    time = "09:15",
                    is24Hour = false,
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onTimeSelected(),
                            updates = { update("twelve_line", mappedIncomingTileUpdateData("text" to "Stored as <||>")) }
                        )
                    }
                )
                SimpleText(id = "twelve_line", text = "Stored as 09:15")
            """,
            demo = {
                TimeInput(
                    id = "time_input_twelve",
                    time = "09:15",
                    is24Hour = false,
                    events = { setTextFromIncoming(EventTriggers.onTimeSelected(), "time_input_twelve_line", "Stored as <||>") }
                )
                SimpleText(id = "time_input_twelve_line", text = "Stored as 09:15", typography = typographyBodyLarge())
                Button(
                    text = "Reset",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("time_input_twelve", "time", "09:15"),
                            FieldUpdate("time_input_twelve_line", "text", "Stored as 09:15")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("TimePicker", "A time picked from a dialog"),
        tileRelation("DateRangePicker", "The inline calendar equivalent"),
        tileRelation("DatePicker", "A date that goes with the time"),
        tileRelation("TextField", "Free text instead of two fields"),
        eventRelation("UpdateTiles", "Set `time` from an event"),
        eventRelation("EvaluateData", "Check the time that arrives"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "OnTimeSelected fires every time the entered time changes, with an ISO `HH:mm` string as incoming data. It is not a confirm event."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Keep the handler cheap. It runs while the user is typing, so move a costly step behind a button that reads the value on demand."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`time` is midnight when it is null or does not parse. `is24Hour = false` shows the 12-hour form with AM and PM, and the " +
                "value that reaches the server is still 24-hour."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`colors` is the same `timePickerColors(...)` schema as the TimePicker's `pickerColors`."
        ),
    ),
)
