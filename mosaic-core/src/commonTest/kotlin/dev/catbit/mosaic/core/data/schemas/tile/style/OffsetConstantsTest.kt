package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlin.test.assertEquals

class OffsetConstantsTest {

    @Test
    fun zeroIsTheTopStartCorner() {
        assertEquals(OffsetSchema(x = 0, y = 0), OffsetSchema.Zero)
        assertEquals("""{"x":0,"y":0}""", Contract.json.encodeToString(OffsetSchema.serializer(), OffsetSchema.Zero))
    }

    @Test
    fun infiniteIsTheBottomEndCornerWithBothAxesLeftOut() {
        assertEquals(OffsetSchema(x = null, y = null), OffsetSchema.Infinite)
        assertEquals(OffsetSchema(), OffsetSchema.Infinite)
        assertEquals("{}", Contract.json.encodeToString(OffsetSchema.serializer(), OffsetSchema.Infinite))
    }
}
