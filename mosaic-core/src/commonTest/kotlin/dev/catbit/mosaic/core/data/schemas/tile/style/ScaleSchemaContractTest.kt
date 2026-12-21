package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ScaleSchemaContractTest {

    @Test
    fun scaleSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ScaleSchema.serializer(),
        ScaleSchema(
            x = 0.25f,
            y = 0.375f
        ),
        "x", "y"
    )

    @Test
    fun scaleSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ScaleSchema.serializer(),
        ScaleSchema(
            x = 0.5f,
            y = null
        ),
        """{"x":0.5}"""
    )
}
