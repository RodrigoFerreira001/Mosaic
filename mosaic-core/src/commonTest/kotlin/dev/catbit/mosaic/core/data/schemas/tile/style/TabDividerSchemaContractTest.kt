package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class TabDividerSchemaContractTest {

    @Test
    fun tabDividerSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TabDividerSchema(
                visible = true,
                color = ColorSchema.Hex(
                    value = "value"
                ),
                thickness = 2
            )
        }

        val wire = whenever { Contract.roundTrip(TabDividerSchema.serializer(), schema) }

        then {
            assertEquals(setOf("visible", "color", "thickness"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun tabDividerSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(TabDividerSchema.serializer(), payload) }

        then {
            assertEquals(
                TabDividerSchema(
                    visible = null,
                    color = null,
                    thickness = null
                ),
                decoded
            )
        }
    }
}
