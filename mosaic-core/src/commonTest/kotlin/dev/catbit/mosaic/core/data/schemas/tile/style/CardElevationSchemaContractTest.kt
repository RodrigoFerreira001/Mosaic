package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class CardElevationSchemaContractTest {

    @Test
    fun cardElevationSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        CardElevationSchema.serializer(),
        CardElevationSchema(
            defaultElevation = ElevationSchema.Dp(
                value = 6
            ),
            pressedElevation = ElevationSchema.Dp(
                value = 7
            ),
            focusedElevation = ElevationSchema.Dp(
                value = 8
            ),
            hoveredElevation = ElevationSchema.Dp(
                value = 9
            ),
            draggedElevation = ElevationSchema.Dp(
                value = 10
            ),
            disabledElevation = ElevationSchema.Dp(
                value = 2
            )
        ),
        "defaultElevation", "pressedElevation", "focusedElevation", "hoveredElevation", "draggedElevation", "disabledElevation"
    )

    @Test
    fun cardElevationSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        CardElevationSchema.serializer(),
        CardElevationSchema(
            defaultElevation = null,
            pressedElevation = null,
            focusedElevation = null,
            hoveredElevation = null,
            draggedElevation = null,
            disabledElevation = null
        ),
        """{}"""
    )
}
