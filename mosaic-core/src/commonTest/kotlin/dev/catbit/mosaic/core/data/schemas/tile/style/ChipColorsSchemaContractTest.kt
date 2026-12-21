package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ChipColorsSchemaContractTest {

    @Test
    fun chipColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ChipColorsSchema.serializer(),
        ChipColorsSchema(
            containerColor = ColorSchema.Hex(
                value = "value"
            ),
            labelColor = ColorSchema.Hex(
                value = "value"
            ),
            leadingIconContentColor = ColorSchema.Hex(
                value = "value"
            ),
            trailingIconContentColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledLabelColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledLeadingIconContentColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledTrailingIconContentColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "containerColor", "labelColor", "leadingIconContentColor", "trailingIconContentColor", "disabledContainerColor", "disabledLabelColor", "disabledLeadingIconContentColor", "disabledTrailingIconContentColor"
    )

    @Test
    fun chipColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ChipColorsSchema.serializer(),
        ChipColorsSchema(
            containerColor = null,
            labelColor = null,
            leadingIconContentColor = null,
            trailingIconContentColor = null,
            disabledContainerColor = null,
            disabledLabelColor = null,
            disabledLeadingIconContentColor = null,
            disabledTrailingIconContentColor = null
        ),
        """{}"""
    )
}
