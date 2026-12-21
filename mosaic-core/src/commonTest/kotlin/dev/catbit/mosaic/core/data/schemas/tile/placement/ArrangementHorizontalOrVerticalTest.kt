package dev.catbit.mosaic.core.data.schemas.tile.placement

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlin.test.assertEquals

class ArrangementHorizontalOrVerticalTest {

    @Test
    fun anArrangementForEitherAxisDecodesThroughItsOwnFamily() {
        val serializer = ArrangementSchema.HorizontalOrVertical.serializer()

        assertEquals(ArrangementSchema.HorizontalOrVertical.SpaceBetween, Contract.json.decodeFromString(serializer, """{"type":"SpaceBetween"}"""))
        assertEquals("""{"type":"Center"}""", Contract.json.encodeToString(serializer, ArrangementSchema.HorizontalOrVertical.Center))
    }
}
