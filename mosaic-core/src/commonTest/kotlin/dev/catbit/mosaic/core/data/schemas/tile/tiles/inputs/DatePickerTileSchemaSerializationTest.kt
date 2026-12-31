package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class DatePickerTileSchemaSerializationTest {

    private val serializer = MosaicSerializer()

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private val newKeys = listOf(
        "label", "placeholder", "shape", "colors", "dialogShape", "dialogTonalElevation", "dialogDismissOnBackPress",
        "dialogDismissOnClickOutside", "pickerColors", "pickerTitle", "pickerHeadline", "pickerShowModeToggle",
        "yearRange", "displayMode"
    )

    private fun encode(tile: DatePickerTileSchema) = serializer.json.encodeToString(DatePickerTileSchema.serializer(), tile)

    private fun decode(json: String) = serializer.json.decodeFromString(DatePickerTileSchema.serializer(), json)

    private fun datePicker() = DatePickerTileSchema(
        id = "date_picker",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        expanded = false,
        selectedDate = "2024-05-17",
        enabled = true,
        kind = DatePickerTileSchema.Kind.OUTLINED,
        confirmLabel = "OK",
        cancelLabel = "Cancel",
        supportingText = null,
        state = DatePickerTileSchema.State.NORMAL,
        iconStyle = DatePickerTileSchema.Style.OUTLINED
    )

    @Test
    fun anUntouchedPickerEncodesNoneOfTheNewKeys() = testCase {
        val json = whenever { encode(datePicker()) }

        then { newKeys.forEach { key -> assertFalse(json.contains("\"$key\""), "$key in $json") } }
    }

    @Test
    fun aPickerWithEveryNewFieldRoundTrips() = testCase {
        val tile = given {
            datePicker().copy(
                label = "Birthday",
                placeholder = "Pick a date",
                shape = ShapeSchema.Rectangle,
                colors = TextFieldColorsSchema(unfocusedContainerColor = ColorSchema.Hex("#FF0000")),
                dialogShape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.LARGE),
                dialogTonalElevation = ElevationSchema.Dp(6),
                dialogDismissOnBackPress = false,
                dialogDismissOnClickOutside = false,
                pickerColors = DatePickerColorsSchema(selectedDayContainerColor = ColorSchema.Hex("#00FF00")),
                pickerTitle = "Choose a day",
                pickerHeadline = "Your birthday",
                pickerShowModeToggle = false,
                yearRange = DatePickerTileSchema.YearRange(start = 2020, end = 2030),
                displayMode = DatePickerTileSchema.DisplayMode.INPUT
            )
        }

        val result = whenever { decode(encode(tile)) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun aPayloadWithoutTheOptionalFieldsDecodes() = testCase {
        val before = given {
            """{"type":"DatePicker","id":"d","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","expanded":false,"enabled":true,"kind":"FILLED","confirmLabel":"OK","cancelLabel":"Cancel","state":"NORMAL","iconStyle":"OUTLINED"}"""
        }

        val decoded = whenever { serializer.decodeTileFromJsonElement(serializer.json.parseToJsonElement(before)) as DatePickerTileSchema }

        then {
            assertEquals("OK", decoded.confirmLabel)
            assertEquals(null, decoded.label)
            assertEquals(null, decoded.colors)
            assertEquals(null, decoded.dialogShape)
            assertEquals(null, decoded.pickerColors)
            assertEquals(null, decoded.yearRange)
            assertEquals(null, decoded.displayMode)
        }
    }
}
