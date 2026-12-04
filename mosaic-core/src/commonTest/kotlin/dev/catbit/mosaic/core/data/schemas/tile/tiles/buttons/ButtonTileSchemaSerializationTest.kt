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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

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
    fun untouchedButtonEncodesNoneOfTheNewKeys() {
        val json = encode(button())

        listOf("colors", "elevation", "border", "contentPadding").forEach { key ->
            assertFalse(json.contains("\"$key\""), "$key in $json")
        }
        assertFalse(json.contains("\"shape\""), json)
    }

    @Test
    fun buttonWithEveryNewFieldRoundTrips() {
        val tile = button(
            shape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM),
            colors = ButtonColorsSchema(containerColor = ColorSchema.Hex("#FF0000")),
            elevation = ButtonElevationSchema(pressedElevation = ElevationSchema.Dp(4)),
            border = BorderStrokeSchema(ColorSchema.Theme(ColorSchema.Theme.Color.OUTLINE), 2),
            contentPadding = PaddingSchema(top = 4, end = 16, bottom = 4, start = 16)
        )

        assertEquals(tile, decode(encode(tile)))
    }

    @Test
    fun buttonWithAnyShapeRoundTrips() {
        listOf(
            ShapeSchema.Circle,
            ShapeSchema.Rectangle,
            ShapeSchema.CutCornerRectangle(RadiusSchema(4, 4, 4, 4))
        ).forEach { shape ->
            val tile = button(shape = shape)

            assertEquals(tile, decode(encode(tile)), shape.toString())
        }
    }

    @Test
    fun theFormerEnumShapeFailsToDecode() {
        val former = encode(button()).replace(
            "\"visibility\"",
            "\"shape\":\"ROUNDED\",\"visibility\""
        )

        assertTrue(runCatching { decode(former) }.isFailure)
    }
}
