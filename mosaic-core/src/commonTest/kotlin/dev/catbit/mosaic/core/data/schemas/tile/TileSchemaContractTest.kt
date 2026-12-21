package dev.catbit.mosaic.core.data.schemas.tile

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.Serializable

class TileSchemaContractTest {

    @Test
    fun visibilityTravelsUnderItsWireNames() = Contract.assertEnumWire(
        VisibilityWire.serializer(),
        ::VisibilityWire,
        VisibilityWire::value,
        TileSchema.Visibility.entries,
        TileSchema.Visibility.VISIBLE to "VISIBLE",
        TileSchema.Visibility.INVISIBLE to "INVISIBLE",
        TileSchema.Visibility.GONE to "GONE"
    )

    @Serializable
    private class VisibilityWire(val value: TileSchema.Visibility)
}
