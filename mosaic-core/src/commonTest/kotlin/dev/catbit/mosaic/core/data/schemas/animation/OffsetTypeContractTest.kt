package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class OffsetTypeContractTest {

    @Test
    fun fixedTravelsWithEveryField() = testCase {
        val schema = given {
            OffsetType.Fixed(
                px = 4
            )
        }

        val wire = whenever { Contract.roundTrip(OffsetType.serializer(), schema) }

        then {
            assertEquals(setOf("type", "px"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun fractionTravelsWithEveryField() = testCase {
        val schema = given {
            OffsetType.Fraction(
                factor = 0.25f
            )
        }

        val wire = whenever { Contract.roundTrip(OffsetType.serializer(), schema) }

        then {
            assertEquals(setOf("type", "factor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
