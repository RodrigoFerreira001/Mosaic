package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class StyleSchemaPositionSerializationTest {

    private val json = MosaicSerializer().json

    private val size = SizeSchema(
        width = SizeSchema.Behavior.Horizontal.Wrap,
        height = SizeSchema.Behavior.Vertical.Wrap
    )

    private fun roundTrip(style: StyleSchema) =
        json.decodeFromString(StyleSchema.serializer(), json.encodeToString(StyleSchema.serializer(), style))

    @Test
    fun everyAlignmentKindRoundTripsThroughTheStyle() {
        listOf(
            AlignmentSchema.TwoDimensional.TopEnd,
            AlignmentSchema.TwoDimensional.Center,
            AlignmentSchema.Horizontal.End,
            AlignmentSchema.Horizontal.Center,
            AlignmentSchema.Vertical.Bottom,
            AlignmentSchema.Vertical.Center
        ).forEach { align ->
            val style = StyleSchema(size = size, align = align)

            assertEquals(align, roundTrip(style).align, align.toString())
        }
    }

    @Test
    fun theMatchParentSizeFlagRoundTrips() {
        assertEquals(true, roundTrip(StyleSchema(size = size, matchParentSize = true)).matchParentSize)
        assertEquals(false, roundTrip(StyleSchema(size = size, matchParentSize = false)).matchParentSize)
    }

    @Test
    fun anUntouchedStyleEncodesNeitherKey() {
        val text = json.encodeToString(StyleSchema.serializer(), StyleSchema(size = size))

        assertFalse(text.contains("align"), text)
        assertFalse(text.contains("matchParentSize"), text)
    }

    @Test
    fun aStyleWrittenBeforeTheFieldsStillDecodes() {
        val before = """{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}},"padding":{"top":4,"end":4,"bottom":4,"start":4}}"""

        val decoded = json.decodeFromString(StyleSchema.serializer(), before)

        assertNull(decoded.align)
        assertNull(decoded.matchParentSize)
        assertEquals(4, decoded.padding?.top)
    }
}
