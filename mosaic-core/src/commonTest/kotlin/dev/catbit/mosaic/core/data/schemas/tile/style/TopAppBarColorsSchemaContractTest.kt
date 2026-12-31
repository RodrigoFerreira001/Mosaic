package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class TopAppBarColorsSchemaContractTest {

    @Test
    fun topAppBarColorsSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TopAppBarColorsSchema(
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                scrolledContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                navigationIconContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                titleContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                actionIconContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                subtitleContentColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(TopAppBarColorsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("containerColor", "scrolledContainerColor", "navigationIconContentColor", "titleContentColor", "actionIconContentColor", "subtitleContentColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun topAppBarColorsSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(TopAppBarColorsSchema.serializer(), payload) }

        then {
            assertEquals(
                TopAppBarColorsSchema(
                    containerColor = null,
                    scrolledContainerColor = null,
                    navigationIconContentColor = null,
                    titleContentColor = null,
                    actionIconContentColor = null,
                    subtitleContentColor = null
                ),
                decoded
            )
        }
    }
}
