package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.Serializable

class ElevationSchemaContractTest {

    @Test
    fun dpTravelsWithEveryField() = testCase {
        val schema = given {
            ElevationSchema.Dp(
                value = 7
            )
        }

        val wire = whenever { Contract.roundTrip(ElevationSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun levelTravelsWithEveryField() = testCase {
        val schema = given {
            ElevationSchema.Level(
                value = ElevationSchema.Level.Value.LEVEL_5
            )
        }

        val wire = whenever { Contract.roundTrip(ElevationSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun levelValueTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(LevelValueWire.serializer(), ::LevelValueWire, LevelValueWire::value, ElevationSchema.Level.Value.entries) }

        then {
            assertEquals(
                mapOf(
                    ElevationSchema.Level.Value.LEVEL_0 to "LEVEL_0",
                    ElevationSchema.Level.Value.LEVEL_1 to "LEVEL_1",
                    ElevationSchema.Level.Value.LEVEL_2 to "LEVEL_2",
                    ElevationSchema.Level.Value.LEVEL_3 to "LEVEL_3",
                    ElevationSchema.Level.Value.LEVEL_4 to "LEVEL_4",
                    ElevationSchema.Level.Value.LEVEL_5 to "LEVEL_5"
                ),
                wire.names
            )
            assertEquals(ElevationSchema.Level.Value.entries, wire.decoded)
        }
    }

    @Serializable
    private class LevelValueWire(val value: ElevationSchema.Level.Value)
}
