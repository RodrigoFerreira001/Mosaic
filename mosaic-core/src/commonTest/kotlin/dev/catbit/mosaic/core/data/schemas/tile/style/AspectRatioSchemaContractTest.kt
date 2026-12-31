package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class AspectRatioSchemaContractTest {

    @Test
    fun aspectRatioSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            AspectRatioSchema(
                ratio = 0.625f,
                matchHeightConstraintsFirst = true
            )
        }

        val wire = whenever { Contract.roundTrip(AspectRatioSchema.serializer(), schema) }

        then {
            assertEquals(setOf("ratio", "matchHeightConstraintsFirst"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun aspectRatioSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"ratio":0.75}""" }

        val decoded = whenever { Contract.decode(AspectRatioSchema.serializer(), payload) }

        then {
            assertEquals(
                AspectRatioSchema(
                    ratio = 0.75f,
                    matchHeightConstraintsFirst = null
                ),
                decoded
            )
        }
    }
}
