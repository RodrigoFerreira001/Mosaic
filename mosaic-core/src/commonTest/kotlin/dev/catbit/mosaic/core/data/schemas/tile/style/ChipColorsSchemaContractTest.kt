package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ChipColorsSchemaContractTest {

    @Test
    fun chipColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ChipColorsSchema(
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                labelColor = ColorSchema.Hex(
                    value = "value"
                ),
                leadingIconContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                trailingIconContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledLabelColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledLeadingIconContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledTrailingIconContentColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ChipColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("containerColor", "labelColor", "leadingIconContentColor", "trailingIconContentColor", "disabledContainerColor", "disabledLabelColor", "disabledLeadingIconContentColor", "disabledTrailingIconContentColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun chipColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(ChipColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                ChipColorsSchema(
                    containerColor = null,
                    labelColor = null,
                    leadingIconContentColor = null,
                    trailingIconContentColor = null,
                    disabledContainerColor = null,
                    disabledLabelColor = null,
                    disabledLeadingIconContentColor = null,
                    disabledTrailingIconContentColor = null
                ),
                decoded
            )
        }
    }
}
