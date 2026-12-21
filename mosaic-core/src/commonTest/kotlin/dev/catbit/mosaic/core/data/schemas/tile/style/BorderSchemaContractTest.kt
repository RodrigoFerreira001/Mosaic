package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class BorderSchemaContractTest {

    @Test
    fun borderSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        BorderSchema.serializer(),
        BorderSchema(
            color = ColorSchema.Hex(
                value = "value"
            ),
            thickness = 3,
            radius = RadiusSchema(
                topStart = 4,
                topEnd = 5,
                bottomStart = 6,
                bottomEnd = 7
            )
        ),
        "color", "thickness", "radius"
    )

    @Test
    fun borderSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        BorderSchema.serializer(),
        BorderSchema(
            color = ColorSchema.Hex(
                value = "value"
            ),
            thickness = 8,
            radius = null
        ),
        """{"color":{"type":"hex","value":"value"},"thickness":8}"""
    )
}
