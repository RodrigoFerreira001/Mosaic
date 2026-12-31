package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class CardColorsSchemaContractTest {

    @Test
    fun cardColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            CardColorsSchema(
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                contentColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledContentColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(CardColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("containerColor", "contentColor", "disabledContainerColor", "disabledContentColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun cardColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(CardColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                CardColorsSchema(
                    containerColor = null,
                    contentColor = null,
                    disabledContainerColor = null,
                    disabledContentColor = null
                ),
                decoded
            )
        }
    }
}
