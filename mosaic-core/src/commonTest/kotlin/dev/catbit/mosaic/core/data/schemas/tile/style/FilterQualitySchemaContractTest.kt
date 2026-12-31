package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class FilterQualitySchemaContractTest {

    @Test
    fun filterQualitySchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<FilterQualitySchema>(), FilterQualitySchema.entries) }

        then {
            assertEquals(
                mapOf(
                    FilterQualitySchema.NONE to "NONE",
                    FilterQualitySchema.LOW to "LOW",
                    FilterQualitySchema.MEDIUM to "MEDIUM",
                    FilterQualitySchema.HIGH to "HIGH"
                ),
                wire.names
            )
            assertEquals(FilterQualitySchema.entries, wire.decoded)
        }
    }
}
