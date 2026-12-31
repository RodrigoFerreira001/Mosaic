package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class RadioButtonColorsSchemaContractTest {

    @Test
    fun radioButtonColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            RadioButtonColorsSchema(
                selectedColor = ColorSchema.Hex(
                    value = "value"
                ),
                unselectedColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledSelectedColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledUnselectedColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(RadioButtonColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("selectedColor", "unselectedColor", "disabledSelectedColor", "disabledUnselectedColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun radioButtonColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(RadioButtonColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                RadioButtonColorsSchema(
                    selectedColor = null,
                    unselectedColor = null,
                    disabledSelectedColor = null,
                    disabledUnselectedColor = null
                ),
                decoded
            )
        }
    }
}
