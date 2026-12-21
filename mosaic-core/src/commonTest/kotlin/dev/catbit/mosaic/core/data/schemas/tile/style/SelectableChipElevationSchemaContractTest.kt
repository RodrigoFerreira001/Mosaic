package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class SelectableChipElevationSchemaContractTest {

    @Test
    fun selectableChipElevationSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        SelectableChipElevationSchema.serializer(),
        SelectableChipElevationSchema(
            elevation = ElevationSchema.Dp(
                value = 9
            ),
            pressedElevation = ElevationSchema.Dp(
                value = 10
            ),
            focusedElevation = ElevationSchema.Dp(
                value = 2
            ),
            hoveredElevation = ElevationSchema.Dp(
                value = 3
            ),
            draggedElevation = ElevationSchema.Dp(
                value = 4
            ),
            disabledElevation = ElevationSchema.Dp(
                value = 5
            )
        ),
        "elevation", "pressedElevation", "focusedElevation", "hoveredElevation", "draggedElevation", "disabledElevation"
    )

    @Test
    fun selectableChipElevationSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        SelectableChipElevationSchema.serializer(),
        SelectableChipElevationSchema(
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
