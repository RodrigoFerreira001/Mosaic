package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class TabIndicatorSchemaContractTest {

    @Test
    fun tabIndicatorSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TabIndicatorSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                width = 3,
                height = 4,
                shape = ShapeSchema.Circle
            )
        }

        val wire = whenever { Contract.roundTrip(TabIndicatorSchema.serializer(), schema) }

        then {
            assertEquals(setOf("color", "width", "height", "shape"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun tabIndicatorSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(TabIndicatorSchema.serializer(), payload) }

        then {
            assertEquals(
                TabIndicatorSchema(
                    color = null,
                    width = null,
                    height = null,
                    shape = null
                ),
                decoded
            )
        }
    }
}
