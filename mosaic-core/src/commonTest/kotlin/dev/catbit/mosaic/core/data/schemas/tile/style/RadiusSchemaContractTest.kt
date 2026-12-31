package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class RadiusSchemaContractTest {

    @Test
    fun radiusSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            RadiusSchema(
                topStart = 2,
                topEnd = 3,
                bottomStart = 4,
                bottomEnd = 5
            )
        }

        val wire = whenever { Contract.roundTrip(RadiusSchema.serializer(), schema) }

        then {
            assertEquals(setOf("topStart", "topEnd", "bottomStart", "bottomEnd"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
