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
import dev.catbit.mosaic.server.builder.data.screenPlainData
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.event.builders.data.EvaluateData
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.dataSourceData
import dev.catbit.mosaic.server.builder.event.builders.data.incomingData
import dev.catbit.mosaic.server.builder.event.builders.data.inlineUpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.isBiggerThanOrEquals
import dev.catbit.mosaic.server.builder.event.builders.data.isBlank
import dev.catbit.mosaic.server.builder.event.builders.data.isSmallerThan
import dev.catbit.mosaic.server.builder.event.builders.data.isTrue
import dev.catbit.mosaic.server.builder.event.builders.data.matchesRegex
import dev.catbit.mosaic.server.builder.event.builders.data.or
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.floatRange
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Slider
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Switch
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

internal fun dataEventsEditorial() = mapOf(
    "EvaluateData" to evaluateDataEditorial(),
)

private val fullWidth: dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope.() -> Unit = {
    size(width = fillHorizontally(), height = wrapVertically())
}

private fun evaluateDataEditorial() = ShowroomEditorial(
    summary = "Asks a yes-or-no question about a value and sends the chain down one of two branches.",
    overview = "EvaluateData is the if of an event chain. It builds a boolean expression from one or more comparisons, evaluates it, and fires onSuccess when the answer is true and onFailure when it is false. " +
        "Whichever branch runs, the incomingData passes through unchanged, so the children can still use it.\n\n" +
        "A comparison starts from a value, either the incomingData of the previous event or a key read from a data source, and applies an operation: equals, bigger or smaller than, matches a regex, is blank, contains, is true, and many more for strings, numbers, maps, lists and dates. " +
        "Comparisons combine with and, or and not. An operation applied to a value of the wrong type is simply false, it never throws.",
    use = listOf(
        "A chain must do different things depending on a value: valid or invalid input, a quantity above a limit, a flag set or not.",
        "A form field must be validated as the user types, with a message for each state, including empty.",
        "An action is allowed only when a condition holds, such as accepted terms before an export.",
        "Two conditions must hold together, or either one of them: combine comparisons with and, or and not.",
    ),
    avoid = listOf(
        "You need the value itself, not a yes or no: use GetData to read it and TransformData to reshape it.",
        "The condition depends on something only the server knows: let the server decide and describe the result in the next screen.",
        "A tile should simply change with the value, with no condition: use UpdateTiles with a mapped template.",
        "The same condition is repeated in many places: validate once, on the server side of the chain, and reuse the result.",
    ),
    mainDemo = {
        Slider(
            id = "ed_try_slider",
            value = 30f,
            valueRange = floatRange(0f, 100f),
            style = fullWidth,
            events = {
                EvaluateData(
                    trigger = EventTriggers.onValueChanged(),
                    expression = incomingData().isBiggerThanOrEquals(50f),
                    events = {
                        setText(EventTriggers.onSuccess(), "ed_try_line", "50 or more: onSuccess fired")
                        setText(EventTriggers.onFailure(), "ed_try_line", "Below 50: onFailure fired")
                    }
                )
            }
        )
        SimpleText(id = "ed_try_line", text = "Move the slider across 50", typography = typographyTitleMedium())
    },
    replacesVariations = true,
    propertyGuide = evaluateDataGuide(),
    useCases = listOf(promoCodeUseCase(), fareUseCase(), consentGateUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Types matter. Comparing a String with isBiggerThan is false, not an error, and a text field gives a String. Read numbers from tiles that produce numbers, such as a slider."
        ),
        ShowroomCalloutKind.TIP.let {
            ShowroomCalloutContent(it, "Handle the empty value first. An empty or blank input is the most common edge case, and it deserves its own message instead of falling into the generic invalid branch.")
        },
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "If the evaluation itself throws, onFailure fires and carries the Throwable instead of the incomingData. In normal use a false answer forwards the incomingData."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "EvaluateData runs on the IO dispatcher. It reads the value when the event runs, not when the screen was built."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "A regex must match the whole value to mean validity. Anchor it with ^ and $, or a stray character before or after, such as a trailing space, can pass for a valid value."
        ),
    ),
    related = listOf(
        eventRelation("GetData", "Read the value to evaluate"),
        eventRelation("UpdateData", "Store the flag the expression reads"),
        eventRelation("TransformData", "Reshape the value instead of branching"),
        eventRelation("UpdateTiles", "Show the result of the branch"),
        eventRelation("RunEvents", "Run several children under one branch"),
        tileRelation("TextField", "Validate as the user types"),
        tileRelation("Slider", "Produces a number to compare"),
        tileRelation("Switch", "Produces the flag a gate reads"),
    ),
)

private fun promoCodeUseCase() = ShowroomUseCase(
    title = "Promo code: three states for one field",
    scenario = "A code is six capital letters or digits. An empty or blank field asks for a code, a code of the wrong shape explains the rule, and only a valid one enables Apply. " +
        "Try SAVE10, then save10 (lowercase), then SAVE10 followed by a space: only the first is valid. Clear removes the text and returns every message to the start.",
    code = """
        TextField(
            id = "promo",
            label = "Promo code",
            events = {
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().isBlank(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSuccess(),
                            updates = {
                                update("promo_line", inlineTileUpdateData("text" to "Enter a code"))
                                update("promo_apply", inlineTileUpdateData("enabled" to false))
                            }
                        )
                        EvaluateData(
                            trigger = EventTriggers.onFailure(),
                            expression = incomingData().matchesRegex("^[A-Z0-9]{6}${'$'}"),
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onSuccess(),
                                    updates = {
                                        update("promo_line", inlineTileUpdateData("text" to "Valid format"))
                                        update("promo_apply", inlineTileUpdateData("enabled" to true))
                                    }
                                )
                                UpdateTiles(
                                    trigger = EventTriggers.onFailure(),
                                    updates = {
                                        update("promo_line", inlineTileUpdateData("text" to "Use 6 capital letters or digits"))
                                        update("promo_apply", inlineTileUpdateData("enabled" to false))
                                    }
                                )
                            }
                        )
                    }
                )
            }
        )
        SimpleText(id = "promo_line", text = "Enter a code")
        Button(
            id = "promo_apply",
            text = "Apply",
            enabled = false,
            events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Code applied") }
        )
        Button(
            text = "Clear",
            buttonType = textButton(),
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("promo", inlineTileUpdateData("value" to ""))
                        update("promo_line", inlineTileUpdateData("text" to "Enter a code"))
                        update("promo_apply", inlineTileUpdateData("enabled" to false))
                    }
                )
            }
        )
    """,
    demo = {
        TextField(
            id = "ed_a_code",
            label = "Promo code",
            supportingText = "Six capital letters or digits",
            style = fullWidth,
            events = {
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().isBlank(),
                    events = {
                        patch(EventTriggers.onSuccess(), FieldUpdate("ed_a_line", "text", "Enter a code"), FieldUpdate("ed_a_apply", "enabled", false))
                        EvaluateData(
                            trigger = EventTriggers.onFailure(),
                            expression = incomingData().matchesRegex("^[A-Z0-9]{6}$"),
                            events = {
                                patch(EventTriggers.onSuccess(), FieldUpdate("ed_a_line", "text", "Valid format"), FieldUpdate("ed_a_apply", "enabled", true))
                                patch(
                                    EventTriggers.onFailure(),
                                    FieldUpdate("ed_a_line", "text", "Use 6 capital letters or digits"),
                                    FieldUpdate("ed_a_apply", "enabled", false)
                                )
                            }
                        )
                    }
                )
            }
        )
        SimpleText(id = "ed_a_line", text = "Enter a code", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
        FlowRow(style = fullWidth, horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            Button(
                id = "ed_a_apply",
                text = "Apply",
                enabled = false,
                events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Code applied") }
            )
            Button(
                text = "Clear",
                buttonType = textButton(),
                events = {
                    patch(
                        EventTriggers.onClick(),
                        FieldUpdate("ed_a_code", "value", ""),
                        FieldUpdate("ed_a_line", "text", "Enter a code"),
                        FieldUpdate("ed_a_apply", "enabled", false)
                    )
                }
            )
        }
    }
)

private fun fareUseCase() = ShowroomUseCase(
    title = "Ticket fare: or over a numeric range",
    scenario = "Under 12 and 65 or over pay a discounted fare, everyone in between pays full price. One expression joins the two comparisons with or. " +
        "The slider moves in steps of 10: 0 and 10 are under 12 and 70 to 100 are 65 or over, so all of them are discounted, while 20 to 60 pay full price. " +
        "Drag it to both ends and back to the middle, and use Reset to return to 30.",
    code = """
        Slider(
            id = "age",
            value = 30f,
            valueRange = floatRange(0f, 100f),
            steps = 9,
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onValueChanged(),
                    updates = { update("age_label", mappedIncomingTileUpdateData("text" to "Age: <||>")) }
                )
                EvaluateData(
                    trigger = EventTriggers.onValueChanged(),
                    expression = incomingData().isSmallerThan(12f) or incomingData().isBiggerThanOrEquals(65f),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSuccess(),
                            updates = { update("fare", inlineTileUpdateData("text" to "Discounted fare")) }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onFailure(),
                            updates = { update("fare", inlineTileUpdateData("text" to "Full fare")) }
                        )
                    }
                )
            }
        )
        SimpleText(id = "age_label", text = "Age: 30.0")
        SimpleText(id = "fare", text = "Full fare")
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("age", inlineTileUpdateData("value" to 30f))
                        update("age_label", inlineTileUpdateData("text" to "Age: 30.0"))
                        update("fare", inlineTileUpdateData("text" to "Full fare"))
                    }
                )
            }
        )
    """,
    demo = {
        Slider(
            id = "ed_b_age",
            value = 30f,
            valueRange = floatRange(0f, 100f),
            steps = 9,
            style = fullWidth,
            events = {
                setTextFromIncoming(EventTriggers.onValueChanged(), "ed_b_age_label", "Age: <||>")
                EvaluateData(
                    trigger = EventTriggers.onValueChanged(),
                    expression = incomingData().isSmallerThan(12f) or incomingData().isBiggerThanOrEquals(65f),
                    events = {
                        setText(EventTriggers.onSuccess(), "ed_b_fare", "Discounted fare")
                        setText(EventTriggers.onFailure(), "ed_b_fare", "Full fare")
                    }
                )
            }
        )
        SimpleText(id = "ed_b_age_label", text = "Age: 30.0", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
        SimpleText(id = "ed_b_fare", text = "Full fare", typography = typographyTitleMedium())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("ed_b_age", "value", 30f),
                    FieldUpdate("ed_b_age_label", "text", "Age: 30.0"),
                    FieldUpdate("ed_b_fare", "text", "Full fare")
                )
            }
        )
    }
)

private fun consentGateUseCase() = ShowroomUseCase(
    title = "Export gate: a condition read from stored data",
    scenario = "The switch writes whether the terms were accepted into the screen's memory, and Export reads that flag at the moment it is tapped. " +
        "With the switch off, or before it was ever touched, Export explains what is missing. Turn it on and Export works, and turning it off again closes the gate. Reset puts the switch and the stored flag back to off.",
    code = """
        Switch(
            id = "terms",
            events = {
                UpdateData(
                    trigger = EventTriggers.onCheck(),
                    updates = { update(screenPlainData(), inlineUpdateData("consent" to true)) }
                )
                UpdateData(
                    trigger = EventTriggers.onUncheck(),
                    updates = { update(screenPlainData(), inlineUpdateData("consent" to false)) }
                )
            }
        )
        Button(
            text = "Export report",
            events = {
                EvaluateData(
                    trigger = EventTriggers.onClick(),
                    expression = dataSourceData(screenPlainData(), singleAccessMode("consent")).isTrue(),
                    events = {
                        DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Report exported")
                        DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Accept the terms first")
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
                    updates = { update("terms", inlineTileUpdateData("checked" to false)) },
                    events = {
                        UpdateData(
                            trigger = EventTriggers.onSuccess(),
                            updates = { update(screenPlainData(), inlineUpdateData("consent" to false)) }
                        )
                    }
                )
            }
        )
    """,
    demo = {
        Row(style = fullWidth, arrangement = arrangeHorizontallySpacedBy(12), alignment = alignVerticallyToCenter()) {
            Switch(
                id = "ed_c_terms",
                events = {
                    UpdateData(
                        trigger = EventTriggers.onCheck(),
                        updates = { update(screenPlainData(), inlineUpdateData("ed_consent" to true)) }
                    )
                    UpdateData(
                        trigger = EventTriggers.onUncheck(),
                        updates = { update(screenPlainData(), inlineUpdateData("ed_consent" to false)) }
                    )
                }
            )
            SimpleText(text = "I accept the terms", typography = typographyBodyMedium())
        }
        FlowRow(style = fullWidth, horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            Button(
                text = "Export report",
                buttonType = filledTonalButton(),
                events = {
                    EvaluateData(
                        trigger = EventTriggers.onClick(),
                        expression = dataSourceData(screenPlainData(), singleAccessMode("ed_consent")).isTrue(),
                        events = {
                            DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Report exported")
                            DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Accept the terms first")
                        }
                    )
                }
            )
            Button(
                text = "Reset",
                buttonType = textButton(),
                events = {
                    patch(
                        EventTriggers.onClick(),
                        FieldUpdate("ed_c_terms", "checked", false),
                        events = {
                            UpdateData(
                                trigger = EventTriggers.onSuccess(),
                                updates = { update(screenPlainData(), inlineUpdateData("ed_consent" to false)) }
                            )
                        }
                    )
                }
            )
        }
    }
)
