package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class MarginSchemaContractTest {

    @Test
    fun marginSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            MarginSchema(
                top = 10,
                end = 2,
                bottom = 3,
                start = 4
            )
        }

        val wire = whenever { Contract.roundTrip(MarginSchema.serializer(), schema) }

        then {
            assertEquals(setOf("top", "end", "bottom", "start"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
