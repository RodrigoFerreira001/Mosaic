package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class FloatRangeSchemaContractTest {

    @Test
    fun floatRangeSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        FloatRangeSchema.serializer(),
        FloatRangeSchema(
            start = 0.625f,
            end = 0.75f
        ),
        "start", "end"
    )
}
