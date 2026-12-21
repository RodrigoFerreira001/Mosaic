package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class SliderColorsSchemaContractTest {

    @Test
    fun sliderColorsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        SliderColorsSchema.serializer(),
        SliderColorsSchema(
            thumbColor = ColorSchema.Hex(
                value = "value"
            ),
            activeTrackColor = ColorSchema.Hex(
                value = "value"
            ),
            activeTickColor = ColorSchema.Hex(
                value = "value"
            ),
            inactiveTrackColor = ColorSchema.Hex(
                value = "value"
            ),
            inactiveTickColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledThumbColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledActiveTrackColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledActiveTickColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledInactiveTrackColor = ColorSchema.Hex(
                value = "value"
            ),
            disabledInactiveTickColor = ColorSchema.Hex(
                value = "value"
            )
        ),
        "thumbColor", "activeTrackColor", "activeTickColor", "inactiveTrackColor", "inactiveTickColor", "disabledThumbColor", "disabledActiveTrackColor", "disabledActiveTickColor", "disabledInactiveTrackColor", "disabledInactiveTickColor"
    )

    @Test
    fun sliderColorsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        SliderColorsSchema.serializer(),
        SliderColorsSchema(
            thumbColor = null,
            activeTrackColor = null,
            activeTickColor = null,
            inactiveTrackColor = null,
            inactiveTickColor = null,
            disabledThumbColor = null,
            disabledActiveTrackColor = null,
            disabledActiveTickColor = null,
            disabledInactiveTrackColor = null,
            disabledInactiveTickColor = null
        ),
        """{}"""
    )
}
