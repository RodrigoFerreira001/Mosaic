package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class PainterSchemaContractTest {

    @Test
    fun resourceTravelsWithEveryField() = Contract.assertRoundTrip(
        PainterSchema.serializer(),
        PainterSchema.Resource(
            resourceName = "resourceName"
        ),
        "type", "resourceName"
    )

    @Test
    fun colorTravelsWithEveryField() = Contract.assertRoundTrip(
        PainterSchema.serializer(),
        PainterSchema.Color(
            color = ColorSchema.Hex(
                value = "value"
            )
        ),
        "type", "color"
    )
}
