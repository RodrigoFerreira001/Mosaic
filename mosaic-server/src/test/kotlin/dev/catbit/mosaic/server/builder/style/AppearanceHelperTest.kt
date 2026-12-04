package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.InputChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationBarItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextSelectionColorsSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurface
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import kotlin.test.Test
import kotlin.test.assertEquals

class AppearanceHelperTest {

    private val json = MosaicSerializer().json
    private val primary = color(themeColorPrimary())
    private val faded = color(themeColorOnSurface(), alpha = 0.38f)

    @Test
    fun helpersWithoutArgumentsBuildTheEmptySchema() {
        assertEquals(ButtonColorsSchema(), buttonColors())
        assertEquals(CardColorsSchema(), cardColors())
        assertEquals(TextFieldColorsSchema(), textFieldColors())
        assertEquals(ButtonElevationSchema(), buttonElevation())
        assertEquals(CardElevationSchema(), cardElevation())
        assertEquals("{}", json.encodeToString(ButtonColorsSchema.serializer(), buttonColors()))
        assertEquals("{}", json.encodeToString(ButtonElevationSchema.serializer(), buttonElevation()))
    }

    @Test
    fun colorHelpersMapEveryParameterByName() {
        assertEquals(
            ButtonColorsSchema(containerColor = primary, disabledContentColor = faded),
            buttonColors(containerColor = primary, disabledContentColor = faded)
        )
        assertEquals(ChipColorsSchema(labelColor = primary), chipColors(labelColor = primary))
        assertEquals(FilterChipColorsSchema(iconColor = faded), filterChipColors(iconColor = faded))
        assertEquals(
            InputChipColorsSchema(leadingIconColor = primary, trailingIconColor = faded),
            inputChipColors(leadingIconColor = primary, trailingIconColor = faded)
        )
        assertEquals(
            NavigationBarItemColorsSchema(indicatorColor = primary),
            navigationBarItemColors(indicatorColor = primary)
        )
    }

    @Test
    fun nestedColorHelpersCompose() {
        val selection = textSelectionColors(handleColor = primary)

        assertEquals(TextSelectionColorsSchema(handleColor = primary), selection)
        assertEquals(
            TextFieldColorsSchema(selectionColors = selection, focusedIndicatorColor = faded),
            textFieldColors(selectionColors = selection, focusedIndicatorColor = faded)
        )
        assertEquals(
            DatePickerColorsSchema(dateTextFieldColors = textFieldColors(cursorColor = primary)),
            datePickerColors(dateTextFieldColors = textFieldColors(cursorColor = primary))
        )
    }

    @Test
    fun elevationHelpersBuildDpAndLevelValues() {
        assertEquals(ElevationSchema.Dp(3), elevation(3))
        assertEquals(ElevationSchema.Level(ElevationSchema.Level.Value.LEVEL_4), elevation(elevationLevel4()))
        assertEquals(
            listOf(
                ElevationSchema.Level.Value.LEVEL_0, ElevationSchema.Level.Value.LEVEL_1, ElevationSchema.Level.Value.LEVEL_2,
                ElevationSchema.Level.Value.LEVEL_3, ElevationSchema.Level.Value.LEVEL_4, ElevationSchema.Level.Value.LEVEL_5
            ),
            listOf(
                elevationLevel0(), elevationLevel1(), elevationLevel2(), elevationLevel3(), elevationLevel4(), elevationLevel5()
            )
        )
    }

    @Test
    fun elevationSchemaHelpersMapEveryParameterByName() {
        val two = elevation(2)
        val level = elevation(elevationLevel1())

        assertEquals(ButtonElevationSchema(pressedElevation = two), buttonElevation(pressedElevation = two))
        assertEquals(
            ChipElevationSchema(elevation = level, draggedElevation = two),
            chipElevation(elevation = level, draggedElevation = two)
        )
        assertEquals(SelectableChipElevationSchema(disabledElevation = two), selectableChipElevation(disabledElevation = two))
        assertEquals(CardElevationSchema(defaultElevation = level), cardElevation(defaultElevation = level))
        assertEquals(
            FloatingActionButtonElevationSchema(hoveredElevation = two),
            floatingActionButtonElevation(hoveredElevation = two)
        )
    }

    @Test
    fun paddingValuesOverloadsBuildThePaddingSchema() {
        assertEquals(PaddingSchema(top = 4, end = 16, bottom = 8, start = 2), paddingValues(top = 4, end = 16, bottom = 8, start = 2))
        assertEquals(PaddingSchema(top = 4, end = 0, bottom = 0, start = 0), paddingValues(top = 4))
        assertEquals(PaddingSchema(top = 4, end = 16, bottom = 4, start = 16), paddingValues(horizontal = 16, vertical = 4))
        assertEquals(PaddingSchema(top = 6, end = 6, bottom = 6, start = 6), paddingValues(all = 6))
    }

    @Test
    fun borderStrokeBuildsColorAndThicknessOnly() {
        assertEquals(BorderStrokeSchema(color = primary, thickness = 2), borderStroke(color = primary, thickness = 2))
        assertEquals(
            """{"color":{"type":"theme","value":"PRIMARY"},"thickness":2}""",
            json.encodeToString(BorderStrokeSchema.serializer(), borderStroke(primary, 2))
        )
    }
}
