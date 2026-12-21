package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class FloatingActionButtonElevationSchemaContractTest {

    @Test
    fun floatingActionButtonElevationSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        FloatingActionButtonElevationSchema.serializer(),
        FloatingActionButtonElevationSchema(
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
            )
        ),
        "defaultElevation", "pressedElevation", "focusedElevation", "hoveredElevation"
    )

    @Test
    fun floatingActionButtonElevationSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        FloatingActionButtonElevationSchema.serializer(),
        FloatingActionButtonElevationSchema(
            defaultElevation = null,
            pressedElevation = null,
            focusedElevation = null,
            hoveredElevation = null
        ),
        """{}"""
    )
}
