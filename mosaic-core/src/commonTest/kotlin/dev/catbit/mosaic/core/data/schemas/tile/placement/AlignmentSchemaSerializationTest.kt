package dev.catbit.mosaic.core.data.schemas.tile.placement

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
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
    fun everyLeafHasAWireNameUniqueAcrossTheWholeHierarchy() = testCase {
        val names = whenever { everyAlignment.map(::wire) }

        then { assertEquals(names.size, names.toSet().size, names.toString()) }
    }

    @Test
    fun theRootRoundTripsEveryAlignmentToItsOwnKind() = testCase {
        forEachCase(everyAlignment) { alignment ->
            val decoded = whenever { json.decodeFromString(AlignmentSchema.serializer(), json.encodeToString(AlignmentSchema.serializer(), alignment)) }

            then { assertEquals(alignment, decoded, "$alignment") }
        }
    }

    @Test
    fun theThreeCentersHaveTheirOwnWireNames() = testCase {
        val results = whenever {
            listOf(
                wire(AlignmentSchema.Vertical.Center),
                wire(AlignmentSchema.Horizontal.Center),
                wire(AlignmentSchema.TwoDimensional.Center)
            )
        }

        then { assertEquals(listOf("center_vertically", "center_horizontally", "center"), results) }
    }

    @Test
    fun theSubInterfacesUseTheSameNamesAsTheRoot() = testCase {
        val results = whenever {
            listOf(
                json.encodeToString(AlignmentSchema.Vertical.serializer(), AlignmentSchema.Vertical.Center),
                json.decodeFromString(AlignmentSchema.Horizontal.serializer(), "{\"type\":\"center_horizontally\"}"),
                json.decodeFromString(AlignmentSchema.TwoDimensional.serializer(), "{\"type\":\"center\"}")
            )
        }

        then {
            assertEquals(listOf("{\"type\":\"center_vertically\"}", AlignmentSchema.Horizontal.Center, AlignmentSchema.TwoDimensional.Center), results)
        }
    }
}
