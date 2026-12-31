package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class FloatRangeSchemaContractTest {

    @Test
    fun floatRangeSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            FloatRangeSchema(
                start = 0.625f,
                end = 0.75f
            )
        }

        val wire = whenever { Contract.roundTrip(FloatRangeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("start", "end"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
