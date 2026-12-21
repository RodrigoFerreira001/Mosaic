package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ClipSchemaContractTest {

    @Test
    fun clipSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ClipSchema.serializer(),
        ClipSchema(
            shape = ShapeSchema.Circle
        ),
        "shape"
    )
}
