package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class TextSelectionColorsSchemaContractTest {

    @Test
    fun textSelectionColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TextSelectionColorsSchema(
                handleColor = ColorSchema.Hex(
                    value = "value"
                ),
                backgroundColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(TextSelectionColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("handleColor", "backgroundColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun textSelectionColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(TextSelectionColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                TextSelectionColorsSchema(
                    handleColor = null,
                    backgroundColor = null
                ),
                decoded
            )
        }
    }
}
