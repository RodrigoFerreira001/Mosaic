package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadioButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SwitchColorsSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class SelectionControlTileSchemasSerializationTest {

    private val serializer = MosaicSerializer()

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private fun decodePolymorphic(json: String) =
        serializer.decodeTileFromJsonElement(serializer.json.parseToJsonElement(json))

    private fun checkbox(colors: CheckboxColorsSchema? = null) = CheckboxTileSchema(
        id = "checkbox",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        checked = true,
        enabled = true,
        colors = colors
    )

    private fun switch(colors: SwitchColorsSchema? = null, thumbIcon: IconSchema? = null) = SwitchTileSchema(
        id = "switch",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        checked = true,
        enabled = true,
        colors = colors,
        thumbIcon = thumbIcon
    )

    private fun radio(colors: RadioButtonColorsSchema? = null) = RadioButtonTileSchema(
        id = "radio",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        selected = true,
        enabled = true,
        groupId = "group",
        colors = colors
    )

    @Test
    fun untouchedControlsEncodeNoneOfTheNewKeys() {
        val checkboxJson = serializer.json.encodeToString(CheckboxTileSchema.serializer(), checkbox())
        val switchJson = serializer.json.encodeToString(SwitchTileSchema.serializer(), switch())
        val radioJson = serializer.json.encodeToString(RadioButtonTileSchema.serializer(), radio())

        listOf(checkboxJson, switchJson, radioJson).forEach { json ->
            assertFalse(json.contains("\"colors\""), json)
            assertFalse(json.contains("\"thumbIcon\""), json)
        }
    }

    @Test
    fun checkboxWithColorsRoundTrips() {
        val tile = checkbox(CheckboxColorsSchema(checkedBoxColor = ColorSchema.Hex("#FF0000")))

        val json = serializer.json.encodeToString(CheckboxTileSchema.serializer(), tile)

        assertEquals(tile, serializer.json.decodeFromString(CheckboxTileSchema.serializer(), json))
    }

    @Test
    fun switchWithColorsAndThumbIconRoundTrips() {
        val tile = switch(
            colors = SwitchColorsSchema(checkedTrackColor = ColorSchema.Theme(ColorSchema.Theme.Color.TERTIARY)),
            thumbIcon = IconSchema(name = "check")
        )

        val json = serializer.json.encodeToString(SwitchTileSchema.serializer(), tile)

        assertEquals(tile, serializer.json.decodeFromString(SwitchTileSchema.serializer(), json))
    }

    @Test
    fun radioButtonWithColorsRoundTrips() {
        val tile = radio(RadioButtonColorsSchema(selectedColor = ColorSchema.Hex("#00FF00")))

        val json = serializer.json.encodeToString(RadioButtonTileSchema.serializer(), tile)

        assertEquals(tile, serializer.json.decodeFromString(RadioButtonTileSchema.serializer(), json))
    }

    @Test
    fun payloadsWrittenBeforeTheNewFieldsStillDecode() {
        val style = """"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE""""

        val checkbox = decodePolymorphic("""{"type":"Checkbox","id":"c",$style,"checked":true,"enabled":true}""") as CheckboxTileSchema
        val switch = decodePolymorphic("""{"type":"Switch","id":"s",$style,"checked":false,"enabled":true}""") as SwitchTileSchema
        val radio = decodePolymorphic("""{"type":"RadioButton","id":"r",$style,"selected":true,"enabled":true,"groupId":"g"}""") as RadioButtonTileSchema

        assertEquals(null, checkbox.colors)
        assertEquals(null, switch.colors)
        assertEquals(null, switch.thumbIcon)
        assertEquals(null, radio.colors)
    }
}
