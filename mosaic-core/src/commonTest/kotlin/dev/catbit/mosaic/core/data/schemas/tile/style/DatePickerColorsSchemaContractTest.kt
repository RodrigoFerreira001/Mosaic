package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class DatePickerColorsSchemaContractTest {

    @Test
    fun datePickerColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DatePickerColorsSchema(
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                titleContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                headlineContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                weekdayContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                subheadContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                navigationContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                yearContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledYearContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                currentYearContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedYearContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledSelectedYearContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedYearContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledSelectedYearContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                dayContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledDayContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedDayContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledSelectedDayContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedDayContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledSelectedDayContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                todayContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                todayDateBorderColor = ColorSchema.Hex(
                    value = "value"
                ),
                dayInSelectionRangeContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                dayInSelectionRangeContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                dividerColor = ColorSchema.Hex(
                    value = "value"
                ),
                dateTextFieldColors = TextFieldColorsSchema(
                    focusedTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    cursorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorCursorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectionColors = TextSelectionColorsSchema(
                        handleColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        backgroundColor = ColorSchema.Hex(
                            value = "value"
                        )
                    ),
                    focusedIndicatorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedIndicatorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledIndicatorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorIndicatorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedPlaceholderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedPlaceholderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledPlaceholderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorPlaceholderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedSupportingTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedSupportingTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledSupportingTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorSupportingTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedPrefixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedPrefixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledPrefixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorPrefixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedSuffixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedSuffixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledSuffixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorSuffixColor = ColorSchema.Hex(
                        value = "value"
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(DatePickerColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("containerColor", "titleContentColor", "headlineContentColor", "weekdayContentColor", "subheadContentColor", "navigationContentColor", "yearContentColor", "disabledYearContentColor", "currentYearContentColor", "selectedYearContentColor", "disabledSelectedYearContentColor", "selectedYearContainerColor", "disabledSelectedYearContainerColor", "dayContentColor", "disabledDayContentColor", "selectedDayContentColor", "disabledSelectedDayContentColor", "selectedDayContainerColor", "disabledSelectedDayContainerColor", "todayContentColor", "todayDateBorderColor", "dayInSelectionRangeContentColor", "dayInSelectionRangeContainerColor", "dividerColor", "dateTextFieldColors"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun datePickerColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(DatePickerColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                DatePickerColorsSchema(
                    containerColor = null,
                    titleContentColor = null,
                    headlineContentColor = null,
                    weekdayContentColor = null,
                    subheadContentColor = null,
                    navigationContentColor = null,
                    yearContentColor = null,
                    disabledYearContentColor = null,
                    currentYearContentColor = null,
                    selectedYearContentColor = null,
                    disabledSelectedYearContentColor = null,
                    selectedYearContainerColor = null,
                    disabledSelectedYearContainerColor = null,
                    dayContentColor = null,
                    disabledDayContentColor = null,
                    selectedDayContentColor = null,
                    disabledSelectedDayContentColor = null,
                    selectedDayContainerColor = null,
                    disabledSelectedDayContainerColor = null,
                    todayContentColor = null,
                    todayDateBorderColor = null,
                    dayInSelectionRangeContentColor = null,
                    dayInSelectionRangeContainerColor = null,
                    dividerColor = null,
                    dateTextFieldColors = null
                ),
                decoded
            )
        }
    }
}
