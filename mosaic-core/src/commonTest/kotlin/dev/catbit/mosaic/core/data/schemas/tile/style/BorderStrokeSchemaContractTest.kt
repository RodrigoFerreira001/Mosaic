package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class BorderStrokeSchemaContractTest {

    @Test
    fun borderStrokeSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        BorderStrokeSchema.serializer(),
        BorderStrokeSchema(
            color = ColorSchema.Hex(
                value = "value"
            ),
            thickness = 9
        ),
        "color", "thickness"
    )
}
