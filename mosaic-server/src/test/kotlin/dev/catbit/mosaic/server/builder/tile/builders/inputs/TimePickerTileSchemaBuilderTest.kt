package dev.catbit.mosaic.server.builder.tile.builders.inputs

import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TimePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimePickerTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.style.textFieldColors
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeLarge
import dev.catbit.mosaic.server.builder.style.themeShapeMedium
import dev.catbit.mosaic.server.builder.style.timePickerColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class TimePickerTileSchemaBuilderTest {

    private val serializer = MosaicSerializer()

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as TimePickerTileSchema

    @Test
    fun aPickerWithoutAppearanceHasNoOptionalFields() = testCase {
        val tile = whenever { build { TimePicker(confirmLabel = "OK", cancelLabel = "Cancel") } }

        then {
            assertNull(tile.label)
            assertNull(tile.placeholder)
            assertNull(tile.shape)
            assertNull(tile.colors)
            assertNull(tile.dialogShape)
            assertNull(tile.dialogContainerColor)
            assertNull(tile.dialogTitle)
            assertNull(tile.dialogDismissOnBackPress)
            assertNull(tile.dialogDismissOnClickOutside)
            assertNull(tile.pickerColors)
            assertNull(tile.pickerLayoutType)
            assertNull(tile.is24Hour)
            val json = serializer.json.encodeToString(TimePickerTileSchema.serializer(), tile)
            listOf("label", "placeholder", "dialogShape", "pickerColors", "pickerLayoutType", "is24Hour").forEach { assertFalse(json.contains("\"$it\""), json) }
        }
    }

    @Test
    fun everyNewParameterReachesTheSchema() = testCase {
        val tile = whenever {
            build {
                TimePicker(
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    label = "Alarm",
                    placeholder = "Pick a time",
                    shape = themeShape(themeShapeMedium()),
                    colors = textFieldColors(unfocusedContainerColor = color(themeColorPrimary())),
                    dialogShape = themeShape(themeShapeLarge()),
                    dialogContainerColor = color(themeColorSurfaceVariant()),
                    dialogTitle = "Set the alarm",
                    dialogDismissOnBackPress = false,
                    dialogDismissOnClickOutside = false,
                    pickerColors = timePickerColors(clockDialColor = color(themeColorTertiary())),
                    pickerLayoutType = horizontalTimePickerLayout(),
                    is24Hour = false
                )
            }
        }

        then {
            assertEquals("Alarm", tile.label)
            assertEquals("Pick a time", tile.placeholder)
            assertEquals(themeShape(themeShapeMedium()), tile.shape)
            assertEquals(TextFieldColorsSchema(unfocusedContainerColor = color(themeColorPrimary())), tile.colors)
            assertEquals(themeShape(themeShapeLarge()), tile.dialogShape)
            assertEquals(color(themeColorSurfaceVariant()), tile.dialogContainerColor)
            assertEquals("Set the alarm", tile.dialogTitle)
            assertEquals(false, tile.dialogDismissOnBackPress)
            assertEquals(false, tile.dialogDismissOnClickOutside)
            assertEquals(TimePickerColorsSchema(clockDialColor = color(themeColorTertiary())), tile.pickerColors)
            assertEquals(TimePickerTileSchema.LayoutType.HORIZONTAL, tile.pickerLayoutType)
            assertEquals(false, tile.is24Hour)
        }
    }

    @Test
    fun theLayoutHelpersReturnTheirLayouts() = testCase {
        val results = whenever { listOf(verticalTimePickerLayout(), horizontalTimePickerLayout()) }

        then { assertEquals(listOf(TimePickerTileSchema.LayoutType.VERTICAL, TimePickerTileSchema.LayoutType.HORIZONTAL), results) }
    }
}
