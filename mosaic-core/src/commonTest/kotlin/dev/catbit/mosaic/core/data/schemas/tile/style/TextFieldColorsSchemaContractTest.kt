package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class TextFieldColorsSchemaContractTest {

    @Test
    fun textFieldColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TextFieldColorsSchema(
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
        }

        val wire = whenever { Contract.roundTrip(TextFieldColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("focusedTextColor", "unfocusedTextColor", "disabledTextColor", "errorTextColor", "focusedContainerColor", "unfocusedContainerColor", "disabledContainerColor", "errorContainerColor", "cursorColor", "errorCursorColor", "selectionColors", "focusedIndicatorColor", "unfocusedIndicatorColor", "disabledIndicatorColor", "errorIndicatorColor", "focusedLeadingIconColor", "unfocusedLeadingIconColor", "disabledLeadingIconColor", "errorLeadingIconColor", "focusedTrailingIconColor", "unfocusedTrailingIconColor", "disabledTrailingIconColor", "errorTrailingIconColor", "focusedLabelColor", "unfocusedLabelColor", "disabledLabelColor", "errorLabelColor", "focusedPlaceholderColor", "unfocusedPlaceholderColor", "disabledPlaceholderColor", "errorPlaceholderColor", "focusedSupportingTextColor", "unfocusedSupportingTextColor", "disabledSupportingTextColor", "errorSupportingTextColor", "focusedPrefixColor", "unfocusedPrefixColor", "disabledPrefixColor", "errorPrefixColor", "focusedSuffixColor", "unfocusedSuffixColor", "disabledSuffixColor", "errorSuffixColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun textFieldColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(TextFieldColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                TextFieldColorsSchema(
                    focusedTextColor = null,
                    unfocusedTextColor = null,
                    disabledTextColor = null,
                    errorTextColor = null,
                    focusedContainerColor = null,
                    unfocusedContainerColor = null,
                    disabledContainerColor = null,
                    errorContainerColor = null,
                    cursorColor = null,
                    errorCursorColor = null,
                    selectionColors = null,
                    focusedIndicatorColor = null,
                    unfocusedIndicatorColor = null,
                    disabledIndicatorColor = null,
                    errorIndicatorColor = null,
                    focusedLeadingIconColor = null,
                    unfocusedLeadingIconColor = null,
                    disabledLeadingIconColor = null,
                    errorLeadingIconColor = null,
                    focusedTrailingIconColor = null,
                    unfocusedTrailingIconColor = null,
                    disabledTrailingIconColor = null,
                    errorTrailingIconColor = null,
                    focusedLabelColor = null,
                    unfocusedLabelColor = null,
                    disabledLabelColor = null,
                    errorLabelColor = null,
                    focusedPlaceholderColor = null,
                    unfocusedPlaceholderColor = null,
                    disabledPlaceholderColor = null,
                    errorPlaceholderColor = null,
                    focusedSupportingTextColor = null,
                    unfocusedSupportingTextColor = null,
                    disabledSupportingTextColor = null,
                    errorSupportingTextColor = null,
                    focusedPrefixColor = null,
                    unfocusedPrefixColor = null,
                    disabledPrefixColor = null,
                    errorPrefixColor = null,
                    focusedSuffixColor = null,
                    unfocusedSuffixColor = null,
                    disabledSuffixColor = null,
                    errorSuffixColor = null
                ),
                decoded
            )
        }
    }
}
