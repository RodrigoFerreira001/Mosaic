package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigationDrawerItemColorsSchemaContractTest {

    @Test
    fun navigationDrawerItemColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            NavigationDrawerItemColorsSchema(
                selectedContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                unselectedContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                unselectedIconColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedTextColor = ColorSchema.Hex(
                    value = "value"
                ),
                unselectedTextColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedBadgeColor = ColorSchema.Hex(
                    value = "value"
                ),
                unselectedBadgeColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(NavigationDrawerItemColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("selectedContainerColor", "unselectedContainerColor", "selectedIconColor", "unselectedIconColor", "selectedTextColor", "unselectedTextColor", "selectedBadgeColor", "unselectedBadgeColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun navigationDrawerItemColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(NavigationDrawerItemColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                NavigationDrawerItemColorsSchema(
                    selectedContainerColor = null,
                    unselectedContainerColor = null,
                    selectedIconColor = null,
                    unselectedIconColor = null,
                    selectedTextColor = null,
                    unselectedTextColor = null,
                    selectedBadgeColor = null,
                    unselectedBadgeColor = null
                ),
                decoded
            )
        }
    }
}
