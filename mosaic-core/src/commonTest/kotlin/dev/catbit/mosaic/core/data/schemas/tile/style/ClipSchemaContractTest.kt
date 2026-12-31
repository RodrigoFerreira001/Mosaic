package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ClipSchemaContractTest {

    @Test
    fun clipSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ClipSchema(
                shape = ShapeSchema.Circle
            )
        }

        val wire = whenever { Contract.roundTrip(ClipSchema.serializer(), schema) }

        then {
            assertEquals(setOf("shape"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
