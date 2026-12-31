package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class PaddingSchemaContractTest {

    @Test
    fun paddingSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            PaddingSchema(
                top = 7,
                end = 8,
                bottom = 9,
                start = 10
            )
        }

        val wire = whenever { Contract.roundTrip(PaddingSchema.serializer(), schema) }

        then {
            assertEquals(setOf("top", "end", "bottom", "start"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
