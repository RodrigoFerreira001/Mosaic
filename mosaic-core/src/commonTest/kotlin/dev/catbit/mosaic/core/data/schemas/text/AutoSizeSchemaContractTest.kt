package dev.catbit.mosaic.core.data.schemas.text

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class AutoSizeSchemaContractTest {

    @Test
    fun stepBasedTravelsWithEveryField() = testCase {
        val schema = given {
            AutoSizeSchema.StepBased(
                minFontSize = 0.875f,
                maxFontSize = 0.125f,
                stepSize = 0.25f
            )
        }

        val wire = whenever { Contract.roundTrip(AutoSizeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "minFontSize", "maxFontSize", "stepSize"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
