package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class BlurEdgeTreatmentSchemaContractTest {

    @Test
    fun shapeTravelsWithEveryField() = testCase {
        val schema = given {
            BlurEdgeTreatmentSchema.Shape(
                shape = ShapeSchema.Circle
            )
        }

        val wire = whenever { Contract.roundTrip(BlurEdgeTreatmentSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "shape"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
