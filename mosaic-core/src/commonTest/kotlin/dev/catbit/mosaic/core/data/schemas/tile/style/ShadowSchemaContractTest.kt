package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ShadowSchemaContractTest {

    @Test
    fun shadowSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ShadowSchema.serializer(),
        ShadowSchema(
            elevation = ElevationSchema.Dp(
                value = 6
            ),
            shape = ShapeSchema.Circle,
            clip = true,
            ambientColor = ColorSchema.Hex(
                value = "value"
            ),
            spotColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "elevation", "shape", "clip", "ambientColor", "spotColor"
    )

    @Test
    fun shadowSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ShadowSchema.serializer(),
        ShadowSchema(
            elevation = ElevationSchema.Dp(
                value = 7
            ),
            shape = null,
            clip = null,
            ambientColor = null,
            spotColor = null
        ),
        """{"elevation":{"type":"dp","value":7}}"""
    )
}
