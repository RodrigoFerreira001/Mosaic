package dev.catbit.mosaic.core.data.schemas.event.events.image

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class CompressionSchemeContractTest {

    @Test
    fun byQualityTravelsWithEveryField() = testCase {
        val schema = given {
            CompressionScheme.ByQuality(
                qualityPercent = 0.5f
            )
        }

        val wire = whenever { Contract.roundTrip(CompressionScheme.serializer(), schema) }

        then {
            assertEquals(setOf("type", "qualityPercent"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun byTargetSizeTravelsWithEveryField() = testCase {
        val schema = given {
            CompressionScheme.ByTargetSize(
                targetSizeKb = 5
            )
        }

        val wire = whenever { Contract.roundTrip(CompressionScheme.serializer(), schema) }

        then {
            assertEquals(setOf("type", "targetSizeKb"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
