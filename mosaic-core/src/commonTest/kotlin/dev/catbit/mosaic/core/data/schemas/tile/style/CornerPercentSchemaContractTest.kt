package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class CornerPercentSchemaContractTest {

    @Test
    fun cornerPercentSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        CornerPercentSchema.serializer(),
        CornerPercentSchema(
            topStart = 2,
            topEnd = 3,
            bottomStart = 4,
            bottomEnd = 5
        ),
        "topStart", "topEnd", "bottomStart", "bottomEnd"
    )
}
