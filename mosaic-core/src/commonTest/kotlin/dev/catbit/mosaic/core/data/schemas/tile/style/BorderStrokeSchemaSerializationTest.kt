package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals

class BorderStrokeSchemaSerializationTest {

    private val json = MosaicSerializer().json

    @Test
    fun roundTripsWithEveryColorVariant() {
        val colors = listOf(
            ColorSchema.Hex("#FF0000"),
            ColorSchema.Rgba(0f, 0.5f, 1f, 1f),
            ColorSchema.Theme(ColorSchema.Theme.Color.OUTLINE),
            ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, alpha = 0.38f)
        )

        colors.forEach { color ->
            val stroke = BorderStrokeSchema(color = color, thickness = 2)
            val encoded = json.encodeToString(BorderStrokeSchema.serializer(), stroke)

            assertEquals(stroke, json.decodeFromString(BorderStrokeSchema.serializer(), encoded))
        }
    }

    @Test
    fun payloadCarriesExactlyColorAndThickness() {
        val encoded = json.encodeToString(
            BorderStrokeSchema.serializer(),
            BorderStrokeSchema(ColorSchema.Hex("#00FF00"), 3)
        )

        assertEquals("""{"color":{"type":"hex","value":"#00FF00"},"thickness":3}""", encoded)
    }

    @Test
    fun hasNoRadiusUnlikeTheStyleBorder() {
        val stroke = json.encodeToString(BorderStrokeSchema.serializer(), BorderStrokeSchema(ColorSchema.Hex("#000000"), 1))
        val styleBorder = json.encodeToString(
            BorderSchema.serializer(),
            BorderSchema(ColorSchema.Hex("#000000"), 1, RadiusSchema(4, 4, 4, 4))
        )

        assertEquals(false, stroke.contains("radius"))
        assertEquals(true, styleBorder.contains("radius"))
    }
}
