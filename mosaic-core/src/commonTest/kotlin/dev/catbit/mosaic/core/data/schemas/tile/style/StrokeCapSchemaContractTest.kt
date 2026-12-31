package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class StrokeCapSchemaContractTest {

    @Test
    fun strokeCapSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<StrokeCapSchema>(), StrokeCapSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    StrokeCapSchema.BUTT to "butt",
                    StrokeCapSchema.ROUND to "round",
                    StrokeCapSchema.SQUARE to "square"
                ),
                wire.names
            )
            assertEquals(StrokeCapSchema.entries, wire.decoded)
        }
    }
}
