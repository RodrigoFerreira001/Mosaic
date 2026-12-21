package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ListItemElevationSchemaContractTest {

    @Test
    fun listItemElevationSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ListItemElevationSchema.serializer(),
        ListItemElevationSchema(
            elevation = ElevationSchema.Dp(
                value = 8
            ),
            draggedElevation = ElevationSchema.Dp(
                value = 9
            )
        ),
        "elevation", "draggedElevation"
    )

    @Test
    fun listItemElevationSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ListItemElevationSchema.serializer(),
        ListItemElevationSchema(
            elevation = null,
            draggedElevation = null
        ),
        """{}"""
    )
}
