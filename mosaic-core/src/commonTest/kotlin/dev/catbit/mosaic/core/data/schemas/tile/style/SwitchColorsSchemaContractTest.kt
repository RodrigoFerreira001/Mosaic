package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class SwitchColorsSchemaContractTest {

    @Test
    fun switchColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        SwitchColorsSchema.serializer(),
        SwitchColorsSchema(
            checkedThumbColor = ColorSchema.Hex(
                value = "value"
            ),
            checkedTrackColor = ColorSchema.Hex(
                value = "value"
            ),
            checkedBorderColor = ColorSchema.Hex(
                value = "value"
            ),
            checkedIconColor = ColorSchema.Hex(
                value = "value"
            ),
            uncheckedThumbColor = ColorSchema.Hex(
                value = "value"
            ),
            uncheckedTrackColor = ColorSchema.Hex(
                value = "value"
            ),
            uncheckedBorderColor = ColorSchema.Hex(
                value = "value"
            ),
            uncheckedIconColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledCheckedThumbColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledCheckedTrackColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledCheckedBorderColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledCheckedIconColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledUncheckedThumbColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledUncheckedTrackColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledUncheckedBorderColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledUncheckedIconColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "checkedThumbColor", "checkedTrackColor", "checkedBorderColor", "checkedIconColor", "uncheckedThumbColor", "uncheckedTrackColor", "uncheckedBorderColor", "uncheckedIconColor", "disabledCheckedThumbColor", "disabledCheckedTrackColor", "disabledCheckedBorderColor", "disabledCheckedIconColor", "disabledUncheckedThumbColor", "disabledUncheckedTrackColor", "disabledUncheckedBorderColor", "disabledUncheckedIconColor"
    )

    @Test
    fun switchColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        SwitchColorsSchema.serializer(),
        SwitchColorsSchema(
            checkedThumbColor = null,
            checkedTrackColor = null,
            checkedBorderColor = null,
            checkedIconColor = null,
            uncheckedThumbColor = null,
            uncheckedTrackColor = null,
            uncheckedBorderColor = null,
            uncheckedIconColor = null,
            disabledCheckedThumbColor = null,
            disabledCheckedTrackColor = null,
            disabledCheckedBorderColor = null,
            disabledCheckedIconColor = null,
            disabledUncheckedThumbColor = null,
            disabledUncheckedTrackColor = null,
            disabledUncheckedBorderColor = null,
            disabledUncheckedIconColor = null
        ),
        """{}"""
    )
}
