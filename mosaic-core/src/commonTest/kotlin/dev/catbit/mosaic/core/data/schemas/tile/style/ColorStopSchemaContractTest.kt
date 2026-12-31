package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorStopSchemaContractTest {

    @Test
    fun colorStopSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ColorStopSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                stop = 0.625f
            )
        }

        val wire = whenever { Contract.roundTrip(ColorStopSchema.serializer(), schema) }

        then {
            assertEquals(setOf("color", "stop"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun colorStopSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"color":{"type":"hex","value":"value"}}""" }

        val decoded = whenever { Contract.decode(ColorStopSchema.serializer(), payload) }

        then {
            assertEquals(
                ColorStopSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    stop = null
                ),
                decoded
            )
        }
    }
}
