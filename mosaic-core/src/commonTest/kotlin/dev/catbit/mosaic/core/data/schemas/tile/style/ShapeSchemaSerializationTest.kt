package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.serialization.SerializationException

class ShapeSchemaSerializationTest {

    private val serializer = MosaicSerializer()

    private fun encode(shape: ShapeSchema) = serializer.encodeToString<ShapeSchema>(shape)

    private fun decode(json: String) = serializer.decodeFromString<ShapeSchema>(json)

    private val radius = RadiusSchema(topStart = 8, topEnd = 4, bottomStart = 0, bottomEnd = 16)
    private val percent = CornerPercentSchema(topStart = 50, topEnd = 25, bottomStart = 0, bottomEnd = 100)

    @Test
    fun existingShapesDecodeFromTheirEarlierJson() = testCase {
        val results = whenever {
            listOf(
                decode("""{"type":"circle"}"""),
                decode("""{"type":"rectangle"}"""),
                decode("""{"type":"rounded_corner_rectangle","radius":{"topStart":8,"topEnd":4,"bottomStart":0,"bottomEnd":16}}""")
            )
        }

        then { assertEquals(listOf(ShapeSchema.Circle, ShapeSchema.Rectangle, ShapeSchema.RoundedCornerRectangle(radius)), results) }
    }

    @Test
    fun everyVariantRoundTrips() = testCase {
        val shapes = given {
            listOf(
                ShapeSchema.Circle,
                ShapeSchema.Rectangle,
                ShapeSchema.RoundedCornerRectangle(radius),
                ShapeSchema.CutCornerRectangle(radius),
                ShapeSchema.RoundedCornerPercentRectangle(percent),
                ShapeSchema.CutCornerPercentRectangle(percent)
            ) + ShapeSchema.Theme.Shape.entries.map { ShapeSchema.Theme(it) }
        }

        forEachCase(shapes) { shape ->
            val decoded = whenever { decode(encode(shape)) }

            then { assertEquals(shape, decoded) }
        }
    }

    @Test
    fun newVariantsUseTheirOwnTypeName() = testCase {
        val results = whenever {
            listOf(
                encode(ShapeSchema.CutCornerRectangle(radius)).contains("cut_corner_rectangle"),
                encode(ShapeSchema.RoundedCornerPercentRectangle(percent)).contains("rounded_corner_percent_rectangle"),
                encode(ShapeSchema.CutCornerPercentRectangle(percent)).contains("cut_corner_percent_rectangle"),
                encode(ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM)).contains(""""type":"theme"""")
            )
        }

        then { assertEquals(listOf(true, true, true, true), results) }
    }

    @Test
    fun themeShapesCoverTheMaterialTokens() = testCase {
        val names = whenever { ShapeSchema.Theme.Shape.entries.map { it.name }.toSet() }

        then {
            assertEquals(
                setOf(
                    "EXTRA_SMALL", "SMALL", "MEDIUM", "LARGE", "LARGE_INCREASED",
                    "EXTRA_LARGE", "EXTRA_LARGE_INCREASED", "EXTRA_EXTRA_LARGE"
                ),
                names
            )
        }
    }

    @Test
    fun aClipTakesAThemeShape() = testCase {
        val clip = given { ClipSchema(ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_LARGE)) }

        val result = whenever { serializer.decodeFromString<ClipSchema>(serializer.encodeToString(clip)) }

        then { assertEquals(clip, result) }
    }

    @Test
    fun unknownThemeShapeFailsToDecode() = testCase {
        val failure = whenever { failureOf { decode("""{"type":"theme","value":"GIGANTIC"}""") } }

        then { assertIs<SerializationException>(failure) }
    }
}
