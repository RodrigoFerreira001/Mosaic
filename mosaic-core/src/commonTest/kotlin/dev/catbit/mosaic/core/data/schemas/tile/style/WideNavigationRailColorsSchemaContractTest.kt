package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class WideNavigationRailColorsSchemaContractTest {

    @Test
    fun wideNavigationRailColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            WideNavigationRailColorsSchema(
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                contentColor = ColorSchema.Hex(
                    value = "value"
                ),
                modalContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                modalScrimColor = ColorSchema.Hex(
                    value = "value"
                ),
                modalContentColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(WideNavigationRailColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("containerColor", "contentColor", "modalContainerColor", "modalScrimColor", "modalContentColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun wideNavigationRailColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(WideNavigationRailColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                WideNavigationRailColorsSchema(
                    containerColor = null,
                    contentColor = null,
                    modalContainerColor = null,
                    modalScrimColor = null,
                    modalContentColor = null
                ),
                decoded
            )
        }
    }
}
