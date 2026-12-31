package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class BorderStrokeSchemaSerializationTest {

    private val json = MosaicSerializer().json

    @Test
    fun roundTripsWithEveryColorVariant() = testCase {
        val colors = given {
            listOf(
                ColorSchema.Hex("#FF0000"),
                ColorSchema.Rgba(0f, 0.5f, 1f, 1f),
                ColorSchema.Theme(ColorSchema.Theme.Color.OUTLINE),
                ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, alpha = 0.38f)
            )
        }

        forEachCase(colors) { color ->
            val stroke = given { BorderStrokeSchema(color = color, thickness = 2) }

            val encoded = whenever { json.encodeToString(BorderStrokeSchema.serializer(), stroke) }

            then { assertEquals(stroke, json.decodeFromString(BorderStrokeSchema.serializer(), encoded), "$color") }
        }
    }

    @Test
    fun payloadCarriesExactlyColorAndThickness() = testCase {
        val encoded = whenever {
            json.encodeToString(
                BorderStrokeSchema.serializer(),
                BorderStrokeSchema(ColorSchema.Hex("#00FF00"), 3)
            )
        }

        then { assertEquals("""{"color":{"type":"hex","value":"#00FF00"},"thickness":3}""", encoded) }
    }

    @Test
    fun hasNoRadiusUnlikeTheStyleBorder() = testCase {
        val stroke = given { json.encodeToString(BorderStrokeSchema.serializer(), BorderStrokeSchema(ColorSchema.Hex("#000000"), 1)) }

        val styleBorder = whenever {
            json.encodeToString(
                BorderSchema.serializer(),
                BorderSchema(ColorSchema.Hex("#000000"), 1, RadiusSchema(4, 4, 4, 4))
            )
        }

        then {
            assertEquals(false, stroke.contains("radius"))
            assertEquals(true, styleBorder.contains("radius"))
        }
    }
}
