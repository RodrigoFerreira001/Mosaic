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
import dev.catbit.mosaic.test.testCase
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
    fun checkboxPutsEveryParameterInItsField() = testCase {
        val checkedValue = given { true }
        val enabledValue = given { false }
        val colorsValue = given { CheckboxColorsSchema(checkedCheckmarkColor = ColorSchema.Hex("#0002A4")) }

        val result = whenever {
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
        }

        then {
            assertEquals(CheckboxTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    checked = checkedValue,
                    enabled = enabledValue,
                    colors = colorsValue
                ), result)
        }
    }

    @Test
    fun checkboxWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { Checkbox(id = "t") } }

        then {
            assertEquals(CheckboxTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    checked = false,
                    enabled = true,
                    colors = null
                ), result)
        }
    }

    @Test
    fun datePickerPutsEveryParameterInItsField() = testCase {
        val selectedDateValue = given { "selectedDate" }
        val enabledValue = given { false }
        val kindValue = given { DatePickerTileSchema.Kind.FILLED }
        val confirmLabelValue = given { "confirmLabel" }
        val cancelLabelValue = given { "cancelLabel" }
        val supportingTextValue = given { "supportingText" }
        val stateValue = given { DatePickerTileSchema.State.ERROR }
        val iconStyleValue = given { DatePickerTileSchema.Style.SHARP }
        val labelValue = given { "label" }
        val placeholderValue = given { "placeholder" }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(692, 692, 692, 692)) }
        val colorsValue = given { TextFieldColorsSchema(focusedTextColor = ColorSchema.Hex("#0002B5")) }
        val dialogShapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(694, 694, 694, 694)) }
        val dialogTonalElevationValue = given { ElevationSchema.Dp(695) }
        val dialogDismissOnBackPressValue = given { true }
        val dialogDismissOnClickOutsideValue = given { false }
        val pickerColorsValue = given { DatePickerColorsSchema(containerColor = ColorSchema.Hex("#0002BA")) }
        val pickerTitleValue = given { "pickerTitle" }
        val pickerHeadlineValue = given { "pickerHeadline" }
        val pickerShowModeToggleValue = given { true }
        val yearRangeValue = given { datePickerYearRange(1950, 2702) }

        val displayModeValue = whenever { DatePickerTileSchema.DisplayMode.INPUT }

        then {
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
    }

    @Test
    fun datePickerWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val confirmLabelValue = given { "confirmLabel" }
        val cancelLabelValue = given { "cancelLabel" }

        val result = whenever { single { DatePicker(id = "t", confirmLabel = confirmLabelValue, cancelLabel = cancelLabelValue) } }

        then {
            assertEquals(DatePickerTileSchema(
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
                ), result)
        }
    }

    @Test
    fun dateRangePickerPutsEveryParameterInItsField() = testCase {
        val startDateValue = given { "startDate" }
        val endDateValue = given { "endDate" }
        val displayModeValue = given { DateRangePickerTileSchema.DisplayMode.INPUT }
        val yearRangeValue = given { dateRangePickerYearRange(1960, 2712) }
        val colorsValue = given { DatePickerColorsSchema(containerColor = ColorSchema.Hex("#0002C9")) }
        val titleValue = given { "title" }
        val headlineValue = given { "headline" }

        val showModeToggleValue = whenever { false }

        then {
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
    }

    @Test
    fun dateRangePickerWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { DateRangePicker(id = "t") } }

        then {
            assertEquals(DateRangePickerTileSchema(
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
                ), result)
        }
    }

    @Test
    fun dropdownListPutsEveryParameterInItsField() = testCase {
        val optionsValue = given { persistentListOf(selectOption(id = "optA", label = "A"), selectOption(id = "optB", label = "B")) }
        val selectedOptionIdValue = given { "optB" }
        val enabledValue = given { false }
        val kindValue = given { DropdownListTileSchema.Kind.FILLED }
        val supportingTextValue = given { "supportingText" }
        val stateValue = given { DropdownListTileSchema.State.ERROR }
        val labelValue = given { "label" }
        val placeholderValue = given { "placeholder" }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(730, 730, 730, 730)) }
        val colorsValue = given { TextFieldColorsSchema(focusedTextColor = ColorSchema.Hex("#0002DB")) }
        val menuShapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(732, 732, 732, 732)) }
        val menuContainerColorValue = given { ColorSchema.Hex("#0002DD") }
        val menuTonalElevationValue = given { ElevationSchema.Dp(734) }
        val menuShadowElevationValue = given { ElevationSchema.Dp(735) }
        val menuBorderValue = given { BorderStrokeSchema(color = ColorSchema.Hex("#0002E0"), thickness = 736) }
        val menuMatchAnchorWidthValue = given { true }
        val itemColorsValue = given { MenuItemColorsSchema(textColor = ColorSchema.Hex("#0002E2")) }
        val itemContentPaddingValue = given { PaddingSchema(top = 739, end = 1739, bottom = 2739, start = 3739) }

        val result = whenever {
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
        }

        then {
            assertEquals(DropdownListTileSchema(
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
                ), result)
        }
    }

    @Test
    fun dropdownListWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val optionsValue = given { persistentListOf(selectOption(id = "optA", label = "A"), selectOption(id = "optB", label = "B")) }
        val selectedOptionIdValue = given { "optB" }

        val result = whenever { single { DropdownList(id = "t", options = optionsValue, selectedOptionId = selectedOptionIdValue) } }

        then {
            assertEquals(DropdownListTileSchema(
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
                ), result)
        }
    }

    @Test
    fun radioButtonPutsEveryParameterInItsField() = testCase {
        val selectedValue = given { true }
        val enabledValue = given { false }
        val groupIdValue = given { "groupId" }
        val colorsValue = given { RadioButtonColorsSchema(selectedColor = ColorSchema.Hex("#0002EC")) }

        val result = whenever {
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
        }

        then {
            assertEquals(RadioButtonTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    selected = selectedValue,
                    enabled = enabledValue,
                    groupId = groupIdValue,
                    colors = colorsValue
                ), result)
        }
    }

    @Test
    fun radioButtonWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val groupIdValue = given { "groupId" }

        val result = whenever { single { RadioButton(id = "t", groupId = groupIdValue) } }

        then {
            assertEquals(RadioButtonTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    selected = false,
                    enabled = true,
                    groupId = groupIdValue,
                    colors = null
                ), result)
        }
    }

    @Test
    fun rangeSliderPutsEveryParameterInItsField() = testCase {
        val valueValue = given { FloatRangeSchema(start = 754.25f, end = 754.75f) }
        val valueRangeValue = given { FloatRangeSchema(start = 755.25f, end = 755.75f) }
        val stepsValue = given { 756 }
        val enabledValue = given { false }
        val colorsValue = given { SliderColorsSchema(thumbColor = ColorSchema.Hex("#0002F6")) }

        val result = whenever {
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
        }

        then {
            assertEquals(RangeSliderTileSchema(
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
                ), result)
        }
    }

    @Test
    fun rangeSliderWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val valueValue = given { FloatRangeSchema(start = 754.25f, end = 754.75f) }
        val valueRangeValue = given { FloatRangeSchema(start = 755.25f, end = 755.75f) }

        val result = whenever { single { RangeSlider(id = "t", value = valueValue) } }

        then {
            assertEquals(RangeSliderTileSchema(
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
                ), result)
        }
    }

    @Test
    fun sliderPutsEveryParameterInItsField() = testCase {
        val valueValue = given { 764.5f }
        val valueRangeValue = given { FloatRangeSchema(start = 765.25f, end = 765.75f) }
        val stepsValue = given { 766 }
        val enabledValue = given { true }
        val colorsValue = given { SliderColorsSchema(thumbColor = ColorSchema.Hex("#000300")) }

        val result = whenever {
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
        }

        then {
            assertEquals(SliderTileSchema(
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
                ), result)
        }
    }

    @Test
    fun sliderWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { Slider(id = "t") } }

        then {
            assertEquals(SliderTileSchema(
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
                ), result)
        }
    }

    @Test
    fun switchPutsEveryParameterInItsField() = testCase {
        val checkedValue = given { true }
        val enabledValue = given { false }
        val colorsValue = given { SwitchColorsSchema(checkedThumbColor = ColorSchema.Hex("#000308")) }
        val thumbIconValue = given { IconSchema(name = "thumbIcon", color = null, size = 777, style = IconSchema.Style.SHARP) }

        val result = whenever {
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
        }

        then {
            assertEquals(SwitchTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    checked = checkedValue,
                    enabled = enabledValue,
                    colors = colorsValue,
                    thumbIcon = thumbIconValue
                ), result)
        }
    }

    @Test
    fun switchWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { Switch(id = "t") } }

        then {
            assertEquals(SwitchTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    checked = false,
                    enabled = true,
                    colors = null,
                    thumbIcon = null
                ), result)
        }
    }

    @Test
    fun textFieldPutsEveryParameterInItsField() = testCase {
        val valueValue = given { "value" }
        val enabledValue = given { false }
        val leadingIconValue = given { IconSchema(name = "leadingIcon", color = null, size = 785, style = IconSchema.Style.SHARP) }
        val clickableLeadingIconValue = given { true }
        val trailingIconValue = given { IconSchema(name = "trailingIcon", color = null, size = 787, style = IconSchema.Style.SHARP) }
        val clickableTrailingIconValue = given { false }
        val prefixTextValue = given { "prefixText" }
        val suffixTextValue = given { "suffixText" }
        val placeholderValue = given { "placeholder" }
        val labelValue = given { "label" }
        val supportingTextValue = given { "supportingText" }
        val minLinesValue = given { 794 }
        val maxLinesValue = given { 795 }
        val kindValue = given { TextFieldTileSchema.Kind.FILLED }
        val stateValue = given { TextFieldTileSchema.State.ERROR }

        val keyboardOptionsValue = given {
            keyboardOptions(
                autoCorrectEnabled = false,
                showKeyboardOnFocus = true,
                capitalization = keyboardCapitalizationWords(),
                keyboardType = keyboardTypeEmail(),
                imeAction = keyboardImeActionDone()
            )
        }

        val visualTransformationValue = given { keyboardVisualTransformationPassword() }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(800, 800, 800, 800)) }
        val colorsValue = given { TextFieldColorsSchema(focusedTextColor = ColorSchema.Hex("#000321")) }
        val readOnlyValue = given { false }
        val colorValue = given { ColorSchema.Hex("#000323") }
        val typographyValue = given { TypographySchema.LABEL_SMALL }
        val fontSizeValue = given { 805.5f }
        val fontStyleValue = given { FontStyleSchema.ITALIC }
        val fontWeightValue = given { FontWeightSchema.BLACK }
        val fontFamilyValue = given { FontFamilySchema.CURSIVE }
        val letterSpacingValue = given { 809.5f }
        val textDecorationValue = given { TextDecorationSchema.LINE_THROUGH }
        val textAlignValue = given { TextAlignSchema.END }

        val lineHeightValue = whenever { 812.5f }

        then {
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
    }

    @Test
    fun textFieldWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { TextField(id = "t") } }

        then {
            assertEquals(TextFieldTileSchema(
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
                ), result)
        }
    }

    @Test
    fun timeInputPutsEveryParameterInItsField() = testCase {
        val timeValue = given { "time" }
        val is24HourValue = given { true }
        val colorsValue = given { TimePickerColorsSchema(clockDialColor = ColorSchema.Hex("#000334")) }

        val result = whenever {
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
        }

        then {
            assertEquals(TimeInputTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    time = timeValue,
                    is24Hour = is24HourValue,
                    colors = colorsValue
                ), result)
        }
    }

    @Test
    fun timeInputWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { TimeInput(id = "t") } }

        then {
            assertEquals(TimeInputTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    time = null,
                    is24Hour = null,
                    colors = null
                ), result)
        }
    }

    @Test
    fun timePickerPutsEveryParameterInItsField() = testCase {
        val selectedTimeValue = given { "selectedTime" }
        val enabledValue = given { false }
        val kindValue = given { TimePickerTileSchema.Kind.FILLED }
        val confirmLabelValue = given { "confirmLabel" }
        val cancelLabelValue = given { "cancelLabel" }
        val supportingTextValue = given { "supportingText" }
        val stateValue = given { TimePickerTileSchema.State.ERROR }
        val iconStyleValue = given { TimePickerTileSchema.Style.SHARP }
        val labelValue = given { "label" }
        val placeholderValue = given { "placeholder" }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(836, 836, 836, 836)) }
        val colorsValue = given { TextFieldColorsSchema(focusedTextColor = ColorSchema.Hex("#000345")) }
        val dialogShapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(838, 838, 838, 838)) }
        val dialogContainerColorValue = given { ColorSchema.Hex("#000347") }
        val dialogTitleValue = given { "dialogTitle" }
        val dialogDismissOnBackPressValue = given { false }
        val dialogDismissOnClickOutsideValue = given { true }
        val pickerColorsValue = given { TimePickerColorsSchema(clockDialColor = ColorSchema.Hex("#00034B")) }
        val pickerLayoutTypeValue = given { TimePickerTileSchema.LayoutType.HORIZONTAL }
        val is24HourValue = given { false }

        val result = whenever {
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
        }

        then {
            assertEquals(TimePickerTileSchema(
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
                ), result)
        }
    }

    @Test
    fun timePickerWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val confirmLabelValue = given { "confirmLabel" }
        val cancelLabelValue = given { "cancelLabel" }

        val result = whenever { single { TimePicker(id = "t", confirmLabel = confirmLabelValue, cancelLabel = cancelLabelValue) } }

        then {
            assertEquals(TimePickerTileSchema(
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
                ), result)
        }
    }

    @Test
    fun triStateCheckboxPutsEveryParameterInItsField() = testCase {
        val stateValue = given { ToggleableStateSchema.INDETERMINATE }
        val enabledValue = given { true }
        val colorsValue = given { CheckboxColorsSchema(checkedCheckmarkColor = ColorSchema.Hex("#000355")) }

        val result = whenever {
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
        }

        then {
            assertEquals(TriStateCheckboxTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    state = stateValue,
                    enabled = enabledValue,
                    colors = colorsValue
                ), result)
        }
    }

    @Test
    fun triStateCheckboxWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { TriStateCheckbox(id = "t") } }

        then {
            assertEquals(TriStateCheckboxTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    state = ToggleableStateSchema.OFF,
                    enabled = null,
                    colors = null
                ), result)
        }
    }
}
