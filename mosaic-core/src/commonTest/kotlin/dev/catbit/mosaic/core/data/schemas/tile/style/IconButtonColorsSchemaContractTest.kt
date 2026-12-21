package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class IconButtonColorsSchemaContractTest {

    @Test
    fun iconButtonColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        IconButtonColorsSchema.serializer(),
        IconButtonColorsSchema(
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
    fun iconButtonColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        IconButtonColorsSchema.serializer(),
        IconButtonColorsSchema(
            containerColor = null,
            contentColor = null,
            disabledContainerColor = null,
            disabledContentColor = null
        ),
        """{}"""
    )
}
