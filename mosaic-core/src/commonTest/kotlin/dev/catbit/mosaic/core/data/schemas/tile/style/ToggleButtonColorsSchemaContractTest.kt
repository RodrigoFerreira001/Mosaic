package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ToggleButtonColorsSchemaContractTest {

    @Test
    fun toggleButtonColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ToggleButtonColorsSchema.serializer(),
        ToggleButtonColorsSchema(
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
            ),
            checkedContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            checkedContentColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "containerColor", "contentColor", "disabledContainerColor", "disabledContentColor", "checkedContainerColor", "checkedContentColor"
    )

    @Test
    fun toggleButtonColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ToggleButtonColorsSchema.serializer(),
        ToggleButtonColorsSchema(
            containerColor = null,
            contentColor = null,
            disabledContainerColor = null,
            disabledContentColor = null,
            checkedContainerColor = null,
            checkedContentColor = null
        ),
        """{}"""
    )
}
