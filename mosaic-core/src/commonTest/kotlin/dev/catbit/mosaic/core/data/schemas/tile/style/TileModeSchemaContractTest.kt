package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class TileModeSchemaContractTest {

    @Test
    fun tileModeSchemaTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<TileModeSchema>(),
        TileModeSchema.entries,
        TileModeSchema.CLAMP to "CLAMP",
        TileModeSchema.REPEATED to "REPEATED",
        TileModeSchema.MIRROR to "MIRROR",
        TileModeSchema.DECAL to "DECAL"
    )
}
