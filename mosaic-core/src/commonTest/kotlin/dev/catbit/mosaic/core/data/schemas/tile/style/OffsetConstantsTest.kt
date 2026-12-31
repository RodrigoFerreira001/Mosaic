package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class OffsetConstantsTest {

    @Test
    fun zeroIsTheTopStartCorner() = testCase {
        val wire = whenever { Contract.roundTrip(OffsetSchema.serializer(), OffsetSchema.Zero) }

        then {
            assertEquals(OffsetSchema(x = 0, y = 0), wire.decoded)
            assertEquals(setOf("x", "y"), wire.keys)
        }
    }

    @Test
    fun infiniteIsTheBottomEndCornerWithBothAxesLeftOut() = testCase {
        val wire = whenever { Contract.roundTrip(OffsetSchema.serializer(), OffsetSchema.Infinite) }

        then {
            assertEquals(OffsetSchema(x = null, y = null), wire.decoded)
            assertEquals(emptySet(), wire.keys)
        }
    }
}
