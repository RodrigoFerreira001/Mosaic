package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class SliderColorsSchemaContractTest {

    @Test
    fun sliderColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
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
            )
        }

        val wire = whenever { Contract.roundTrip(SliderColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("thumbColor", "activeTrackColor", "activeTickColor", "inactiveTrackColor", "inactiveTickColor", "disabledThumbColor", "disabledActiveTrackColor", "disabledActiveTickColor", "disabledInactiveTrackColor", "disabledInactiveTickColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun sliderColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(SliderColorsSchema.serializer(), payload) }

        then {
            assertEquals(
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
                decoded
            )
        }
    }
}
