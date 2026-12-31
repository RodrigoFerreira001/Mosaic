package dev.catbit.mosaic.core.data.schemas.tile

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.Serializable

class TileSchemaContractTest {

    @Test
    fun visibilityTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(VisibilityWire.serializer(), ::VisibilityWire, VisibilityWire::value, TileSchema.Visibility.entries) }

        then {
            assertEquals(
                mapOf(
                    TileSchema.Visibility.VISIBLE to "VISIBLE",
                    TileSchema.Visibility.INVISIBLE to "INVISIBLE",
                    TileSchema.Visibility.GONE to "GONE"
                ),
                wire.names
            )
            assertEquals(TileSchema.Visibility.entries, wire.decoded)
        }
    }

    @Serializable
    private class VisibilityWire(val value: TileSchema.Visibility)
}
