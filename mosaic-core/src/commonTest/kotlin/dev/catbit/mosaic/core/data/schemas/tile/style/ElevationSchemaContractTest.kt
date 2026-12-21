package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.Serializable

class ElevationSchemaContractTest {

    @Test
    fun dpTravelsWithEveryField() = Contract.assertRoundTrip(
        ElevationSchema.serializer(),
        ElevationSchema.Dp(
            value = 7
        ),
        "type", "value"
    )

    @Test
    fun levelTravelsWithEveryField() = Contract.assertRoundTrip(
        ElevationSchema.serializer(),
        ElevationSchema.Level(
            value = ElevationSchema.Level.Value.LEVEL_5
        ),
        "type", "value"
    )

    @Test
    fun levelValueTravelsUnderItsWireNames() = Contract.assertEnumWire(
        LevelValueWire.serializer(),
        ::LevelValueWire,
        LevelValueWire::value,
        ElevationSchema.Level.Value.entries,
        ElevationSchema.Level.Value.LEVEL_0 to "LEVEL_0",
        ElevationSchema.Level.Value.LEVEL_1 to "LEVEL_1",
        ElevationSchema.Level.Value.LEVEL_2 to "LEVEL_2",
        ElevationSchema.Level.Value.LEVEL_3 to "LEVEL_3",
        ElevationSchema.Level.Value.LEVEL_4 to "LEVEL_4",
        ElevationSchema.Level.Value.LEVEL_5 to "LEVEL_5"
    )

    @Serializable
    private class LevelValueWire(val value: ElevationSchema.Level.Value)
}
