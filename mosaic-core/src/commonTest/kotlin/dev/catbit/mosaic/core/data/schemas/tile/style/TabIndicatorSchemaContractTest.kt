package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class TabIndicatorSchemaContractTest {

    @Test
    fun tabIndicatorSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        TabIndicatorSchema.serializer(),
        TabIndicatorSchema(
            color = ColorSchema.Hex(
                value = "value"
            ),
            width = 3,
            height = 4,
            shape = ShapeSchema.Circle
        ),
        "color", "width", "height", "shape"
    )

    @Test
    fun tabIndicatorSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        TabIndicatorSchema.serializer(),
        TabIndicatorSchema(
            color = null,
            width = null,
            height = null,
            shape = null
        ),
        """{}"""
    )
}
