package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class TextSelectionColorsSchemaContractTest {

    @Test
    fun textSelectionColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        TextSelectionColorsSchema.serializer(),
        TextSelectionColorsSchema(
            handleColor = ColorSchema.Hex(
                value = "value"
            ),
            backgroundColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "handleColor", "backgroundColor"
    )

    @Test
    fun textSelectionColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        TextSelectionColorsSchema.serializer(),
        TextSelectionColorsSchema(
            handleColor = null,
            backgroundColor = null
        ),
        """{}"""
    )
}
