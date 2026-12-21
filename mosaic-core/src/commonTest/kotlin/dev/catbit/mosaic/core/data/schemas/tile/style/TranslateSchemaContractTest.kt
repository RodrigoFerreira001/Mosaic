package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class TranslateSchemaContractTest {

    @Test
    fun translateSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        TranslateSchema.serializer(),
        TranslateSchema(
            x = 5,
            y = 6
        ),
        "x", "y"
    )

    @Test
    fun translateSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        TranslateSchema.serializer(),
        TranslateSchema(
            x = 0,
            y = 0
        ),
        """{}"""
    )
}
