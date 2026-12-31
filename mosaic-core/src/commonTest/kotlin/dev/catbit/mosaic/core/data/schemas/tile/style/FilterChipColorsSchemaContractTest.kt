package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class FilterChipColorsSchemaContractTest {

    @Test
    fun filterChipColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            FilterChipColorsSchema(
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                labelColor = ColorSchema.Hex(
                    value = "value"
                ),
                iconColor = ColorSchema.Hex(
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

        val wire = whenever { Contract.roundTrip(FilterChipColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("containerColor", "labelColor", "iconColor", "disabledContainerColor", "disabledLabelColor", "disabledLeadingIconColor", "disabledTrailingIconColor", "selectedContainerColor", "disabledSelectedContainerColor", "selectedLabelColor", "selectedLeadingIconColor", "selectedTrailingIconColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun filterChipColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(FilterChipColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                FilterChipColorsSchema(
                    containerColor = null,
                    labelColor = null,
                    iconColor = null,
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
