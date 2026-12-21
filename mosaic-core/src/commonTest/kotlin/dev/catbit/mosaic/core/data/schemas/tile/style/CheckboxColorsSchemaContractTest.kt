package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class CheckboxColorsSchemaContractTest {

    @Test
    fun checkboxColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        CheckboxColorsSchema.serializer(),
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
        ),
        "checkedCheckmarkColor", "uncheckedCheckmarkColor", "disabledCheckmarkColor", "checkedBoxColor", "uncheckedBoxColor", "disabledCheckedBoxColor", "disabledUncheckedBoxColor", "disabledIndeterminateBoxColor", "checkedBorderColor", "uncheckedBorderColor", "disabledBorderColor", "disabledUncheckedBorderColor", "disabledIndeterminateBorderColor"
    )

    @Test
    fun checkboxColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        CheckboxColorsSchema.serializer(),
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
        """{}"""
    )
}
