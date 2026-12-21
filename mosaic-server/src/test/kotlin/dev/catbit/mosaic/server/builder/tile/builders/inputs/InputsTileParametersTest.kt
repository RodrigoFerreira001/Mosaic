package dev.catbit.mosaic.server.builder.tile.builders.inputs

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.events.screen.ChangeScreenStateEventSchema.State
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema.Style
import dev.catbit.mosaic.core.data.schemas.text.FontFamilySchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatRangeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadioButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SliderColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SwitchColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TimePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DatePickerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DateRangePickerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DropdownListTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RadioButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RangeSliderTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.SliderTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.SwitchTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TextFieldTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimeInputTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimePickerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TriStateCheckboxTileSchema
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.gone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class InputsTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun checkboxPutsEveryParameterInItsField() {
        val checkedValue = true
        val enabledValue = false
        val colorsValue = CheckboxColorsSchema(checkedCheckmarkColor = ColorSchema.Hex("#0002A4"))
        assertEquals(
            CheckboxTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                checked = checkedValue,
                enabled = enabledValue,
                colors = colorsValue
            ),
            single {
                Checkbox(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    checked = checkedValue,
                    enabled = enabledValue,
                    colors = colorsValue
                )
            }
        )
    }

    @Test
    fun checkboxWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            CheckboxTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                checked = false,
                enabled = true,
                colors = null
            ),
            single { Checkbox(id = "t") }
        )
    }

    @Test
    fun datePickerPutsEveryParameterInItsField() {
        val selectedDateValue = "selectedDate"
        val enabledValue = false
        val kindValue = DatePickerTileSchema.Kind.FILLED
        val confirmLabelValue = "confirmLabel"
        val cancelLabelValue = "cancelLabel"
        val supportingTextValue = "supportingText"
        val stateValue = DatePickerTileSchema.State.ERROR
        val iconStyleValue = DatePickerTileSchema.Style.SHARP
        val labelValue = "label"
        val placeholderValue = "placeholder"
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(692, 692, 692, 692))
        val colorsValue = TextFieldColorsSchema(focusedTextColor = ColorSchema.Hex("#0002B5"))
        val dialogShapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(694, 694, 694, 694))
        val dialogTonalElevationValue = ElevationSchema.Dp(695)
        val dialogDismissOnBackPressValue = true
        val dialogDismissOnClickOutsideValue = false
        val pickerColorsValue = DatePickerColorsSchema(containerColor = ColorSchema.Hex("#0002BA"))
        val pickerTitleValue = "pickerTitle"
        val pickerHeadlineValue = "pickerHeadline"
        val pickerShowModeToggleValue = true
        val yearRangeValue = datePickerYearRange(1950, 2702)
        val displayModeValue = DatePickerTileSchema.DisplayMode.INPUT
        assertEquals(
            DatePickerTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                expanded = false,
                selectedDate = selectedDateValue,
                enabled = enabledValue,
                kind = kindValue,
                confirmLabel = confirmLabelValue,
                cancelLabel = cancelLabelValue,
                supportingText = supportingTextValue,
                state = stateValue,
                iconStyle = iconStyleValue,
                label = labelValue,
                placeholder = placeholderValue,
                shape = shapeValue,
                colors = colorsValue,
                dialogShape = dialogShapeValue,
                dialogTonalElevation = dialogTonalElevationValue,
                dialogDismissOnBackPress = dialogDismissOnBackPressValue,
                dialogDismissOnClickOutside = dialogDismissOnClickOutsideValue,
                pickerColors = pickerColorsValue,
                pickerTitle = pickerTitleValue,
                pickerHeadline = pickerHeadlineValue,
                pickerShowModeToggle = pickerShowModeToggleValue,
                yearRange = yearRangeValue,
                displayMode = displayModeValue
            ),
            single {
                DatePicker(
                    id = "t",
                    events = events,
                    style = style,
                    searchableTerms = terms,
                    visibility = gone(),
                    selectedDate = selectedDateValue,
                    enabled = enabledValue,
                    kind = kindValue,
                    confirmLabel = confirmLabelValue,
                    cancelLabel = cancelLabelValue,
                    supportingText = supportingTextValue,
                    state = stateValue,
                    iconStyle = iconStyleValue,
                    label = labelValue,
                    placeholder = placeholderValue,
                    shape = shapeValue,
                    colors = colorsValue,
                    dialogShape = dialogShapeValue,
                    dialogTonalElevation = dialogTonalElevationValue,
                    dialogDismissOnBackPress = dialogDismissOnBackPressValue,
                    dialogDismissOnClickOutside = dialogDismissOnClickOutsideValue,
                    pickerColors = pickerColorsValue,
                    pickerTitle = pickerTitleValue,
                    pickerHeadline = pickerHeadlineValue,
                    pickerShowModeToggle = pickerShowModeToggleValue,
                    yearRange = yearRangeValue,
                    displayMode = displayModeValue
                )
            }
        )
    }

    @Test
    fun datePickerWithOnlyTheRequiredParametersTakesItsDefaults() {
        val confirmLabelValue = "confirmLabel"
        val cancelLabelValue = "cancelLabel"
        assertEquals(
            DatePickerTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                expanded = false,
                selectedDate = null,
                enabled = true,
                kind = outlinedDatePicker(),
                confirmLabel = confirmLabelValue,
                cancelLabel = cancelLabelValue,
                supportingText = null,
                state = normalDatePicker(),
                iconStyle = outlinedDatePickerIcon(),
                label = null,
                placeholder = null,
                shape = null,
                colors = null,
                dialogShape = null,
                dialogTonalElevation = null,
                dialogDismissOnBackPress = null,
                dialogDismissOnClickOutside = null,
                pickerColors = null,
                pickerTitle = null,
                pickerHeadline = null,
                pickerShowModeToggle = null,
                yearRange = null,
                displayMode = null
            ),
            single { DatePicker(id = "t", confirmLabel = confirmLabelValue, cancelLabel = cancelLabelValue) }
        )
    }

    @Test
    fun dateRangePickerPutsEveryParameterInItsField() {
        val startDateValue = "startDate"
        val endDateValue = "endDate"
        val displayModeValue = DateRangePickerTileSchema.DisplayMode.INPUT
        val yearRangeValue = dateRangePickerYearRange(1960, 2712)
        val colorsValue = DatePickerColorsSchema(containerColor = ColorSchema.Hex("#0002C9"))
        val titleValue = "title"
        val headlineValue = "headline"
        val showModeToggleValue = false
        assertEquals(
            DateRangePickerTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                startDate = startDateValue,
                endDate = endDateValue,
                displayMode = displayModeValue,
                yearRange = yearRangeValue,
                colors = colorsValue,
                title = titleValue,
                headline = headlineValue,
                showModeToggle = showModeToggleValue
            ),
            single {
                DateRangePicker(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    startDate = startDateValue,
                    endDate = endDateValue,
                    displayMode = displayModeValue,
                    yearRange = yearRangeValue,
                    colors = colorsValue,
                    title = titleValue,
                    headline = headlineValue,
                    showModeToggle = showModeToggleValue
                )
            }
        )
    }

    @Test
    fun dateRangePickerWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            DateRangePickerTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                startDate = null,
                endDate = null,
                displayMode = null,
                yearRange = null,
                colors = null,
                title = null,
                headline = null,
                showModeToggle = null
            ),
            single { DateRangePicker(id = "t") }
        )
    }

    @Test
    fun dropdownListPutsEveryParameterInItsField() {
        val optionsValue = persistentListOf(selectOption(id = "optA", label = "A"), selectOption(id = "optB", label = "B"))
        val selectedOptionIdValue = "optB"
        val enabledValue = false
        val kindValue = DropdownListTileSchema.Kind.FILLED
        val supportingTextValue = "supportingText"
        val stateValue = DropdownListTileSchema.State.ERROR
        val labelValue = "label"
        val placeholderValue = "placeholder"
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(730, 730, 730, 730))
        val colorsValue = TextFieldColorsSchema(focusedTextColor = ColorSchema.Hex("#0002DB"))
        val menuShapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(732, 732, 732, 732))
        val menuContainerColorValue = ColorSchema.Hex("#0002DD")
        val menuTonalElevationValue = ElevationSchema.Dp(734)
        val menuShadowElevationValue = ElevationSchema.Dp(735)
        val menuBorderValue = BorderStrokeSchema(color = ColorSchema.Hex("#0002E0"), thickness = 736)
        val menuMatchAnchorWidthValue = true
        val itemColorsValue = MenuItemColorsSchema(textColor = ColorSchema.Hex("#0002E2"))
        val itemContentPaddingValue = PaddingSchema(top = 739, end = 1739, bottom = 2739, start = 3739)
        assertEquals(
            DropdownListTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                expanded = false,
                options = optionsValue,
                selectedOptionId = selectedOptionIdValue,
                enabled = enabledValue,
                kind = kindValue,
                supportingText = supportingTextValue,
                state = stateValue,
                label = labelValue,
                placeholder = placeholderValue,
                shape = shapeValue,
                colors = colorsValue,
                menuShape = menuShapeValue,
                menuContainerColor = menuContainerColorValue,
                menuTonalElevation = menuTonalElevationValue,
                menuShadowElevation = menuShadowElevationValue,
                menuBorder = menuBorderValue,
                menuMatchAnchorWidth = menuMatchAnchorWidthValue,
                itemColors = itemColorsValue,
                itemContentPadding = itemContentPaddingValue
            ),
            single {
                DropdownList(
                    id = "t",
                    events = events,
                    style = style,
                    searchableTerms = terms,
                    visibility = gone(),
                    options = optionsValue,
                    selectedOptionId = selectedOptionIdValue,
                    enabled = enabledValue,
                    kind = kindValue,
                    supportingText = supportingTextValue,
                    state = stateValue,
                    label = labelValue,
                    placeholder = placeholderValue,
                    shape = shapeValue,
                    colors = colorsValue,
                    menuShape = menuShapeValue,
                    menuContainerColor = menuContainerColorValue,
                    menuTonalElevation = menuTonalElevationValue,
                    menuShadowElevation = menuShadowElevationValue,
                    menuBorder = menuBorderValue,
                    menuMatchAnchorWidth = menuMatchAnchorWidthValue,
                    itemColors = itemColorsValue,
                    itemContentPadding = itemContentPaddingValue
                )
            }
        )
    }

    @Test
    fun dropdownListWithOnlyTheRequiredParametersTakesItsDefaults() {
        val optionsValue = persistentListOf(selectOption(id = "optA", label = "A"), selectOption(id = "optB", label = "B"))
        val selectedOptionIdValue = "optB"
        assertEquals(
            DropdownListTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                expanded = false,
                options = optionsValue,
                selectedOptionId = selectedOptionIdValue,
                enabled = true,
                kind = outlinedDropdownList(),
                supportingText = null,
                state = normalDropdownList(),
                label = null,
                placeholder = null,
                shape = null,
                colors = null,
                menuShape = null,
                menuContainerColor = null,
                menuTonalElevation = null,
                menuShadowElevation = null,
                menuBorder = null,
                menuMatchAnchorWidth = null,
                itemColors = null,
                itemContentPadding = null
            ),
            single { DropdownList(id = "t", options = optionsValue, selectedOptionId = selectedOptionIdValue) }
        )
    }

    @Test
    fun radioButtonPutsEveryParameterInItsField() {
        val selectedValue = true
        val enabledValue = false
        val groupIdValue = "groupId"
        val colorsValue = RadioButtonColorsSchema(selectedColor = ColorSchema.Hex("#0002EC"))
        assertEquals(
            RadioButtonTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                selected = selectedValue,
                enabled = enabledValue,
                groupId = groupIdValue,
                colors = colorsValue
            ),
            single {
                RadioButton(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    selected = selectedValue,
                    enabled = enabledValue,
                    groupId = groupIdValue,
                    colors = colorsValue
                )
            }
        )
    }

    @Test
    fun radioButtonWithOnlyTheRequiredParametersTakesItsDefaults() {
        val groupIdValue = "groupId"
        assertEquals(
            RadioButtonTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                selected = false,
                enabled = true,
                groupId = groupIdValue,
                colors = null
            ),
            single { RadioButton(id = "t", groupId = groupIdValue) }
        )
    }

    @Test
    fun rangeSliderPutsEveryParameterInItsField() {
        val valueValue = FloatRangeSchema(start = 754.25f, end = 754.75f)
        val valueRangeValue = FloatRangeSchema(start = 755.25f, end = 755.75f)
        val stepsValue = 756
        val enabledValue = false
        val colorsValue = SliderColorsSchema(thumbColor = ColorSchema.Hex("#0002F6"))
        assertEquals(
            RangeSliderTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                value = valueValue,
                valueRange = valueRangeValue,
                steps = stepsValue,
                enabled = enabledValue,
                colors = colorsValue
            ),
            single {
                RangeSlider(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    value = valueValue,
                    valueRange = valueRangeValue,
                    steps = stepsValue,
                    enabled = enabledValue,
                    colors = colorsValue
                )
            }
        )
    }

    @Test
    fun rangeSliderWithOnlyTheRequiredParametersTakesItsDefaults() {
        val valueValue = FloatRangeSchema(start = 754.25f, end = 754.75f)
        val valueRangeValue = FloatRangeSchema(start = 755.25f, end = 755.75f)
        assertEquals(
            RangeSliderTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                value = valueValue,
                valueRange = null,
                steps = null,
                enabled = null,
                colors = null
            ),
            single { RangeSlider(id = "t", value = valueValue) }
        )
    }

    @Test
    fun sliderPutsEveryParameterInItsField() {
        val valueValue = 764.5f
        val valueRangeValue = FloatRangeSchema(start = 765.25f, end = 765.75f)
        val stepsValue = 766
        val enabledValue = true
        val colorsValue = SliderColorsSchema(thumbColor = ColorSchema.Hex("#000300"))
        assertEquals(
            SliderTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                value = valueValue,
                valueRange = valueRangeValue,
                steps = stepsValue,
                enabled = enabledValue,
                colors = colorsValue
            ),
            single {
                Slider(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    value = valueValue,
                    valueRange = valueRangeValue,
                    steps = stepsValue,
                    enabled = enabledValue,
                    colors = colorsValue
                )
            }
        )
    }

    @Test
    fun sliderWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            SliderTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                value = 0f,
                valueRange = null,
                steps = null,
                enabled = null,
                colors = null
            ),
            single { Slider(id = "t") }
        )
    }

    @Test
    fun switchPutsEveryParameterInItsField() {
        val checkedValue = true
        val enabledValue = false
        val colorsValue = SwitchColorsSchema(checkedThumbColor = ColorSchema.Hex("#000308"))
        val thumbIconValue = IconSchema(name = "thumbIcon", color = null, size = 777, style = IconSchema.Style.SHARP)
        assertEquals(
            SwitchTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                checked = checkedValue,
                enabled = enabledValue,
                colors = colorsValue,
                thumbIcon = thumbIconValue
            ),
            single {
                Switch(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    checked = checkedValue,
                    enabled = enabledValue,
                    colors = colorsValue,
                    thumbIcon = thumbIconValue
                )
            }
        )
    }

    @Test
    fun switchWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            SwitchTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                checked = false,
                enabled = true,
                colors = null,
                thumbIcon = null
            ),
            single { Switch(id = "t") }
        )
    }

    @Test
    fun textFieldPutsEveryParameterInItsField() {
        val valueValue = "value"
        val enabledValue = false
        val leadingIconValue = IconSchema(name = "leadingIcon", color = null, size = 785, style = IconSchema.Style.SHARP)
        val clickableLeadingIconValue = true
        val trailingIconValue = IconSchema(name = "trailingIcon", color = null, size = 787, style = IconSchema.Style.SHARP)
        val clickableTrailingIconValue = false
        val prefixTextValue = "prefixText"
        val suffixTextValue = "suffixText"
        val placeholderValue = "placeholder"
        val labelValue = "label"
        val supportingTextValue = "supportingText"
        val minLinesValue = 794
        val maxLinesValue = 795
        val kindValue = TextFieldTileSchema.Kind.FILLED
        val stateValue = TextFieldTileSchema.State.ERROR
        val keyboardOptionsValue = keyboardOptions(
            autoCorrectEnabled = false,
            showKeyboardOnFocus = true,
            capitalization = keyboardCapitalizationWords(),
            keyboardType = keyboardTypeEmail(),
            imeAction = keyboardImeActionDone()
        )
        val visualTransformationValue = keyboardVisualTransformationPassword()
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(800, 800, 800, 800))
        val colorsValue = TextFieldColorsSchema(focusedTextColor = ColorSchema.Hex("#000321"))
        val readOnlyValue = false
        val colorValue = ColorSchema.Hex("#000323")
        val typographyValue = TypographySchema.LABEL_SMALL
        val fontSizeValue = 805.5f
        val fontStyleValue = FontStyleSchema.ITALIC
        val fontWeightValue = FontWeightSchema.BLACK
        val fontFamilyValue = FontFamilySchema.CURSIVE
        val letterSpacingValue = 809.5f
        val textDecorationValue = TextDecorationSchema.LINE_THROUGH
        val textAlignValue = TextAlignSchema.END
        val lineHeightValue = 812.5f
        assertEquals(
            TextFieldTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                value = valueValue,
                enabled = enabledValue,
                leadingIcon = leadingIconValue,
                clickableLeadingIcon = clickableLeadingIconValue,
                trailingIcon = trailingIconValue,
                clickableTrailingIcon = clickableTrailingIconValue,
                prefixText = prefixTextValue,
                suffixText = suffixTextValue,
                placeholder = placeholderValue,
                label = labelValue,
                supportingText = supportingTextValue,
                minLines = minLinesValue,
                maxLines = maxLinesValue,
                kind = kindValue,
                state = stateValue,
                keyboardOptions = keyboardOptionsValue,
                visualTransformation = visualTransformationValue,
                shape = shapeValue,
                colors = colorsValue,
                readOnly = readOnlyValue,
                color = colorValue,
                typography = typographyValue,
                fontSize = fontSizeValue,
                fontStyle = fontStyleValue,
                fontWeight = fontWeightValue,
                fontFamily = fontFamilyValue,
                letterSpacing = letterSpacingValue,
                textDecoration = textDecorationValue,
                textAlign = textAlignValue,
                lineHeight = lineHeightValue
            ),
            single {
                TextField(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    value = valueValue,
                    enabled = enabledValue,
                    leadingIcon = leadingIconValue,
                    clickableLeadingIcon = clickableLeadingIconValue,
                    trailingIcon = trailingIconValue,
                    clickableTrailingIcon = clickableTrailingIconValue,
                    prefixText = prefixTextValue,
                    suffixText = suffixTextValue,
                    placeholder = placeholderValue,
                    label = labelValue,
                    supportingText = supportingTextValue,
                    minLines = minLinesValue,
                    maxLines = maxLinesValue,
                    kind = kindValue,
                    state = stateValue,
                    keyboardOptions = keyboardOptionsValue,
                    visualTransformation = visualTransformationValue,
                    shape = shapeValue,
                    colors = colorsValue,
                    readOnly = readOnlyValue,
                    color = colorValue,
                    typography = typographyValue,
                    fontSize = fontSizeValue,
                    fontStyle = fontStyleValue,
                    fontWeight = fontWeightValue,
                    fontFamily = fontFamilyValue,
                    letterSpacing = letterSpacingValue,
                    textDecoration = textDecorationValue,
                    textAlign = textAlignValue,
                    lineHeight = lineHeightValue
                )
            }
        )
    }

    @Test
    fun textFieldWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            TextFieldTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                value = "",
                enabled = true,
                leadingIcon = null,
                clickableLeadingIcon = false,
                trailingIcon = null,
                clickableTrailingIcon = true,
                prefixText = null,
                suffixText = null,
                placeholder = null,
                label = null,
                supportingText = null,
                minLines = 1,
                maxLines = Int.MAX_VALUE,
                kind = outlinedTextField(),
                state = normalTextField(),
                keyboardOptions = null,
                visualTransformation = null,
                shape = null,
                colors = null,
                readOnly = null,
                color = null,
                typography = null,
                fontSize = null,
                fontStyle = null,
                fontWeight = null,
                fontFamily = null,
                letterSpacing = null,
                textDecoration = null,
                textAlign = null,
                lineHeight = null
            ),
            single { TextField(id = "t") }
        )
    }

    @Test
    fun timeInputPutsEveryParameterInItsField() {
        val timeValue = "time"
        val is24HourValue = true
        val colorsValue = TimePickerColorsSchema(clockDialColor = ColorSchema.Hex("#000334"))
        assertEquals(
            TimeInputTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                time = timeValue,
                is24Hour = is24HourValue,
                colors = colorsValue
            ),
            single {
                TimeInput(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    time = timeValue,
                    is24Hour = is24HourValue,
                    colors = colorsValue
                )
            }
        )
    }

    @Test
    fun timeInputWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            TimeInputTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                time = null,
                is24Hour = null,
                colors = null
            ),
            single { TimeInput(id = "t") }
        )
    }

    @Test
    fun timePickerPutsEveryParameterInItsField() {
        val selectedTimeValue = "selectedTime"
        val enabledValue = false
        val kindValue = TimePickerTileSchema.Kind.FILLED
        val confirmLabelValue = "confirmLabel"
        val cancelLabelValue = "cancelLabel"
        val supportingTextValue = "supportingText"
        val stateValue = TimePickerTileSchema.State.ERROR
        val iconStyleValue = TimePickerTileSchema.Style.SHARP
        val labelValue = "label"
        val placeholderValue = "placeholder"
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(836, 836, 836, 836))
        val colorsValue = TextFieldColorsSchema(focusedTextColor = ColorSchema.Hex("#000345"))
        val dialogShapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(838, 838, 838, 838))
        val dialogContainerColorValue = ColorSchema.Hex("#000347")
        val dialogTitleValue = "dialogTitle"
        val dialogDismissOnBackPressValue = false
        val dialogDismissOnClickOutsideValue = true
        val pickerColorsValue = TimePickerColorsSchema(clockDialColor = ColorSchema.Hex("#00034B"))
        val pickerLayoutTypeValue = TimePickerTileSchema.LayoutType.HORIZONTAL
        val is24HourValue = false
        assertEquals(
            TimePickerTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                expanded = false,
                selectedTime = selectedTimeValue,
                enabled = enabledValue,
                kind = kindValue,
                confirmLabel = confirmLabelValue,
                cancelLabel = cancelLabelValue,
                supportingText = supportingTextValue,
                state = stateValue,
                iconStyle = iconStyleValue,
                label = labelValue,
                placeholder = placeholderValue,
                shape = shapeValue,
                colors = colorsValue,
                dialogShape = dialogShapeValue,
                dialogContainerColor = dialogContainerColorValue,
                dialogTitle = dialogTitleValue,
                dialogDismissOnBackPress = dialogDismissOnBackPressValue,
                dialogDismissOnClickOutside = dialogDismissOnClickOutsideValue,
                pickerColors = pickerColorsValue,
                pickerLayoutType = pickerLayoutTypeValue,
                is24Hour = is24HourValue
            ),
            single {
                TimePicker(
                    id = "t",
                    events = events,
                    style = style,
                    searchableTerms = terms,
                    visibility = gone(),
                    selectedTime = selectedTimeValue,
                    enabled = enabledValue,
                    kind = kindValue,
                    confirmLabel = confirmLabelValue,
                    cancelLabel = cancelLabelValue,
                    supportingText = supportingTextValue,
                    state = stateValue,
                    iconStyle = iconStyleValue,
                    label = labelValue,
                    placeholder = placeholderValue,
                    shape = shapeValue,
                    colors = colorsValue,
                    dialogShape = dialogShapeValue,
                    dialogContainerColor = dialogContainerColorValue,
                    dialogTitle = dialogTitleValue,
                    dialogDismissOnBackPress = dialogDismissOnBackPressValue,
                    dialogDismissOnClickOutside = dialogDismissOnClickOutsideValue,
                    pickerColors = pickerColorsValue,
                    pickerLayoutType = pickerLayoutTypeValue,
                    is24Hour = is24HourValue
                )
            }
        )
    }

    @Test
    fun timePickerWithOnlyTheRequiredParametersTakesItsDefaults() {
        val confirmLabelValue = "confirmLabel"
        val cancelLabelValue = "cancelLabel"
        assertEquals(
            TimePickerTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                expanded = false,
                selectedTime = null,
                enabled = true,
                kind = outlinedTimePicker(),
                confirmLabel = confirmLabelValue,
                cancelLabel = cancelLabelValue,
                supportingText = null,
                state = normalTimePicker(),
                iconStyle = outlinedTimePickerIcon(),
                label = null,
                placeholder = null,
                shape = null,
                colors = null,
                dialogShape = null,
                dialogContainerColor = null,
                dialogTitle = null,
                dialogDismissOnBackPress = null,
                dialogDismissOnClickOutside = null,
                pickerColors = null,
                pickerLayoutType = null,
                is24Hour = null
            ),
            single { TimePicker(id = "t", confirmLabel = confirmLabelValue, cancelLabel = cancelLabelValue) }
        )
    }

    @Test
    fun triStateCheckboxPutsEveryParameterInItsField() {
        val stateValue = ToggleableStateSchema.INDETERMINATE
        val enabledValue = true
        val colorsValue = CheckboxColorsSchema(checkedCheckmarkColor = ColorSchema.Hex("#000355"))
        assertEquals(
            TriStateCheckboxTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                state = stateValue,
                enabled = enabledValue,
                colors = colorsValue
            ),
            single {
                TriStateCheckbox(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    state = stateValue,
                    enabled = enabledValue,
                    colors = colorsValue
                )
            }
        )
    }

    @Test
    fun triStateCheckboxWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            TriStateCheckboxTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                state = ToggleableStateSchema.OFF,
                enabled = null,
                colors = null
            ),
            single { TriStateCheckbox(id = "t") }
        )
    }
}
