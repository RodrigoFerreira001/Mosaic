package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigationItemColorsSchemaContractTest {

    @Test
    fun navigationItemColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            NavigationItemColorsSchema(
                selectedIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedTextColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedIndicatorColor = ColorSchema.Hex(
                    value = "value"
                ),
                unselectedIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                unselectedTextColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                disabledTextColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(NavigationItemColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("selectedIconColor", "selectedTextColor", "selectedIndicatorColor", "unselectedIconColor", "unselectedTextColor", "disabledIconColor", "disabledTextColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun navigationItemColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(NavigationItemColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                NavigationItemColorsSchema(
                    selectedIconColor = null,
                    selectedTextColor = null,
                    selectedIndicatorColor = null,
                    unselectedIconColor = null,
                    unselectedTextColor = null,
                    disabledIconColor = null,
                    disabledTextColor = null
                ),
                decoded
            )
        }
    }
}
