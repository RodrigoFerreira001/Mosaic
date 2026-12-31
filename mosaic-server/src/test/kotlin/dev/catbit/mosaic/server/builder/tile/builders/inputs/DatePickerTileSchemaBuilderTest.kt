package dev.catbit.mosaic.server.builder.tile.builders.inputs

import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DatePickerTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.style.datePickerColors
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.textFieldColors
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeLarge
import dev.catbit.mosaic.server.builder.style.themeShapeMedium
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class DatePickerTileSchemaBuilderTest {

    private val serializer = MosaicSerializer()

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as DatePickerTileSchema

    @Test
    fun aPickerWithoutAppearanceHasNoOptionalFields() = testCase {
        val tile = whenever { build { DatePicker(confirmLabel = "OK", cancelLabel = "Cancel") } }

        then {
            assertNull(tile.label)
            assertNull(tile.placeholder)
            assertNull(tile.shape)
            assertNull(tile.colors)
            assertNull(tile.dialogShape)
            assertNull(tile.dialogTonalElevation)
            assertNull(tile.dialogDismissOnBackPress)
            assertNull(tile.dialogDismissOnClickOutside)
            assertNull(tile.pickerColors)
            assertNull(tile.pickerTitle)
            assertNull(tile.pickerHeadline)
            assertNull(tile.pickerShowModeToggle)
            assertNull(tile.yearRange)
            assertNull(tile.displayMode)
            val json = serializer.json.encodeToString(DatePickerTileSchema.serializer(), tile)
            listOf("label", "placeholder", "dialogShape", "pickerColors", "yearRange", "displayMode").forEach { assertFalse(json.contains("\"$it\""), json) }
        }
    }

    @Test
    fun everyNewParameterReachesTheSchema() = testCase {
        val tile = whenever {
            build {
                DatePicker(
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    label = "Birthday",
                    placeholder = "Pick a date",
                    shape = themeShape(themeShapeMedium()),
                    colors = textFieldColors(unfocusedContainerColor = color(themeColorPrimary())),
                    dialogShape = themeShape(themeShapeLarge()),
                    dialogTonalElevation = elevation(6),
                    dialogDismissOnBackPress = false,
                    dialogDismissOnClickOutside = false,
                    pickerColors = datePickerColors(selectedDayContainerColor = color(themeColorTertiary())),
                    pickerTitle = "Choose a day",
                    pickerHeadline = "Your birthday",
                    pickerShowModeToggle = false,
                    yearRange = datePickerYearRange(2020, 2030),
                    displayMode = inputDatePickerMode()
                )
            }
        }

        then {
            assertEquals("Birthday", tile.label)
            assertEquals("Pick a date", tile.placeholder)
            assertEquals(themeShape(themeShapeMedium()), tile.shape)
            assertEquals(TextFieldColorsSchema(unfocusedContainerColor = color(themeColorPrimary())), tile.colors)
            assertEquals(themeShape(themeShapeLarge()), tile.dialogShape)
            assertEquals(elevation(6), tile.dialogTonalElevation)
            assertEquals(false, tile.dialogDismissOnBackPress)
            assertEquals(false, tile.dialogDismissOnClickOutside)
            assertEquals(DatePickerColorsSchema(selectedDayContainerColor = color(themeColorTertiary())), tile.pickerColors)
            assertEquals("Choose a day", tile.pickerTitle)
            assertEquals("Your birthday", tile.pickerHeadline)
            assertEquals(false, tile.pickerShowModeToggle)
            assertEquals(DatePickerTileSchema.YearRange(2020, 2030), tile.yearRange)
            assertEquals(DatePickerTileSchema.DisplayMode.INPUT, tile.displayMode)
        }
    }

    @Test
    fun theDisplayModeHelpersReturnTheirModes() = testCase {
        val results = whenever { listOf(pickerDatePickerMode(), inputDatePickerMode()) }

        then { assertEquals(listOf(DatePickerTileSchema.DisplayMode.PICKER, DatePickerTileSchema.DisplayMode.INPUT), results) }
    }
}
