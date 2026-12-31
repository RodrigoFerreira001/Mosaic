package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlinx.serialization.SerializationException

class ButtonTileSchemaSerializationTest {

    private val serializer = MosaicSerializer()

    private fun encode(tile: ButtonTileSchema) = serializer.json.encodeToString(ButtonTileSchema.serializer(), tile)

    private fun decode(json: String) = serializer.json.decodeFromString(ButtonTileSchema.serializer(), json)

    private fun decodePolymorphic(json: String) =
        serializer.decodeTileFromJsonElement(serializer.json.parseToJsonElement(json))

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private fun button(
        shape: ShapeSchema? = null,
        colors: ButtonColorsSchema? = null,
        elevation: ButtonElevationSchema? = null,
        border: BorderStrokeSchema? = null,
        contentPadding: PaddingSchema? = null
    ) = ButtonTileSchema(
        id = "button",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        text = "Go",
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        contentPadding = contentPadding
    )

    @Test
    fun untouchedButtonEncodesNoneOfTheNewKeys() = testCase {
        val json = given { encode(button()) }

        forEachCase(listOf("colors", "elevation", "border", "contentPadding")) { key ->
            val result = whenever { json.contains("\"$key\"") }

            then { assertFalse(result, "$key in $json") }
        }

        then { assertFalse(json.contains("\"shape\""), json) }
    }

    @Test
    fun buttonWithEveryNewFieldRoundTrips() = testCase {
        val tile = given {
            button(
                shape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM),
                colors = ButtonColorsSchema(containerColor = ColorSchema.Hex("#FF0000")),
                elevation = ButtonElevationSchema(pressedElevation = ElevationSchema.Dp(4)),
                border = BorderStrokeSchema(ColorSchema.Theme(ColorSchema.Theme.Color.OUTLINE), 2),
                contentPadding = PaddingSchema(top = 4, end = 16, bottom = 4, start = 16)
            )
        }

        val result = whenever { decode(encode(tile)) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun buttonWithAnyShapeRoundTrips() = testCase {
        forEachCase(listOf(
            ShapeSchema.Circle,
            ShapeSchema.Rectangle,
            ShapeSchema.CutCornerRectangle(RadiusSchema(4, 4, 4, 4))
        )) { shape ->
            val tile = given { button(shape = shape) }

            val result = whenever { decode(encode(tile)) }

            then { assertEquals(tile, result, shape.toString()) }
        }
    }

    @Test
    fun aShapeGivenAsAnEnumFailsToDecode() = testCase {
        val former = given {
            encode(button()).replace(
                "\"visibility\"",
                "\"shape\":\"ROUNDED\",\"visibility\""
            )
        }

        val failure = whenever { failureOf { decode(former) } }

        then { assertIs<SerializationException>(failure) }
    }
}
