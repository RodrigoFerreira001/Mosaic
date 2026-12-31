package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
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
    fun everyAlignmentKindRoundTripsThroughTheStyle() = testCase {
        forEachCase(listOf(
            AlignmentSchema.TwoDimensional.TopEnd,
            AlignmentSchema.TwoDimensional.Center,
            AlignmentSchema.Horizontal.End,
            AlignmentSchema.Horizontal.Center,
            AlignmentSchema.Vertical.Bottom,
            AlignmentSchema.Vertical.Center
        )) { align ->
            val style = given { StyleSchema(size = size, align = align) }

            val result = whenever { roundTrip(style).align }

            then { assertEquals(align, result, align.toString()) }
        }
    }

    @Test
    fun theMatchParentSizeFlagRoundTrips() = testCase {
        val results = whenever {
            listOf(
                roundTrip(StyleSchema(size = size, matchParentSize = true)).matchParentSize,
                roundTrip(StyleSchema(size = size, matchParentSize = false)).matchParentSize
            )
        }

        then { assertEquals(listOf(true, false), results) }
    }

    @Test
    fun anUntouchedStyleEncodesNeitherKey() = testCase {
        val text = whenever { json.encodeToString(StyleSchema.serializer(), StyleSchema(size = size)) }

        then {
            assertFalse(text.contains("align"), text)
            assertFalse(text.contains("matchParentSize"), text)
        }
    }

    @Test
    fun aStyleWithoutTheOptionalFieldsDecodes() = testCase {
        val before = given { """{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}},"padding":{"top":4,"end":4,"bottom":4,"start":4}}""" }

        val decoded = whenever { json.decodeFromString(StyleSchema.serializer(), before) }

        then {
            assertNull(decoded.align)
            assertNull(decoded.matchParentSize)
            assertEquals(4, decoded.padding?.top)
        }
    }
}
