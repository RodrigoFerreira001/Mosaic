package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class PaddingSchemaContractTest {

    @Test
    fun paddingSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PaddingSchema.serializer(),
        PaddingSchema(
            top = 7,
            end = 8,
            bottom = 9,
            start = 10
        ),
        "top", "end", "bottom", "start"
    )
}
