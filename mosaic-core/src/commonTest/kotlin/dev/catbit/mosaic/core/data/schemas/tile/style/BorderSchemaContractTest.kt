package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class BorderSchemaContractTest {

    @Test
    fun borderSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            BorderSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                thickness = 3,
                radius = RadiusSchema(
                    topStart = 4,
                    topEnd = 5,
                    bottomStart = 6,
                    bottomEnd = 7
                )
            )
        }

        val wire = whenever { Contract.roundTrip(BorderSchema.serializer(), schema) }

        then {
            assertEquals(setOf("color", "thickness", "radius"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun borderSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"color":{"type":"hex","value":"value"},"thickness":8}""" }

        val decoded = whenever { Contract.decode(BorderSchema.serializer(), payload) }

        then {
            assertEquals(
                BorderSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    thickness = 8,
                    radius = null
                ),
                decoded
            )
        }
    }
}
