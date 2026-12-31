package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorFilterSchemaContractTest {

    @Test
    fun tintTravelsWithEveryField() = testCase {
        val schema = given {
            ColorFilterSchema.Tint(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                blendMode = BlendModeSchema.LUMINOSITY
            )
        }

        val wire = whenever { Contract.roundTrip(ColorFilterSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "color", "blendMode"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun tintFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"tint","color":{"type":"hex","value":"value"}}""" }

        val decoded = whenever { Contract.decode(ColorFilterSchema.serializer(), payload) }

        then {
            assertEquals(
                ColorFilterSchema.Tint(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    blendMode = null
                ),
                decoded
            )
        }
    }

    @Test
    fun lightingTravelsWithEveryField() = testCase {
        val schema = given {
            ColorFilterSchema.Lighting(
                multiply = ColorSchema.Hex(
                    value = "value"
                ),
                add = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ColorFilterSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "multiply", "add"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
