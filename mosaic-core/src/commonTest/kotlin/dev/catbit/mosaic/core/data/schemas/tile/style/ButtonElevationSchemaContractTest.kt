package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ButtonElevationSchemaContractTest {

    @Test
    fun buttonElevationSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ButtonElevationSchema.serializer(),
        ButtonElevationSchema(
            defaultElevation = ElevationSchema.Dp(
                value = 10
            ),
            pressedElevation = ElevationSchema.Dp(
                value = 2
            ),
            focusedElevation = ElevationSchema.Dp(
                value = 3
            ),
            hoveredElevation = ElevationSchema.Dp(
                value = 4
            ),
            disabledElevation = ElevationSchema.Dp(
                value = 5
            )
        ),
        "defaultElevation", "pressedElevation", "focusedElevation", "hoveredElevation", "disabledElevation"
    )

    @Test
    fun buttonElevationSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ButtonElevationSchema.serializer(),
        ButtonElevationSchema(
            defaultElevation = null,
            pressedElevation = null,
            focusedElevation = null,
            hoveredElevation = null,
            disabledElevation = null
        ),
        """{}"""
    )
}
