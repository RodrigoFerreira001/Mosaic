package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class BorderStrokeSchemaContractTest {

    @Test
    fun borderStrokeSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            BorderStrokeSchema(
                color = ColorSchema.Hex(
                    value = "value"
                ),
                thickness = 9
            )
        }

        val wire = whenever { Contract.roundTrip(BorderStrokeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("color", "thickness"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
