package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class IconButtonColorsSchemaContractTest {

    @Test
    fun iconButtonColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            IconButtonColorsSchema(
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

        val wire = whenever { Contract.roundTrip(IconButtonColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("containerColor", "contentColor", "disabledContainerColor", "disabledContentColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun iconButtonColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(IconButtonColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                IconButtonColorsSchema(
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
