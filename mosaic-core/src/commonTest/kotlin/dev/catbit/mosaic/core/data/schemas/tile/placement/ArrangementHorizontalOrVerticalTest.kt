package dev.catbit.mosaic.core.data.schemas.tile.placement

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ArrangementHorizontalOrVerticalTest {

    @Test
    fun anArrangementForEitherAxisDecodesThroughItsOwnFamily() = testCase {
        val arrangement = given { ArrangementSchema.HorizontalOrVertical.SpaceBetween }

        val wire = whenever { Contract.roundTrip(ArrangementSchema.HorizontalOrVertical.serializer(), arrangement) }

        then {
            assertEquals(setOf("type"), wire.keys)
            assertEquals(arrangement, wire.decoded)
        }
    }
}
