package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ToggleButtonColorsSchemaContractTest {

    @Test
    fun toggleButtonColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ToggleButtonColorsSchema(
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
                ),
                checkedContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                checkedContentColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ToggleButtonColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("containerColor", "contentColor", "disabledContainerColor", "disabledContentColor", "checkedContainerColor", "checkedContentColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun toggleButtonColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(ToggleButtonColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                ToggleButtonColorsSchema(
                    containerColor = null,
                    contentColor = null,
                    disabledContainerColor = null,
                    disabledContentColor = null,
                    checkedContainerColor = null,
                    checkedContentColor = null
                ),
                decoded
            )
        }
    }
}
