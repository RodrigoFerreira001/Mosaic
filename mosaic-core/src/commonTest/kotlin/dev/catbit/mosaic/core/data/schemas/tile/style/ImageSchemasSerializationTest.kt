package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ImageSchemasSerializationTest {

    private val json = MosaicSerializer().json

    private fun encode(filter: ColorFilterSchema) = json.encodeToString(ColorFilterSchema.serializer(), filter)

    private fun decodeFilter(text: String) = json.decodeFromString(ColorFilterSchema.serializer(), text)

    private fun encode(painter: PainterSchema) = json.encodeToString(PainterSchema.serializer(), painter)

    @Test
    fun everyColorFilterVariantRoundTrips() {
        val red = ColorSchema.Hex("#FF0000")
        val filters = listOf(
            ColorFilterSchema.Tint(red, BlendModeSchema.MULTIPLY),
            ColorFilterSchema.Tint(red),
            ColorFilterSchema.ColorMatrix(List(20) { it.toFloat() }),
            ColorFilterSchema.Lighting(multiply = ColorSchema.Hex("#808080"), add = red)
        )

        filters.forEach { assertEquals(it, decodeFilter(encode(it))) }
    }

    @Test
    fun aTintWithoutABlendModeEncodesNoBlendModeKey() {
        val text = encode(ColorFilterSchema.Tint(ColorSchema.Hex("#FF0000")))

        assertFalse(text.contains("blendMode"), text)
    }

    @Test
    fun aColorMatrixWithoutTwentyValuesIsRejected() {
        val error = assertFailsWith<IllegalArgumentException> { ColorFilterSchema.ColorMatrix(List(19) { 0f }) }
        assertTrue(error.message.orEmpty().contains("20"), error.message)
        assertFailsWith<Throwable> {
            decodeFilter("""{"type":"colorMatrix","values":[1.0,2.0]}""")
        }
    }

    @Test
    fun theBlendModesAndQualitiesKeepTheirWireNames() {
        assertEquals(29, BlendModeSchema.entries.size)
        assertEquals(
            BlendModeSchema.COLOR_DODGE,
            json.decodeFromString(BlendModeSchema.serializer(), "\"COLOR_DODGE\"")
        )
        assertEquals(
            FilterQualitySchema.HIGH,
            json.decodeFromString(FilterQualitySchema.serializer(), "\"HIGH\"")
        )
        assertEquals(4, FilterQualitySchema.entries.size)
    }

    @Test
    fun everyPainterVariantRoundTrips() {
        val painters = listOf(
            PainterSchema.Resource("avatar_placeholder"),
            PainterSchema.Color(ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE_VARIANT))
        )

        painters.forEach {
            assertEquals(it, json.decodeFromString(PainterSchema.serializer(), encode(it)))
        }
    }
}
