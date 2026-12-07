package dev.catbit.mosaic.core.data.schemas.tile.placement

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals

class AlignmentSchemaSerializationTest {

    private val json = MosaicSerializer().json

    private val everyAlignment: List<AlignmentSchema> = listOf(
        AlignmentSchema.Vertical.Top, AlignmentSchema.Vertical.Center, AlignmentSchema.Vertical.Bottom,
        AlignmentSchema.Horizontal.Start, AlignmentSchema.Horizontal.Center, AlignmentSchema.Horizontal.End,
        AlignmentSchema.TwoDimensional.TopStart, AlignmentSchema.TwoDimensional.TopCenter, AlignmentSchema.TwoDimensional.TopEnd,
        AlignmentSchema.TwoDimensional.CenterStart, AlignmentSchema.TwoDimensional.Center, AlignmentSchema.TwoDimensional.CenterEnd,
        AlignmentSchema.TwoDimensional.BottomStart, AlignmentSchema.TwoDimensional.BottomCenter, AlignmentSchema.TwoDimensional.BottomEnd
    )

    private fun wire(alignment: AlignmentSchema) =
        json.encodeToString(AlignmentSchema.serializer(), alignment).substringAfter("\"type\":\"").substringBefore("\"")

    @Test
    fun everyLeafHasAWireNameUniqueAcrossTheWholeHierarchy() {
        val names = everyAlignment.map(::wire)

        assertEquals(names.size, names.toSet().size, names.toString())
    }

    @Test
    fun theRootRoundTripsEveryAlignmentToItsOwnKind() {
        everyAlignment.forEach { alignment ->
            val decoded = json.decodeFromString(AlignmentSchema.serializer(), json.encodeToString(AlignmentSchema.serializer(), alignment))

            assertEquals(alignment, decoded)
        }
    }

    @Test
    fun theThreeCentersHaveTheirOwnWireNames() {
        assertEquals("center_vertically", wire(AlignmentSchema.Vertical.Center))
        assertEquals("center_horizontally", wire(AlignmentSchema.Horizontal.Center))
        assertEquals("center", wire(AlignmentSchema.TwoDimensional.Center))
    }

    @Test
    fun theSubInterfacesUseTheSameNamesAsTheRoot() {
        assertEquals(
            "{\"type\":\"center_vertically\"}",
            json.encodeToString(AlignmentSchema.Vertical.serializer(), AlignmentSchema.Vertical.Center)
        )
        assertEquals(
            AlignmentSchema.Horizontal.Center,
            json.decodeFromString(AlignmentSchema.Horizontal.serializer(), "{\"type\":\"center_horizontally\"}")
        )
        assertEquals(
            AlignmentSchema.TwoDimensional.Center,
            json.decodeFromString(AlignmentSchema.TwoDimensional.serializer(), "{\"type\":\"center\"}")
        )
    }
}
