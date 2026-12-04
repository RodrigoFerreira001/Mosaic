package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TimePickerColorsSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class TimePickerTileSchemaSerializationTest {

    private val serializer = MosaicSerializer()

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private val newKeys = listOf(
        "label", "placeholder", "shape", "colors", "dialogShape", "dialogContainerColor", "dialogTitle",
        "dialogDismissOnBackPress", "dialogDismissOnClickOutside", "pickerColors", "pickerLayoutType", "is24Hour"
    )

    private fun encode(tile: TimePickerTileSchema) = serializer.json.encodeToString(TimePickerTileSchema.serializer(), tile)

    private fun decode(json: String) = serializer.json.decodeFromString(TimePickerTileSchema.serializer(), json)

    private fun timePicker() = TimePickerTileSchema(
        id = "time_picker",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        expanded = false,
        selectedTime = "09:30",
        enabled = true,
        kind = TimePickerTileSchema.Kind.OUTLINED,
        confirmLabel = "OK",
        cancelLabel = "Cancel",
        supportingText = null,
        state = TimePickerTileSchema.State.NORMAL,
        iconStyle = TimePickerTileSchema.Style.OUTLINED
    )

    @Test
    fun anUntouchedPickerEncodesNoneOfTheNewKeys() {
        val json = encode(timePicker())

        newKeys.forEach { key -> assertFalse(json.contains("\"$key\""), "$key in $json") }
    }

    @Test
    fun aPickerWithEveryNewFieldRoundTrips() {
        val tile = timePicker().copy(
            label = "Alarm",
            placeholder = "Pick a time",
            shape = ShapeSchema.Rectangle,
            colors = TextFieldColorsSchema(unfocusedContainerColor = ColorSchema.Hex("#FF0000")),
            dialogShape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.LARGE),
            dialogContainerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE_VARIANT),
            dialogTitle = "Set the alarm",
            dialogDismissOnBackPress = false,
            dialogDismissOnClickOutside = false,
            pickerColors = TimePickerColorsSchema(clockDialColor = ColorSchema.Hex("#00FF00")),
            pickerLayoutType = TimePickerTileSchema.LayoutType.HORIZONTAL,
            is24Hour = false
        )

        assertEquals(tile, decode(encode(tile)))
    }

    @Test
    fun aPayloadWrittenBeforeTheNewFieldsStillDecodes() {
        val before = """{"type":"TimePicker","id":"t","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","expanded":false,"enabled":true,"kind":"FILLED","confirmLabel":"OK","cancelLabel":"Cancel","state":"NORMAL","iconStyle":"OUTLINED"}"""

        val decoded = serializer.decodeTileFromJsonElement(serializer.json.parseToJsonElement(before)) as TimePickerTileSchema

        assertEquals("OK", decoded.confirmLabel)
        assertEquals(null, decoded.label)
        assertEquals(null, decoded.colors)
        assertEquals(null, decoded.dialogShape)
        assertEquals(null, decoded.pickerColors)
        assertEquals(null, decoded.pickerLayoutType)
        assertEquals(null, decoded.is24Hour)
    }
}
