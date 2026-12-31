package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class OffsetSchemaContractTest {

    @Test
    fun offsetSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            OffsetSchema(
                x = 5,
                y = 6
            )
        }

        val wire = whenever { Contract.roundTrip(OffsetSchema.serializer(), schema) }

        then {
            assertEquals(setOf("x", "y"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun offsetSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(OffsetSchema.serializer(), payload) }

        then {
            assertEquals(
                OffsetSchema(
                    x = null,
                    y = null
                ),
                decoded
            )
        }
    }
}
