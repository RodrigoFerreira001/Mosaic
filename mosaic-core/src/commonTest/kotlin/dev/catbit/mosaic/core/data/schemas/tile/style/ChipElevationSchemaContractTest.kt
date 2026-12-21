package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ChipElevationSchemaContractTest {

    @Test
    fun chipElevationSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ChipElevationSchema.serializer(),
        ChipElevationSchema(
            elevation = ElevationSchema.Dp(
                value = 3
            ),
            pressedElevation = ElevationSchema.Dp(
                value = 4
            ),
            focusedElevation = ElevationSchema.Dp(
                value = 5
            ),
            hoveredElevation = ElevationSchema.Dp(
                value = 6
            ),
            draggedElevation = ElevationSchema.Dp(
                value = 7
            ),
            disabledElevation = ElevationSchema.Dp(
                value = 8
            )
        ),
        "elevation", "pressedElevation", "focusedElevation", "hoveredElevation", "draggedElevation", "disabledElevation"
    )

    @Test
    fun chipElevationSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ChipElevationSchema.serializer(),
        ChipElevationSchema(
            elevation = null,
            pressedElevation = null,
            focusedElevation = null,
            hoveredElevation = null,
            draggedElevation = null,
            disabledElevation = null
        ),
        """{}"""
    )
}
