package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class OffsetSchemaContractTest {

    @Test
    fun offsetSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        OffsetSchema.serializer(),
        OffsetSchema(
            x = 5,
            y = 6
        ),
        "x", "y"
    )

    @Test
    fun offsetSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        OffsetSchema.serializer(),
        OffsetSchema(
            x = null,
            y = null
        ),
        """{}"""
    )
}
