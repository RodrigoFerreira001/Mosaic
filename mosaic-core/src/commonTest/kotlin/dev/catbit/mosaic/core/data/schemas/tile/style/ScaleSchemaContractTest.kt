package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ScaleSchemaContractTest {

    @Test
    fun scaleSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ScaleSchema(
                x = 0.25f,
                y = 0.375f
            )
        }

        val wire = whenever { Contract.roundTrip(ScaleSchema.serializer(), schema) }

        then {
            assertEquals(setOf("x", "y"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun scaleSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"x":0.5}""" }

        val decoded = whenever { Contract.decode(ScaleSchema.serializer(), payload) }

        then {
            assertEquals(
                ScaleSchema(
                    x = 0.5f,
                    y = null
                ),
                decoded
            )
        }
    }
}
