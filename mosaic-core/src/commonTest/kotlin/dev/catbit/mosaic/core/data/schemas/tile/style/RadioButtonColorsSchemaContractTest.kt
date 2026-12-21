package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class RadioButtonColorsSchemaContractTest {

    @Test
    fun radioButtonColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        RadioButtonColorsSchema.serializer(),
        RadioButtonColorsSchema(
            selectedColor = ColorSchema.Hex(
                value = "value"
            ),
            unselectedColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledSelectedColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledUnselectedColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "selectedColor", "unselectedColor", "disabledSelectedColor", "disabledUnselectedColor"
    )

    @Test
    fun radioButtonColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        RadioButtonColorsSchema.serializer(),
        RadioButtonColorsSchema(
            selectedColor = null,
            unselectedColor = null,
            disabledSelectedColor = null,
            disabledUnselectedColor = null
        ),
        """{}"""
    )
}
