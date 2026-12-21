package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class WideNavigationRailColorsSchemaContractTest {

    @Test
    fun wideNavigationRailColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        WideNavigationRailColorsSchema.serializer(),
        WideNavigationRailColorsSchema(
            containerColor = ColorSchema.Hex(
                value = "value"
            ),
            contentColor = ColorSchema.Hex(
                value = "value"
            ),
            modalContainerColor = ColorSchema.Hex(
                value = "value"
            ),
            modalScrimColor = ColorSchema.Hex(
                value = "value"
            ),
            modalContentColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "containerColor", "contentColor", "modalContainerColor", "modalScrimColor", "modalContentColor"
    )

    @Test
    fun wideNavigationRailColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        WideNavigationRailColorsSchema.serializer(),
        WideNavigationRailColorsSchema(
            containerColor = null,
            contentColor = null,
            modalContainerColor = null,
            modalScrimColor = null,
            modalContentColor = null
        ),
        """{}"""
    )
}
