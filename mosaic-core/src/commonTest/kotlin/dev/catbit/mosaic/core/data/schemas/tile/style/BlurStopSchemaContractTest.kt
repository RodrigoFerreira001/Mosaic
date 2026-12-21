package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class BlurStopSchemaContractTest {

    @Test
    fun blurStopSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        BlurStopSchema.serializer(),
        BlurStopSchema(
            fraction = 0.75f,
            radius = 2
        ),
        "fraction", "radius"
    )
}
