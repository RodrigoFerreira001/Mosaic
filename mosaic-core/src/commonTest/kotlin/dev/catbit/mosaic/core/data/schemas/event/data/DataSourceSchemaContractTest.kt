package dev.catbit.mosaic.core.data.schemas.event.data

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentMapOf

class DataSourceSchemaContractTest {

    @Test
    fun inlineTravelsWithEveryField() = testCase {
        val schema = given {
            DataSourceSchema.Inline(
                data = persistentMapOf("key" to "any-value")
            )
        }

        val wire = whenever { Contract.roundTrip(DataSourceSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "data"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun applicationSegmentedDataTravelsWithEveryField() = testCase {
        val schema = given {
            DataSourceSchema.ApplicationSegmentedData(
                segmentId = "segmentId"
            )
        }

        val wire = whenever { Contract.roundTrip(DataSourceSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "segmentId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun segmentedDataBaseTravelsWithEveryField() = testCase {
        val schema = given {
            DataSourceSchema.SegmentedDataBase(
                segmentId = "segmentId"
            )
        }

        val wire = whenever { Contract.roundTrip(DataSourceSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "segmentId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun screenSegmentedDataTravelsWithEveryField() = testCase {
        val schema = given {
            DataSourceSchema.ScreenSegmentedData(
                segmentId = "segmentId"
            )
        }

        val wire = whenever { Contract.roundTrip(DataSourceSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "segmentId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun tileTravelsWithEveryField() = testCase {
        val schema = given {
            DataSourceSchema.Tile(
                tileId = "tileId",
                dataKey = "dataKey"
            )
        }

        val wire = whenever { Contract.roundTrip(DataSourceSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "tileId", "dataKey"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
