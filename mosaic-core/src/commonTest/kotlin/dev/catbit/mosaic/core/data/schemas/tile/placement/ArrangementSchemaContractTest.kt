package dev.catbit.mosaic.core.data.schemas.tile.placement

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ArrangementSchemaContractTest {

    @Test
    fun horizontalSpacedByTravelsWithEveryField() = testCase {
        val schema = given {
            ArrangementSchema.Horizontal.SpacedBy(
                space = 5,
                alignment = AlignmentSchema.Horizontal.Center
            )
        }

        val wire = whenever { Contract.roundTrip(ArrangementSchema.Horizontal.serializer(), schema) }

        then {
            assertEquals(setOf("type", "space", "alignment"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun verticalSpacedByTravelsWithEveryField() = testCase {
        val schema = given {
            ArrangementSchema.Vertical.SpacedBy(
                space = 6,
                alignment = AlignmentSchema.Vertical.Bottom
            )
        }

        val wire = whenever { Contract.roundTrip(ArrangementSchema.Vertical.serializer(), schema) }

        then {
            assertEquals(setOf("type", "space", "alignment"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
