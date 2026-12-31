package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class GridCellsSchemaContractTest {

    @Test
    fun fixedTravelsWithEveryField() = testCase {
        val schema = given {
            GridCellsSchema.Fixed(
                count = 5
            )
        }

        val wire = whenever { Contract.roundTrip(GridCellsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "count"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun adaptiveTravelsWithEveryField() = testCase {
        val schema = given {
            GridCellsSchema.Adaptive(
                minSize = 6
            )
        }

        val wire = whenever { Contract.roundTrip(GridCellsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "minSize"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun fixedSizeTravelsWithEveryField() = testCase {
        val schema = given {
            GridCellsSchema.FixedSize(
                size = 7
            )
        }

        val wire = whenever { Contract.roundTrip(GridCellsSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "size"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
