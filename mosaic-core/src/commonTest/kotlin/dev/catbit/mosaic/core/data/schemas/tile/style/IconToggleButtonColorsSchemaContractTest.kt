package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class IconToggleButtonColorsSchemaContractTest {

    @Test
    fun iconToggleButtonColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            IconToggleButtonColorsSchema(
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

        val wire = whenever { Contract.roundTrip(IconToggleButtonColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("containerColor", "contentColor", "disabledContainerColor", "disabledContentColor", "checkedContainerColor", "checkedContentColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun iconToggleButtonColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(IconToggleButtonColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                IconToggleButtonColorsSchema(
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
