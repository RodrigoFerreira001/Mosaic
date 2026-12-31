package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigationRailItemColorsSchemaContractTest {

    @Test
    fun navigationRailItemColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            NavigationRailItemColorsSchema(
                selectedIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedTextColor = ColorSchema.Hex(
                    value = "value"
                ),
                indicatorColor = ColorSchema.Hex(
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

        val wire = whenever { Contract.roundTrip(NavigationRailItemColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("selectedIconColor", "selectedTextColor", "indicatorColor", "unselectedIconColor", "unselectedTextColor", "disabledIconColor", "disabledTextColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun navigationRailItemColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(NavigationRailItemColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                NavigationRailItemColorsSchema(
                    selectedIconColor = null,
                    selectedTextColor = null,
                    indicatorColor = null,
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
