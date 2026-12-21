package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ButtonColorsSchemaContractTest {

    @Test
    fun buttonColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ButtonColorsSchema.serializer(),
        ButtonColorsSchema(
            containerColor = ColorSchema.Hex(
                value = "value"
            ),
            contentColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledContentColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "containerColor", "contentColor", "disabledContainerColor", "disabledContentColor"
    )

    @Test
    fun buttonColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ButtonColorsSchema.serializer(),
        ButtonColorsSchema(
            containerColor = null,
            contentColor = null,
            disabledContainerColor = null,
            disabledContentColor = null
        ),
        """{}"""
    )
}
