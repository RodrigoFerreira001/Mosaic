package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class InputChipColorsSchemaContractTest {

    @Test
    fun inputChipColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            InputChipColorsSchema(
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                labelColor = ColorSchema.Hex(
                    value = "value"
                ),
                leadingIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                trailingIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledLabelColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledLeadingIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledTrailingIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledSelectedContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedLabelColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedLeadingIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedTrailingIconColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(InputChipColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("containerColor", "labelColor", "leadingIconColor", "trailingIconColor", "disabledContainerColor", "disabledLabelColor", "disabledLeadingIconColor", "disabledTrailingIconColor", "selectedContainerColor", "disabledSelectedContainerColor", "selectedLabelColor", "selectedLeadingIconColor", "selectedTrailingIconColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun inputChipColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(InputChipColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                InputChipColorsSchema(
                    containerColor = null,
                    labelColor = null,
                    leadingIconColor = null,
                    trailingIconColor = null,
                    disabledContainerColor = null,
                    disabledLabelColor = null,
                    disabledLeadingIconColor = null,
                    disabledTrailingIconColor = null,
                    selectedContainerColor = null,
                    disabledSelectedContainerColor = null,
                    selectedLabelColor = null,
                    selectedLeadingIconColor = null,
                    selectedTrailingIconColor = null
                ),
                decoded
            )
        }
    }
}
