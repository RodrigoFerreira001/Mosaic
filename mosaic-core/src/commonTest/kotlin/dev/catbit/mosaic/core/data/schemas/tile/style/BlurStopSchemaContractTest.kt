package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class BlurStopSchemaContractTest {

    @Test
    fun blurStopSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            BlurStopSchema(
                fraction = 0.75f,
                radius = 2
            )
        }

        val wire = whenever { Contract.roundTrip(BlurStopSchema.serializer(), schema) }

        then {
            assertEquals(setOf("fraction", "radius"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
