package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class MarginSchemaContractTest {

    @Test
    fun marginSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        MarginSchema.serializer(),
        MarginSchema(
            top = 10,
            end = 2,
            bottom = 3,
            start = 4
        ),
        "top", "end", "bottom", "start"
    )
}
