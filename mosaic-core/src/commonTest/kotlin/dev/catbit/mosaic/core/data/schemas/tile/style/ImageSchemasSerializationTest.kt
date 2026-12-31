package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ImageSchemasSerializationTest {

    private val json = MosaicSerializer().json

    private fun encode(filter: ColorFilterSchema) = json.encodeToString(ColorFilterSchema.serializer(), filter)

    private fun decodeFilter(text: String) = json.decodeFromString(ColorFilterSchema.serializer(), text)

    private fun encode(painter: PainterSchema) = json.encodeToString(PainterSchema.serializer(), painter)

    @Test
    fun everyColorFilterVariantRoundTrips() = testCase {
        val filters = given {
            listOf(
                ColorFilterSchema.Tint(ColorSchema.Hex("#FF0000"), BlendModeSchema.MULTIPLY),
                ColorFilterSchema.Tint(ColorSchema.Hex("#FF0000")),
                ColorFilterSchema.ColorMatrix(List(20) { it.toFloat() }),
                ColorFilterSchema.Lighting(multiply = ColorSchema.Hex("#808080"), add = ColorSchema.Hex("#FF0000"))
            )
        }

        forEachCase(filters) { filter ->
            val decoded = whenever { decodeFilter(encode(filter)) }

            then { assertEquals(filter, decoded) }
        }
    }

    @Test
    fun aTintWithoutABlendModeEncodesNoBlendModeKey() = testCase {
        val text = whenever { encode(ColorFilterSchema.Tint(ColorSchema.Hex("#FF0000"))) }

        then { assertFalse(text.contains("blendMode"), text) }
    }

    @Test
    fun theBlendModesAndQualitiesKeepTheirWireNames() = testCase {
        val decoded = whenever {
            listOf(
                json.decodeFromString(BlendModeSchema.serializer(), "\"COLOR_DODGE\""),
                json.decodeFromString(FilterQualitySchema.serializer(), "\"HIGH\"")
            )
        }

        then { assertEquals(listOf(BlendModeSchema.COLOR_DODGE, FilterQualitySchema.HIGH), decoded) }
    }

    @Test
    fun everyPainterVariantRoundTrips() = testCase {
        val painters = given {
            listOf(
                PainterSchema.Resource("avatar_placeholder"),
                PainterSchema.Color(ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE_VARIANT))
            )
        }

        forEachCase(painters) { painter ->
            val result = whenever { json.decodeFromString(PainterSchema.serializer(), encode(painter)) }

            then { assertEquals(painter, result, "$painter") }
        }
    }
}
