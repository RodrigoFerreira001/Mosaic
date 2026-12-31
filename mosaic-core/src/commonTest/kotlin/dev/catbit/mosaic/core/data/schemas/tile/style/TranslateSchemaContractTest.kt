package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class TranslateSchemaContractTest {

    @Test
    fun translateSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TranslateSchema(
                x = 5,
                y = 6
            )
        }

        val wire = whenever { Contract.roundTrip(TranslateSchema.serializer(), schema) }

        then {
            assertEquals(setOf("x", "y"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun translateSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(TranslateSchema.serializer(), payload) }

        then {
            assertEquals(
                TranslateSchema(
                    x = 0,
                    y = 0
                ),
                decoded
            )
        }
    }
}
