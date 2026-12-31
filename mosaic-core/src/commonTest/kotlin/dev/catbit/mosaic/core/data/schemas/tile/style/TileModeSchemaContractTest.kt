package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class TileModeSchemaContractTest {

    @Test
    fun tileModeSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<TileModeSchema>(), TileModeSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    TileModeSchema.CLAMP to "CLAMP",
                    TileModeSchema.REPEATED to "REPEATED",
                    TileModeSchema.MIRROR to "MIRROR",
                    TileModeSchema.DECAL to "DECAL"
                ),
                wire.names
            )
            assertEquals(TileModeSchema.entries, wire.decoded)
        }
    }
}
