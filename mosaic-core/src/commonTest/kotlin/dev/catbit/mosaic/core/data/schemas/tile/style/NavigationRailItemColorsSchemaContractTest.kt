package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class NavigationRailItemColorsSchemaContractTest {

    @Test
    fun navigationRailItemColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        NavigationRailItemColorsSchema.serializer(),
        NavigationRailItemColorsSchema(
            selectedIconColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedTextColor = ColorSchema.Hex(
                value = "value"
            ),
            indicatorColor = ColorSchema.Hex(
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
        "selectedIconColor", "selectedTextColor", "indicatorColor", "unselectedIconColor", "unselectedTextColor", "disabledIconColor", "disabledTextColor"
    )

    @Test
    fun navigationRailItemColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        NavigationRailItemColorsSchema.serializer(),
        NavigationRailItemColorsSchema(
            selectedIconColor = null,
            selectedTextColor = null,
            indicatorColor = null,
            unselectedIconColor = null,
            unselectedTextColor = null,
            disabledIconColor = null,
            disabledTextColor = null
        ),
        """{}"""
    )
}
