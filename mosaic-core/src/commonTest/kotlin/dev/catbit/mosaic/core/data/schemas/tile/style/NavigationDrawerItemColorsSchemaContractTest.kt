package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class NavigationDrawerItemColorsSchemaContractTest {

    @Test
    fun navigationDrawerItemColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        NavigationDrawerItemColorsSchema.serializer(),
        NavigationDrawerItemColorsSchema(
            selectedContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            unselectedContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedIconColor = ColorSchema.Hex(
                value = "value"
            ),
            unselectedIconColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedTextColor = ColorSchema.Hex(
                value = "value"
            ),
            unselectedTextColor = ColorSchema.Hex(
                value = "value"
            ),
            selectedBadgeColor = ColorSchema.Hex(
                value = "value"
            ),
            unselectedBadgeColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "selectedContainerColor", "unselectedContainerColor", "selectedIconColor", "unselectedIconColor", "selectedTextColor", "unselectedTextColor", "selectedBadgeColor", "unselectedBadgeColor"
    )

    @Test
    fun navigationDrawerItemColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        NavigationDrawerItemColorsSchema.serializer(),
        NavigationDrawerItemColorsSchema(
            selectedContainerColor = null,
            unselectedContainerColor = null,
            selectedIconColor = null,
            unselectedIconColor = null,
            selectedTextColor = null,
            unselectedTextColor = null,
            selectedBadgeColor = null,
            unselectedBadgeColor = null
        ),
        """{}"""
    )
}
