package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class MenuItemColorsSchemaContractTest {

    @Test
    fun menuItemColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            MenuItemColorsSchema(
                textColor = ColorSchema.Hex(
                    value = "value"
                ),
                leadingIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                trailingIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledTextColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledLeadingIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledTrailingIconColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(MenuItemColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("textColor", "leadingIconColor", "trailingIconColor", "disabledTextColor", "disabledLeadingIconColor", "disabledTrailingIconColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun menuItemColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(MenuItemColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                MenuItemColorsSchema(
                    textColor = null,
                    leadingIconColor = null,
                    trailingIconColor = null,
                    disabledTextColor = null,
                    disabledLeadingIconColor = null,
                    disabledTrailingIconColor = null
                ),
                decoded
            )
        }
    }
}
