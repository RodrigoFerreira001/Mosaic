package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.IconButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class IconButtonTileSchemaSerializationTest {

    private val serializer = MosaicSerializer()

    private fun encode(tile: IconButtonTileSchema) = serializer.json.encodeToString(IconButtonTileSchema.serializer(), tile)

    private fun decode(json: String) = serializer.json.decodeFromString(IconButtonTileSchema.serializer(), json)

    private fun decodePolymorphic(json: String) =
        serializer.decodeTileFromJsonElement(serializer.json.parseToJsonElement(json))

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private fun iconButton(
        colors: IconButtonColorsSchema? = null,
        shape: ShapeSchema? = null,
        border: BorderStrokeSchema? = null
    ) = IconButtonTileSchema(
        id = "icon_button",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        icon = IconSchema(name = "star"),
        enabled = true,
        colors = colors,
        shape = shape,
        border = border
    )

    @Test
    fun untouchedIconButtonEncodesNoneOfTheNewKeys() {
        val json = encode(iconButton())

        listOf("colors", "shape", "border").forEach { key ->
            assertFalse(json.contains("\"$key\""), "$key in $json")
        }
    }

    @Test
    fun iconButtonWithEveryNewFieldRoundTrips() {
        val tile = iconButton(
            colors = IconButtonColorsSchema(containerColor = ColorSchema.Hex("#FF0000")),
            shape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.LARGE),
            border = BorderStrokeSchema(ColorSchema.Theme(ColorSchema.Theme.Color.OUTLINE), 2)
        )

        assertEquals(tile, decode(encode(tile)))
    }

    @Test
    fun aPayloadWrittenBeforeTheNewFieldsStillDecodes() {
        val before = """{"type":"IconButton","id":"i","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","icon":{"name":"star","style":"OUTLINED"},"buttonType":"FILLED","loading":false,"enabled":true}"""

        val decoded = decodePolymorphic(before) as IconButtonTileSchema

        assertEquals(null, decoded.colors)
        assertEquals(null, decoded.shape)
        assertEquals(null, decoded.border)
        assertEquals(IconButtonTileSchema.Type.FILLED, decoded.buttonType)
    }
}
