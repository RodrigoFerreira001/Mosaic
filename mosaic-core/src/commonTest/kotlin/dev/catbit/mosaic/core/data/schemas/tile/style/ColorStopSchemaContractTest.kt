package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ColorStopSchemaContractTest {

    @Test
    fun colorStopSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ColorStopSchema.serializer(),
        ColorStopSchema(
            color = ColorSchema.Hex(
                value = "value"
            ),
            stop = 0.625f
        ),
        "color", "stop"
    )

    @Test
    fun colorStopSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ColorStopSchema.serializer(),
        ColorStopSchema(
            color = ColorSchema.Hex(
                value = "value"
            ),
            stop = null
        ),
        """{"color":{"type":"hex","value":"value"}}"""
    )
}
