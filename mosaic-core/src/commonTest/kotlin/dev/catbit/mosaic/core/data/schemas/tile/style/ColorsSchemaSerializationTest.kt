package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.KSerializer
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorsSchemaSerializationTest {

    private val json = MosaicSerializer().json
    private val red = ColorSchema.Hex("#FF0000")
    private val onSurface = ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, alpha = 0.38f)

    private fun <T> check(serializer: KSerializer<T>, empty: T, partial: T) {
        assertEquals("{}", json.encodeToString(serializer, empty), "empty value of ${serializer.descriptor.serialName}")
        assertEquals(empty, json.decodeFromString(serializer, "{}"))
        val encoded = json.encodeToString(serializer, partial)
        assertEquals(partial, json.decodeFromString(serializer, encoded), serializer.descriptor.serialName)
    }

    @Test
    fun buttonFamily() {
        check(ButtonColorsSchema.serializer(), ButtonColorsSchema(), ButtonColorsSchema(containerColor = red))
        check(IconButtonColorsSchema.serializer(), IconButtonColorsSchema(), IconButtonColorsSchema(contentColor = onSurface))
    }

    @Test
    fun chipFamily() {
        check(ChipColorsSchema.serializer(), ChipColorsSchema(), ChipColorsSchema(labelColor = red))
        check(FilterChipColorsSchema.serializer(), FilterChipColorsSchema(), FilterChipColorsSchema(iconColor = red))
        check(
            InputChipColorsSchema.serializer(),
            InputChipColorsSchema(),
            InputChipColorsSchema(leadingIconColor = red, trailingIconColor = onSurface)
        )
    }

    @Test
    fun cardAndSelectionControls() {
        check(CardColorsSchema.serializer(), CardColorsSchema(), CardColorsSchema(disabledContainerColor = red))
        check(CheckboxColorsSchema.serializer(), CheckboxColorsSchema(), CheckboxColorsSchema(checkedBoxColor = red))
        check(SwitchColorsSchema.serializer(), SwitchColorsSchema(), SwitchColorsSchema(checkedTrackColor = onSurface))
        check(RadioButtonColorsSchema.serializer(), RadioButtonColorsSchema(), RadioButtonColorsSchema(selectedColor = red))
    }

    @Test
    fun textFieldWithNestedSelectionColors() {
        check(
            TextFieldColorsSchema.serializer(),
            TextFieldColorsSchema(),
            TextFieldColorsSchema(
                focusedIndicatorColor = red,
                selectionColors = TextSelectionColorsSchema(handleColor = onSurface)
            )
        )
        check(
            TextSelectionColorsSchema.serializer(),
            TextSelectionColorsSchema(),
            TextSelectionColorsSchema(backgroundColor = red)
        )
    }

    @Test
    fun pickersWithNestedTextFieldColors() {
        check(
            DatePickerColorsSchema.serializer(),
            DatePickerColorsSchema(),
            DatePickerColorsSchema(
                selectedDayContainerColor = red,
                dateTextFieldColors = TextFieldColorsSchema(cursorColor = onSurface)
            )
        )
        check(TimePickerColorsSchema.serializer(), TimePickerColorsSchema(), TimePickerColorsSchema(clockDialColor = red))
    }

    @Test
    fun menuAndNavigation() {
        check(MenuItemColorsSchema.serializer(), MenuItemColorsSchema(), MenuItemColorsSchema(textColor = red))
        check(
            NavigationBarItemColorsSchema.serializer(),
            NavigationBarItemColorsSchema(),
            NavigationBarItemColorsSchema(indicatorColor = red)
        )
        check(
            NavigationRailItemColorsSchema.serializer(),
            NavigationRailItemColorsSchema(),
            NavigationRailItemColorsSchema(selectedIconColor = onSurface)
        )
        check(
            WideNavigationRailColorsSchema.serializer(),
            WideNavigationRailColorsSchema(),
            WideNavigationRailColorsSchema(modalScrimColor = red)
        )
        check(TopAppBarColorsSchema.serializer(), TopAppBarColorsSchema(), TopAppBarColorsSchema(scrolledContainerColor = red))
    }

    @Test
    fun partialOverrideKeepsTheOthersNull() {
        val colors = ButtonColorsSchema(containerColor = red)

        assertEquals(null, colors.contentColor)
        assertEquals(null, colors.disabledContainerColor)
        assertEquals(null, colors.disabledContentColor)
    }
}
