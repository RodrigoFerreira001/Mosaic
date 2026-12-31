package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class CheckboxColorsSchemaContractTest {

    @Test
    fun checkboxColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            CheckboxColorsSchema(
                checkedCheckmarkColor = ColorSchema.Hex(
                    value = "value"
                ),
                uncheckedCheckmarkColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledCheckmarkColor = ColorSchema.Hex(
                    value = "value"
                ),
                checkedBoxColor = ColorSchema.Hex(
                    value = "value"
                ),
                uncheckedBoxColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledCheckedBoxColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledUncheckedBoxColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledIndeterminateBoxColor = ColorSchema.Hex(
                    value = "value"
                ),
                checkedBorderColor = ColorSchema.Hex(
                    value = "value"
                ),
                uncheckedBorderColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledBorderColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledUncheckedBorderColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledIndeterminateBorderColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(CheckboxColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("checkedCheckmarkColor", "uncheckedCheckmarkColor", "disabledCheckmarkColor", "checkedBoxColor", "uncheckedBoxColor", "disabledCheckedBoxColor", "disabledUncheckedBoxColor", "disabledIndeterminateBoxColor", "checkedBorderColor", "uncheckedBorderColor", "disabledBorderColor", "disabledUncheckedBorderColor", "disabledIndeterminateBorderColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun checkboxColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(CheckboxColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                CheckboxColorsSchema(
                    checkedCheckmarkColor = null,
                    uncheckedCheckmarkColor = null,
                    disabledCheckmarkColor = null,
                    checkedBoxColor = null,
                    uncheckedBoxColor = null,
                    disabledCheckedBoxColor = null,
                    disabledUncheckedBoxColor = null,
                    disabledIndeterminateBoxColor = null,
                    checkedBorderColor = null,
                    uncheckedBorderColor = null,
                    disabledBorderColor = null,
                    disabledUncheckedBorderColor = null,
                    disabledIndeterminateBorderColor = null
                ),
                decoded
            )
        }
    }
}
