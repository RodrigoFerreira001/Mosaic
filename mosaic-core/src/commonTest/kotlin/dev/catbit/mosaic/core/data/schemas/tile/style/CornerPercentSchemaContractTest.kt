package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class CornerPercentSchemaContractTest {

    @Test
    fun cornerPercentSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            CornerPercentSchema(
                topStart = 2,
                topEnd = 3,
                bottomStart = 4,
                bottomEnd = 5
            )
        }

        val wire = whenever { Contract.roundTrip(CornerPercentSchema.serializer(), schema) }

        then {
            assertEquals(setOf("topStart", "topEnd", "bottomStart", "bottomEnd"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
