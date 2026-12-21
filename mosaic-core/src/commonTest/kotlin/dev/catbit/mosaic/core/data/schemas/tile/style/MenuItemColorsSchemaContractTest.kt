package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class MenuItemColorsSchemaContractTest {

    @Test
    fun menuItemColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        MenuItemColorsSchema.serializer(),
        MenuItemColorsSchema(
            textColor = ColorSchema.Hex(
                value = "value"
            ),
            leadingIconColor = ColorSchema.Hex(
                value = "value"
            ),
            trailingIconColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledTextColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledLeadingIconColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledTrailingIconColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "textColor", "leadingIconColor", "trailingIconColor", "disabledTextColor", "disabledLeadingIconColor", "disabledTrailingIconColor"
    )

    @Test
    fun menuItemColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        MenuItemColorsSchema.serializer(),
        MenuItemColorsSchema(
            textColor = null,
            leadingIconColor = null,
            trailingIconColor = null,
            disabledTextColor = null,
            disabledLeadingIconColor = null,
            disabledTrailingIconColor = null
        ),
        """{}"""
    )
}
