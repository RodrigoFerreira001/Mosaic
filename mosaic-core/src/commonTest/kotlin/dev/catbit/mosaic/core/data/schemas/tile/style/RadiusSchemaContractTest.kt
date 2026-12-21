package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class RadiusSchemaContractTest {

    @Test
    fun radiusSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        RadiusSchema.serializer(),
        RadiusSchema(
            topStart = 2,
            topEnd = 3,
            bottomStart = 4,
            bottomEnd = 5
        ),
        "topStart", "topEnd", "bottomStart", "bottomEnd"
    )
}
