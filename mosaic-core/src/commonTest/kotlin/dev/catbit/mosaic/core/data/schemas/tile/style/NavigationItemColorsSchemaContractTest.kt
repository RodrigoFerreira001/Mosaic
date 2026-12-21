package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class NavigationItemColorsSchemaContractTest {

    @Test
    fun navigationItemColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        NavigationItemColorsSchema.serializer(),
        NavigationItemColorsSchema(
            selectedIconColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedTextColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedIndicatorColor = ColorSchema.Hex(
                value = "value"
            ),
            unselectedIconColor = ColorSchema.Hex(
                value = "value"
            ),
            unselectedTextColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledIconColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledTextColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "selectedIconColor", "selectedTextColor", "selectedIndicatorColor", "unselectedIconColor", "unselectedTextColor", "disabledIconColor", "disabledTextColor"
    )

    @Test
    fun navigationItemColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        NavigationItemColorsSchema.serializer(),
        NavigationItemColorsSchema(
            selectedIconColor = null,
            selectedTextColor = null,
            selectedIndicatorColor = null,
            unselectedIconColor = null,
            unselectedTextColor = null,
            disabledIconColor = null,
            disabledTextColor = null
        ),
        """{}"""
    )
}
