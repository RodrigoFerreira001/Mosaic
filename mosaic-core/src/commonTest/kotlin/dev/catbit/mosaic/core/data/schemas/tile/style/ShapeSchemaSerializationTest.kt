package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ShapeSchemaSerializationTest {

    private val serializer = MosaicSerializer()

    private fun encode(shape: ShapeSchema) = serializer.encodeToString<ShapeSchema>(shape)

    private fun decode(json: String) = serializer.decodeFromString<ShapeSchema>(json)

    private val radius = RadiusSchema(topStart = 8, topEnd = 4, bottomStart = 0, bottomEnd = 16)
    private val percent = CornerPercentSchema(topStart = 50, topEnd = 25, bottomStart = 0, bottomEnd = 100)

    @Test
    fun existingShapesDecodeFromTheirEarlierJson() {
        assertEquals(ShapeSchema.Circle, decode("""{"type":"circle"}"""))
        assertEquals(ShapeSchema.Rectangle, decode("""{"type":"rectangle"}"""))
        assertEquals(
            ShapeSchema.RoundedCornerRectangle(radius),
            decode("""{"type":"rounded_corner_rectangle","radius":{"topStart":8,"topEnd":4,"bottomStart":0,"bottomEnd":16}}""")
        )
    }

    @Test
    fun everyVariantRoundTrips() {
        val shapes = listOf(
            ShapeSchema.Circle,
            ShapeSchema.Rectangle,
            ShapeSchema.RoundedCornerRectangle(radius),
            ShapeSchema.CutCornerRectangle(radius),
            ShapeSchema.RoundedCornerPercentRectangle(percent),
            ShapeSchema.CutCornerPercentRectangle(percent)
        ) + ShapeSchema.Theme.Shape.entries.map { ShapeSchema.Theme(it) }

        shapes.forEach { shape -> assertEquals(shape, decode(encode(shape)), shape.toString()) }
    }

    @Test
    fun newVariantsUseTheirOwnTypeName() {
        assertTrue(encode(ShapeSchema.CutCornerRectangle(radius)).contains("cut_corner_rectangle"))
        assertTrue(encode(ShapeSchema.RoundedCornerPercentRectangle(percent)).contains("rounded_corner_percent_rectangle"))
        assertTrue(encode(ShapeSchema.CutCornerPercentRectangle(percent)).contains("cut_corner_percent_rectangle"))
        assertTrue(encode(ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM)).contains(""""type":"theme""""))
    }

    @Test
    fun themeShapesCoverTheMaterialTokens() {
        assertEquals(
            setOf(
                "EXTRA_SMALL", "SMALL", "MEDIUM", "LARGE", "LARGE_INCREASED",
                "EXTRA_LARGE", "EXTRA_LARGE_INCREASED", "EXTRA_EXTRA_LARGE"
            ),
            ShapeSchema.Theme.Shape.entries.map { it.name }.toSet()
        )
    }

    @Test
    fun clipSchemaAcceptsNewShapes() {
        val clip = ClipSchema(ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_LARGE))

        assertEquals(clip, serializer.decodeFromString<ClipSchema>(serializer.encodeToString(clip)))
    }

    @Test
    fun unknownThemeShapeFailsToDecode() {
        val failed = runCatching { decode("""{"type":"theme","value":"GIGANTIC"}""") }.isFailure

        assertTrue(failed)
    }
}
