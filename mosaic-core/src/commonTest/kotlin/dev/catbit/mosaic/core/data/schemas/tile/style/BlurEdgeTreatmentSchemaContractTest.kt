package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class BlurEdgeTreatmentSchemaContractTest {

    @Test
    fun shapeTravelsWithEveryField() = Contract.assertRoundTrip(
        BlurEdgeTreatmentSchema.serializer(),
        BlurEdgeTreatmentSchema.Shape(
            shape = ShapeSchema.Circle
        ),
        "type", "shape"
    )
}
