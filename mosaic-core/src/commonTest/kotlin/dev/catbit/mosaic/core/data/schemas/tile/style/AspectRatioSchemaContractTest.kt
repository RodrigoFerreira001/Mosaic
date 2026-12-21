package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class AspectRatioSchemaContractTest {

    @Test
    fun aspectRatioSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        AspectRatioSchema.serializer(),
        AspectRatioSchema(
            ratio = 0.625f,
            matchHeightConstraintsFirst = true
        ),
        "ratio", "matchHeightConstraintsFirst"
    )

    @Test
    fun aspectRatioSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        AspectRatioSchema.serializer(),
        AspectRatioSchema(
            ratio = 0.75f,
            matchHeightConstraintsFirst = null
        ),
        """{"ratio":0.75}"""
    )
}
