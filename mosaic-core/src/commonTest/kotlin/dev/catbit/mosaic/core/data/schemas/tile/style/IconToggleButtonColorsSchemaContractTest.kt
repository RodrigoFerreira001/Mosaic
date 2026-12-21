package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class IconToggleButtonColorsSchemaContractTest {

    @Test
    fun iconToggleButtonColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        IconToggleButtonColorsSchema.serializer(),
        IconToggleButtonColorsSchema(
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
    fun iconToggleButtonColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        IconToggleButtonColorsSchema.serializer(),
        IconToggleButtonColorsSchema(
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
