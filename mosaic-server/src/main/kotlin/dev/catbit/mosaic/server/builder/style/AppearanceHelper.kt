package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.IconButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.IconToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationDrawerItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemIconPositionSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SegmentedButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.InputChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationBarItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationRailItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadioButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SwitchColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatRangeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SliderColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextSelectionColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TimePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TopAppBarColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WideNavigationRailColorsSchema

/**
 * Top-level helpers that build the component appearance schemas: color overrides (`*Colors`) and
 * elevation overrides (`*Elevation`) that mirror the Material 3 types of the same name. Every parameter
 * is optional; a parameter left `null` keeps the Compose default of that component and variant, so only
 * what is set changes. Colors take any [ColorSchema] (`color(...)`), elevations take an [ElevationSchema]
 * (`elevation(...)`).
 */

/**
 * Builds a [PaddingSchema] for a component's own content padding (for example `Button.contentPadding`),
 * mirroring Compose's `PaddingValues`. Not the `padding(...)` of `style { }`, which sets the tile's outer padding.
 *
 * @param top Top padding in dp. Defaults to 0.
 * @param end End padding in dp. Defaults to 0.
 * @param bottom Bottom padding in dp. Defaults to 0.
 * @param start Start padding in dp. Defaults to 0.
 */
fun paddingValues(
    top: Int = 0,
    end: Int = 0,
    bottom: Int = 0,
    start: Int = 0
) = PaddingSchema(
    top = top,
    end = end,
    bottom = bottom,
    start = start
)

/** A [PaddingSchema] with [horizontal] dp on the start and end sides and [vertical] dp on the top and bottom. */
fun paddingValues(
    horizontal: Int,
    vertical: Int
) = PaddingSchema(
    top = vertical,
    end = horizontal,
    bottom = vertical,
    start = horizontal
)

/** A [PaddingSchema] with the same [all] dp on every side. */
fun paddingValues(
    all: Int
) = PaddingSchema(
    top = all,
    end = all,
    bottom = all,
    start = all
)

/**
 * Builds a [BorderStrokeSchema]: the border a component draws along its own shape, for the component
 * parameters that Compose types as `BorderStroke` (for example `Button.border`). Unlike `border(...)` inside
 * `style { }`, it has no radius, because its corners are the component's shape.
 *
 * @param color Border color, any [ColorSchema] (`color(...)`).
 * @param thickness Border width in dp; a negative value resolves as `0`.
 */
fun borderStroke(
    color: ColorSchema,
    thickness: Int
) = BorderStrokeSchema(
    color = color,
    thickness = thickness
)

/** An elevation of [value] dp; a negative value resolves as `0`. */
fun elevation(
    value: Int
) = ElevationSchema.Dp(value)

/** An elevation that is the Material 3 elevation [level]: level 0 is 0dp, 1 is 1dp, 2 is 3dp, 3 is 6dp, 4 is 8dp and 5 is 12dp. */
fun elevation(
    level: ElevationSchema.Level.Value
) = ElevationSchema.Level(level)

/** Material 3 elevation level 0. */
fun elevationLevel0() = ElevationSchema.Level.Value.LEVEL_0

/** Material 3 elevation level 1. */
fun elevationLevel1() = ElevationSchema.Level.Value.LEVEL_1

/** Material 3 elevation level 2. */
fun elevationLevel2() = ElevationSchema.Level.Value.LEVEL_2

/** Material 3 elevation level 3. */
fun elevationLevel3() = ElevationSchema.Level.Value.LEVEL_3

/** Material 3 elevation level 4. */
fun elevationLevel4() = ElevationSchema.Level.Value.LEVEL_4

/** Material 3 elevation level 5. */
fun elevationLevel5() = ElevationSchema.Level.Value.LEVEL_5

/** Builds a [ButtonColorsSchema] for Button variants (`ButtonColors`). A parameter left `null` keeps the Compose default. */
fun buttonColors(
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    disabledContainerColor: ColorSchema? = null,
    disabledContentColor: ColorSchema? = null
) = ButtonColorsSchema(
    containerColor = containerColor,
    contentColor = contentColor,
    disabledContainerColor = disabledContainerColor,
    disabledContentColor = disabledContentColor
)

/** Builds a [IconButtonColorsSchema] for icon buttons (`IconButtonColors`). A parameter left `null` keeps the Compose default. */
fun iconButtonColors(
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    disabledContainerColor: ColorSchema? = null,
    disabledContentColor: ColorSchema? = null
) = IconButtonColorsSchema(
    containerColor = containerColor,
    contentColor = contentColor,
    disabledContainerColor = disabledContainerColor,
    disabledContentColor = disabledContentColor
)

/** Builds a [ChipColorsSchema] for assist and suggestion chips (`ChipColors`). A parameter left `null` keeps the Compose default. */
fun chipColors(
    containerColor: ColorSchema? = null,
    labelColor: ColorSchema? = null,
    leadingIconContentColor: ColorSchema? = null,
    trailingIconContentColor: ColorSchema? = null,
    disabledContainerColor: ColorSchema? = null,
    disabledLabelColor: ColorSchema? = null,
    disabledLeadingIconContentColor: ColorSchema? = null,
    disabledTrailingIconContentColor: ColorSchema? = null
) = ChipColorsSchema(
    containerColor = containerColor,
    labelColor = labelColor,
    leadingIconContentColor = leadingIconContentColor,
    trailingIconContentColor = trailingIconContentColor,
    disabledContainerColor = disabledContainerColor,
    disabledLabelColor = disabledLabelColor,
    disabledLeadingIconContentColor = disabledLeadingIconContentColor,
    disabledTrailingIconContentColor = disabledTrailingIconContentColor
)

/** Builds a [FilterChipColorsSchema] for filter chips (`SelectableChipColors` through `filterChipColors`). A parameter left `null` keeps the Compose default. */
fun filterChipColors(
    containerColor: ColorSchema? = null,
    labelColor: ColorSchema? = null,
    iconColor: ColorSchema? = null,
    disabledContainerColor: ColorSchema? = null,
    disabledLabelColor: ColorSchema? = null,
    disabledLeadingIconColor: ColorSchema? = null,
    disabledTrailingIconColor: ColorSchema? = null,
    selectedContainerColor: ColorSchema? = null,
    disabledSelectedContainerColor: ColorSchema? = null,
    selectedLabelColor: ColorSchema? = null,
    selectedLeadingIconColor: ColorSchema? = null,
    selectedTrailingIconColor: ColorSchema? = null
) = FilterChipColorsSchema(
    containerColor = containerColor,
    labelColor = labelColor,
    iconColor = iconColor,
    disabledContainerColor = disabledContainerColor,
    disabledLabelColor = disabledLabelColor,
    disabledLeadingIconColor = disabledLeadingIconColor,
    disabledTrailingIconColor = disabledTrailingIconColor,
    selectedContainerColor = selectedContainerColor,
    disabledSelectedContainerColor = disabledSelectedContainerColor,
    selectedLabelColor = selectedLabelColor,
    selectedLeadingIconColor = selectedLeadingIconColor,
    selectedTrailingIconColor = selectedTrailingIconColor
)

/** Builds a [InputChipColorsSchema] for input chips (`SelectableChipColors` through `inputChipColors`). A parameter left `null` keeps the Compose default. */
fun inputChipColors(
    containerColor: ColorSchema? = null,
    labelColor: ColorSchema? = null,
    leadingIconColor: ColorSchema? = null,
    trailingIconColor: ColorSchema? = null,
    disabledContainerColor: ColorSchema? = null,
    disabledLabelColor: ColorSchema? = null,
    disabledLeadingIconColor: ColorSchema? = null,
    disabledTrailingIconColor: ColorSchema? = null,
    selectedContainerColor: ColorSchema? = null,
    disabledSelectedContainerColor: ColorSchema? = null,
    selectedLabelColor: ColorSchema? = null,
    selectedLeadingIconColor: ColorSchema? = null,
    selectedTrailingIconColor: ColorSchema? = null
) = InputChipColorsSchema(
    containerColor = containerColor,
    labelColor = labelColor,
    leadingIconColor = leadingIconColor,
    trailingIconColor = trailingIconColor,
    disabledContainerColor = disabledContainerColor,
    disabledLabelColor = disabledLabelColor,
    disabledLeadingIconColor = disabledLeadingIconColor,
    disabledTrailingIconColor = disabledTrailingIconColor,
    selectedContainerColor = selectedContainerColor,
    disabledSelectedContainerColor = disabledSelectedContainerColor,
    selectedLabelColor = selectedLabelColor,
    selectedLeadingIconColor = selectedLeadingIconColor,
    selectedTrailingIconColor = selectedTrailingIconColor
)

/** Builds a [CardColorsSchema] for cards (`CardColors`). A parameter left `null` keeps the Compose default. */
fun cardColors(
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    disabledContainerColor: ColorSchema? = null,
    disabledContentColor: ColorSchema? = null
) = CardColorsSchema(
    containerColor = containerColor,
    contentColor = contentColor,
    disabledContainerColor = disabledContainerColor,
    disabledContentColor = disabledContentColor
)

/**
 * Builds a [CheckboxColorsSchema] for checkboxes (`CheckboxColors`). A parameter left `null` keeps the Compose default.
 * Material draws the mark in [checkedCheckmarkColor] even while disabled, so [uncheckedCheckmarkColor] and
 * [disabledCheckmarkColor] paint nothing.
 */
fun checkboxColors(
    checkedCheckmarkColor: ColorSchema? = null,
    uncheckedCheckmarkColor: ColorSchema? = null,
    disabledCheckmarkColor: ColorSchema? = null,
    checkedBoxColor: ColorSchema? = null,
    uncheckedBoxColor: ColorSchema? = null,
    disabledCheckedBoxColor: ColorSchema? = null,
    disabledUncheckedBoxColor: ColorSchema? = null,
    disabledIndeterminateBoxColor: ColorSchema? = null,
    checkedBorderColor: ColorSchema? = null,
    uncheckedBorderColor: ColorSchema? = null,
    disabledBorderColor: ColorSchema? = null,
    disabledUncheckedBorderColor: ColorSchema? = null,
    disabledIndeterminateBorderColor: ColorSchema? = null
) = CheckboxColorsSchema(
    checkedCheckmarkColor = checkedCheckmarkColor,
    uncheckedCheckmarkColor = uncheckedCheckmarkColor,
    disabledCheckmarkColor = disabledCheckmarkColor,
    checkedBoxColor = checkedBoxColor,
    uncheckedBoxColor = uncheckedBoxColor,
    disabledCheckedBoxColor = disabledCheckedBoxColor,
    disabledUncheckedBoxColor = disabledUncheckedBoxColor,
    disabledIndeterminateBoxColor = disabledIndeterminateBoxColor,
    checkedBorderColor = checkedBorderColor,
    uncheckedBorderColor = uncheckedBorderColor,
    disabledBorderColor = disabledBorderColor,
    disabledUncheckedBorderColor = disabledUncheckedBorderColor,
    disabledIndeterminateBorderColor = disabledIndeterminateBorderColor
)

/** Builds a [SwitchColorsSchema] for switches (`SwitchColors`). A parameter left `null` keeps the Compose default. */
fun switchColors(
    checkedThumbColor: ColorSchema? = null,
    checkedTrackColor: ColorSchema? = null,
    checkedBorderColor: ColorSchema? = null,
    checkedIconColor: ColorSchema? = null,
    uncheckedThumbColor: ColorSchema? = null,
    uncheckedTrackColor: ColorSchema? = null,
    uncheckedBorderColor: ColorSchema? = null,
    uncheckedIconColor: ColorSchema? = null,
    disabledCheckedThumbColor: ColorSchema? = null,
    disabledCheckedTrackColor: ColorSchema? = null,
    disabledCheckedBorderColor: ColorSchema? = null,
    disabledCheckedIconColor: ColorSchema? = null,
    disabledUncheckedThumbColor: ColorSchema? = null,
    disabledUncheckedTrackColor: ColorSchema? = null,
    disabledUncheckedBorderColor: ColorSchema? = null,
    disabledUncheckedIconColor: ColorSchema? = null
) = SwitchColorsSchema(
    checkedThumbColor = checkedThumbColor,
    checkedTrackColor = checkedTrackColor,
    checkedBorderColor = checkedBorderColor,
    checkedIconColor = checkedIconColor,
    uncheckedThumbColor = uncheckedThumbColor,
    uncheckedTrackColor = uncheckedTrackColor,
    uncheckedBorderColor = uncheckedBorderColor,
    uncheckedIconColor = uncheckedIconColor,
    disabledCheckedThumbColor = disabledCheckedThumbColor,
    disabledCheckedTrackColor = disabledCheckedTrackColor,
    disabledCheckedBorderColor = disabledCheckedBorderColor,
    disabledCheckedIconColor = disabledCheckedIconColor,
    disabledUncheckedThumbColor = disabledUncheckedThumbColor,
    disabledUncheckedTrackColor = disabledUncheckedTrackColor,
    disabledUncheckedBorderColor = disabledUncheckedBorderColor,
    disabledUncheckedIconColor = disabledUncheckedIconColor
)

/** Builds a [RadioButtonColorsSchema] for radio buttons (`RadioButtonColors`). A parameter left `null` keeps the Compose default. */
fun radioButtonColors(
    selectedColor: ColorSchema? = null,
    unselectedColor: ColorSchema? = null,
    disabledSelectedColor: ColorSchema? = null,
    disabledUnselectedColor: ColorSchema? = null
) = RadioButtonColorsSchema(
    selectedColor = selectedColor,
    unselectedColor = unselectedColor,
    disabledSelectedColor = disabledSelectedColor,
    disabledUnselectedColor = disabledUnselectedColor
)

/** Builds a [TextFieldColorsSchema] for text fields (`TextFieldColors`; the `*IndicatorColor` values paint the border of the outlined kind). A parameter left `null` keeps the Compose default. */
fun textFieldColors(
    focusedTextColor: ColorSchema? = null,
    unfocusedTextColor: ColorSchema? = null,
    disabledTextColor: ColorSchema? = null,
    errorTextColor: ColorSchema? = null,
    focusedContainerColor: ColorSchema? = null,
    unfocusedContainerColor: ColorSchema? = null,
    disabledContainerColor: ColorSchema? = null,
    errorContainerColor: ColorSchema? = null,
    cursorColor: ColorSchema? = null,
    errorCursorColor: ColorSchema? = null,
    selectionColors: TextSelectionColorsSchema? = null,
    focusedIndicatorColor: ColorSchema? = null,
    unfocusedIndicatorColor: ColorSchema? = null,
    disabledIndicatorColor: ColorSchema? = null,
    errorIndicatorColor: ColorSchema? = null,
    focusedLeadingIconColor: ColorSchema? = null,
    unfocusedLeadingIconColor: ColorSchema? = null,
    disabledLeadingIconColor: ColorSchema? = null,
    errorLeadingIconColor: ColorSchema? = null,
    focusedTrailingIconColor: ColorSchema? = null,
    unfocusedTrailingIconColor: ColorSchema? = null,
    disabledTrailingIconColor: ColorSchema? = null,
    errorTrailingIconColor: ColorSchema? = null,
    focusedLabelColor: ColorSchema? = null,
    unfocusedLabelColor: ColorSchema? = null,
    disabledLabelColor: ColorSchema? = null,
    errorLabelColor: ColorSchema? = null,
    focusedPlaceholderColor: ColorSchema? = null,
    unfocusedPlaceholderColor: ColorSchema? = null,
    disabledPlaceholderColor: ColorSchema? = null,
    errorPlaceholderColor: ColorSchema? = null,
    focusedSupportingTextColor: ColorSchema? = null,
    unfocusedSupportingTextColor: ColorSchema? = null,
    disabledSupportingTextColor: ColorSchema? = null,
    errorSupportingTextColor: ColorSchema? = null,
    focusedPrefixColor: ColorSchema? = null,
    unfocusedPrefixColor: ColorSchema? = null,
    disabledPrefixColor: ColorSchema? = null,
    errorPrefixColor: ColorSchema? = null,
    focusedSuffixColor: ColorSchema? = null,
    unfocusedSuffixColor: ColorSchema? = null,
    disabledSuffixColor: ColorSchema? = null,
    errorSuffixColor: ColorSchema? = null
) = TextFieldColorsSchema(
    focusedTextColor = focusedTextColor,
    unfocusedTextColor = unfocusedTextColor,
    disabledTextColor = disabledTextColor,
    errorTextColor = errorTextColor,
    focusedContainerColor = focusedContainerColor,
    unfocusedContainerColor = unfocusedContainerColor,
    disabledContainerColor = disabledContainerColor,
    errorContainerColor = errorContainerColor,
    cursorColor = cursorColor,
    errorCursorColor = errorCursorColor,
    selectionColors = selectionColors,
    focusedIndicatorColor = focusedIndicatorColor,
    unfocusedIndicatorColor = unfocusedIndicatorColor,
    disabledIndicatorColor = disabledIndicatorColor,
    errorIndicatorColor = errorIndicatorColor,
    focusedLeadingIconColor = focusedLeadingIconColor,
    unfocusedLeadingIconColor = unfocusedLeadingIconColor,
    disabledLeadingIconColor = disabledLeadingIconColor,
    errorLeadingIconColor = errorLeadingIconColor,
    focusedTrailingIconColor = focusedTrailingIconColor,
    unfocusedTrailingIconColor = unfocusedTrailingIconColor,
    disabledTrailingIconColor = disabledTrailingIconColor,
    errorTrailingIconColor = errorTrailingIconColor,
    focusedLabelColor = focusedLabelColor,
    unfocusedLabelColor = unfocusedLabelColor,
    disabledLabelColor = disabledLabelColor,
    errorLabelColor = errorLabelColor,
    focusedPlaceholderColor = focusedPlaceholderColor,
    unfocusedPlaceholderColor = unfocusedPlaceholderColor,
    disabledPlaceholderColor = disabledPlaceholderColor,
    errorPlaceholderColor = errorPlaceholderColor,
    focusedSupportingTextColor = focusedSupportingTextColor,
    unfocusedSupportingTextColor = unfocusedSupportingTextColor,
    disabledSupportingTextColor = disabledSupportingTextColor,
    errorSupportingTextColor = errorSupportingTextColor,
    focusedPrefixColor = focusedPrefixColor,
    unfocusedPrefixColor = unfocusedPrefixColor,
    disabledPrefixColor = disabledPrefixColor,
    errorPrefixColor = errorPrefixColor,
    focusedSuffixColor = focusedSuffixColor,
    unfocusedSuffixColor = unfocusedSuffixColor,
    disabledSuffixColor = disabledSuffixColor,
    errorSuffixColor = errorSuffixColor
)

/** Builds a [DatePickerColorsSchema] for date pickers (`DatePickerColors`). A parameter left `null` keeps the Compose default. */
fun datePickerColors(
    containerColor: ColorSchema? = null,
    titleContentColor: ColorSchema? = null,
    headlineContentColor: ColorSchema? = null,
    weekdayContentColor: ColorSchema? = null,
    subheadContentColor: ColorSchema? = null,
    navigationContentColor: ColorSchema? = null,
    yearContentColor: ColorSchema? = null,
    disabledYearContentColor: ColorSchema? = null,
    currentYearContentColor: ColorSchema? = null,
    selectedYearContentColor: ColorSchema? = null,
    disabledSelectedYearContentColor: ColorSchema? = null,
    selectedYearContainerColor: ColorSchema? = null,
    disabledSelectedYearContainerColor: ColorSchema? = null,
    dayContentColor: ColorSchema? = null,
    disabledDayContentColor: ColorSchema? = null,
    selectedDayContentColor: ColorSchema? = null,
    disabledSelectedDayContentColor: ColorSchema? = null,
    selectedDayContainerColor: ColorSchema? = null,
    disabledSelectedDayContainerColor: ColorSchema? = null,
    todayContentColor: ColorSchema? = null,
    todayDateBorderColor: ColorSchema? = null,
    dayInSelectionRangeContentColor: ColorSchema? = null,
    dayInSelectionRangeContainerColor: ColorSchema? = null,
    dividerColor: ColorSchema? = null,
    dateTextFieldColors: TextFieldColorsSchema? = null
) = DatePickerColorsSchema(
    containerColor = containerColor,
    titleContentColor = titleContentColor,
    headlineContentColor = headlineContentColor,
    weekdayContentColor = weekdayContentColor,
    subheadContentColor = subheadContentColor,
    navigationContentColor = navigationContentColor,
    yearContentColor = yearContentColor,
    disabledYearContentColor = disabledYearContentColor,
    currentYearContentColor = currentYearContentColor,
    selectedYearContentColor = selectedYearContentColor,
    disabledSelectedYearContentColor = disabledSelectedYearContentColor,
    selectedYearContainerColor = selectedYearContainerColor,
    disabledSelectedYearContainerColor = disabledSelectedYearContainerColor,
    dayContentColor = dayContentColor,
    disabledDayContentColor = disabledDayContentColor,
    selectedDayContentColor = selectedDayContentColor,
    disabledSelectedDayContentColor = disabledSelectedDayContentColor,
    selectedDayContainerColor = selectedDayContainerColor,
    disabledSelectedDayContainerColor = disabledSelectedDayContainerColor,
    todayContentColor = todayContentColor,
    todayDateBorderColor = todayDateBorderColor,
    dayInSelectionRangeContentColor = dayInSelectionRangeContentColor,
    dayInSelectionRangeContainerColor = dayInSelectionRangeContainerColor,
    dividerColor = dividerColor,
    dateTextFieldColors = dateTextFieldColors
)

/** Builds a [TimePickerColorsSchema] for time pickers (`TimePickerColors`). A parameter left `null` keeps the Compose default. */
fun timePickerColors(
    clockDialColor: ColorSchema? = null,
    clockDialSelectedContentColor: ColorSchema? = null,
    clockDialUnselectedContentColor: ColorSchema? = null,
    selectorColor: ColorSchema? = null,
    containerColor: ColorSchema? = null,
    periodSelectorBorderColor: ColorSchema? = null,
    periodSelectorSelectedContainerColor: ColorSchema? = null,
    periodSelectorUnselectedContainerColor: ColorSchema? = null,
    periodSelectorSelectedContentColor: ColorSchema? = null,
    periodSelectorUnselectedContentColor: ColorSchema? = null,
    timeSelectorSelectedContainerColor: ColorSchema? = null,
    timeSelectorUnselectedContainerColor: ColorSchema? = null,
    timeSelectorSelectedContentColor: ColorSchema? = null,
    timeSelectorUnselectedContentColor: ColorSchema? = null
) = TimePickerColorsSchema(
    clockDialColor = clockDialColor,
    clockDialSelectedContentColor = clockDialSelectedContentColor,
    clockDialUnselectedContentColor = clockDialUnselectedContentColor,
    selectorColor = selectorColor,
    containerColor = containerColor,
    periodSelectorBorderColor = periodSelectorBorderColor,
    periodSelectorSelectedContainerColor = periodSelectorSelectedContainerColor,
    periodSelectorUnselectedContainerColor = periodSelectorUnselectedContainerColor,
    periodSelectorSelectedContentColor = periodSelectorSelectedContentColor,
    periodSelectorUnselectedContentColor = periodSelectorUnselectedContentColor,
    timeSelectorSelectedContainerColor = timeSelectorSelectedContainerColor,
    timeSelectorUnselectedContainerColor = timeSelectorUnselectedContainerColor,
    timeSelectorSelectedContentColor = timeSelectorSelectedContentColor,
    timeSelectorUnselectedContentColor = timeSelectorUnselectedContentColor
)

/** Builds a [MenuItemColorsSchema] for menu items (`MenuItemColors`). A parameter left `null` keeps the Compose default. */
fun menuItemColors(
    textColor: ColorSchema? = null,
    leadingIconColor: ColorSchema? = null,
    trailingIconColor: ColorSchema? = null,
    disabledTextColor: ColorSchema? = null,
    disabledLeadingIconColor: ColorSchema? = null,
    disabledTrailingIconColor: ColorSchema? = null
) = MenuItemColorsSchema(
    textColor = textColor,
    leadingIconColor = leadingIconColor,
    trailingIconColor = trailingIconColor,
    disabledTextColor = disabledTextColor,
    disabledLeadingIconColor = disabledLeadingIconColor,
    disabledTrailingIconColor = disabledTrailingIconColor
)

/** Builds a [NavigationBarItemColorsSchema] for navigation bar items (`NavigationBarItemColors`). A parameter left `null` keeps the Compose default. */
fun navigationBarItemColors(
    selectedIconColor: ColorSchema? = null,
    selectedTextColor: ColorSchema? = null,
    indicatorColor: ColorSchema? = null,
    unselectedIconColor: ColorSchema? = null,
    unselectedTextColor: ColorSchema? = null,
    disabledIconColor: ColorSchema? = null,
    disabledTextColor: ColorSchema? = null
) = NavigationBarItemColorsSchema(
    selectedIconColor = selectedIconColor,
    selectedTextColor = selectedTextColor,
    indicatorColor = indicatorColor,
    unselectedIconColor = unselectedIconColor,
    unselectedTextColor = unselectedTextColor,
    disabledIconColor = disabledIconColor,
    disabledTextColor = disabledTextColor
)

/** Builds a [NavigationRailItemColorsSchema] for navigation rail items (`NavigationRailItemColors`). A parameter left `null` keeps the Compose default. */
fun navigationRailItemColors(
    selectedIconColor: ColorSchema? = null,
    selectedTextColor: ColorSchema? = null,
    indicatorColor: ColorSchema? = null,
    unselectedIconColor: ColorSchema? = null,
    unselectedTextColor: ColorSchema? = null,
    disabledIconColor: ColorSchema? = null,
    disabledTextColor: ColorSchema? = null
) = NavigationRailItemColorsSchema(
    selectedIconColor = selectedIconColor,
    selectedTextColor = selectedTextColor,
    indicatorColor = indicatorColor,
    unselectedIconColor = unselectedIconColor,
    unselectedTextColor = unselectedTextColor,
    disabledIconColor = disabledIconColor,
    disabledTextColor = disabledTextColor
)

/** Builds a [WideNavigationRailColorsSchema] for the wide navigation rail (`WideNavigationRailColors`). A parameter left `null` keeps the Compose default. */
fun wideNavigationRailColors(
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    modalContainerColor: ColorSchema? = null,
    modalScrimColor: ColorSchema? = null,
    modalContentColor: ColorSchema? = null
) = WideNavigationRailColorsSchema(
    containerColor = containerColor,
    contentColor = contentColor,
    modalContainerColor = modalContainerColor,
    modalScrimColor = modalScrimColor,
    modalContentColor = modalContentColor
)

/** Builds a [TopAppBarColorsSchema] for top app bars (`TopAppBarColors`). A parameter left `null` keeps the Compose default. */
fun topAppBarColors(
    containerColor: ColorSchema? = null,
    scrolledContainerColor: ColorSchema? = null,
    navigationIconContentColor: ColorSchema? = null,
    titleContentColor: ColorSchema? = null,
    actionIconContentColor: ColorSchema? = null,
    subtitleContentColor: ColorSchema? = null
) = TopAppBarColorsSchema(
    containerColor = containerColor,
    scrolledContainerColor = scrolledContainerColor,
    navigationIconContentColor = navigationIconContentColor,
    titleContentColor = titleContentColor,
    actionIconContentColor = actionIconContentColor,
    subtitleContentColor = subtitleContentColor
)

/** Builds a [TextSelectionColorsSchema] for the cursor handles and text selection highlight of a text field (`TextSelectionColors`). A parameter left `null` keeps the Compose default. */
fun textSelectionColors(
    handleColor: ColorSchema? = null,
    backgroundColor: ColorSchema? = null
) = TextSelectionColorsSchema(
    handleColor = handleColor,
    backgroundColor = backgroundColor
)

/** Builds a [ButtonElevationSchema] for Button variants (`ButtonElevation`). A parameter left `null` keeps the Compose default. */
fun buttonElevation(
    defaultElevation: ElevationSchema? = null,
    pressedElevation: ElevationSchema? = null,
    focusedElevation: ElevationSchema? = null,
    hoveredElevation: ElevationSchema? = null,
    disabledElevation: ElevationSchema? = null
) = ButtonElevationSchema(
    defaultElevation = defaultElevation,
    pressedElevation = pressedElevation,
    focusedElevation = focusedElevation,
    hoveredElevation = hoveredElevation,
    disabledElevation = disabledElevation
)

/** Builds a [ChipElevationSchema] for assist and suggestion chips (`ChipElevation`). A parameter left `null` keeps the Compose default. [draggedElevation] has no visible effect: nothing puts a chip in that state. */
fun chipElevation(
    elevation: ElevationSchema? = null,
    pressedElevation: ElevationSchema? = null,
    focusedElevation: ElevationSchema? = null,
    hoveredElevation: ElevationSchema? = null,
    draggedElevation: ElevationSchema? = null,
    disabledElevation: ElevationSchema? = null
) = ChipElevationSchema(
    elevation = elevation,
    pressedElevation = pressedElevation,
    focusedElevation = focusedElevation,
    hoveredElevation = hoveredElevation,
    draggedElevation = draggedElevation,
    disabledElevation = disabledElevation
)

/** Builds a [SelectableChipElevationSchema] for filter and input chips (`SelectableChipElevation`). A parameter left `null` keeps the Compose default. [draggedElevation] has no visible effect: nothing puts a chip in that state. */
fun selectableChipElevation(
    elevation: ElevationSchema? = null,
    pressedElevation: ElevationSchema? = null,
    focusedElevation: ElevationSchema? = null,
    hoveredElevation: ElevationSchema? = null,
    draggedElevation: ElevationSchema? = null,
    disabledElevation: ElevationSchema? = null
) = SelectableChipElevationSchema(
    elevation = elevation,
    pressedElevation = pressedElevation,
    focusedElevation = focusedElevation,
    hoveredElevation = hoveredElevation,
    draggedElevation = draggedElevation,
    disabledElevation = disabledElevation
)

/** Builds a [CardElevationSchema] for cards (`CardElevation`). A parameter left `null` keeps the Compose default. */
fun cardElevation(
    defaultElevation: ElevationSchema? = null,
    pressedElevation: ElevationSchema? = null,
    focusedElevation: ElevationSchema? = null,
    hoveredElevation: ElevationSchema? = null,
    draggedElevation: ElevationSchema? = null,
    disabledElevation: ElevationSchema? = null
) = CardElevationSchema(
    defaultElevation = defaultElevation,
    pressedElevation = pressedElevation,
    focusedElevation = focusedElevation,
    hoveredElevation = hoveredElevation,
    draggedElevation = draggedElevation,
    disabledElevation = disabledElevation
)

/** Builds a [FloatingActionButtonElevationSchema] for floating action buttons (`FloatingActionButtonElevation`). A parameter left `null` keeps the Compose default. */
fun floatingActionButtonElevation(
    defaultElevation: ElevationSchema? = null,
    pressedElevation: ElevationSchema? = null,
    focusedElevation: ElevationSchema? = null,
    hoveredElevation: ElevationSchema? = null
) = FloatingActionButtonElevationSchema(
    defaultElevation = defaultElevation,
    pressedElevation = pressedElevation,
    focusedElevation = focusedElevation,
    hoveredElevation = hoveredElevation
)

/** Builds a [ListItemColorsSchema] for list items (`ListItemColors`), grouped by state: default, `disabled`, `selected` and `dragged`. A parameter left `null` keeps the Compose default. */
fun listItemColors(
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    leadingContentColor: ColorSchema? = null,
    trailingContentColor: ColorSchema? = null,
    overlineContentColor: ColorSchema? = null,
    supportingContentColor: ColorSchema? = null,
    disabledContainerColor: ColorSchema? = null,
    disabledContentColor: ColorSchema? = null,
    disabledLeadingContentColor: ColorSchema? = null,
    disabledTrailingContentColor: ColorSchema? = null,
    disabledOverlineContentColor: ColorSchema? = null,
    disabledSupportingContentColor: ColorSchema? = null,
    selectedContainerColor: ColorSchema? = null,
    selectedContentColor: ColorSchema? = null,
    selectedLeadingContentColor: ColorSchema? = null,
    selectedTrailingContentColor: ColorSchema? = null,
    selectedOverlineContentColor: ColorSchema? = null,
    selectedSupportingContentColor: ColorSchema? = null,
    draggedContainerColor: ColorSchema? = null,
    draggedContentColor: ColorSchema? = null,
    draggedLeadingContentColor: ColorSchema? = null,
    draggedTrailingContentColor: ColorSchema? = null,
    draggedOverlineContentColor: ColorSchema? = null,
    draggedSupportingContentColor: ColorSchema? = null
) = ListItemColorsSchema(
    containerColor = containerColor,
    contentColor = contentColor,
    leadingContentColor = leadingContentColor,
    trailingContentColor = trailingContentColor,
    overlineContentColor = overlineContentColor,
    supportingContentColor = supportingContentColor,
    disabledContainerColor = disabledContainerColor,
    disabledContentColor = disabledContentColor,
    disabledLeadingContentColor = disabledLeadingContentColor,
    disabledTrailingContentColor = disabledTrailingContentColor,
    disabledOverlineContentColor = disabledOverlineContentColor,
    disabledSupportingContentColor = disabledSupportingContentColor,
    selectedContainerColor = selectedContainerColor,
    selectedContentColor = selectedContentColor,
    selectedLeadingContentColor = selectedLeadingContentColor,
    selectedTrailingContentColor = selectedTrailingContentColor,
    selectedOverlineContentColor = selectedOverlineContentColor,
    selectedSupportingContentColor = selectedSupportingContentColor,
    draggedContainerColor = draggedContainerColor,
    draggedContentColor = draggedContentColor,
    draggedLeadingContentColor = draggedLeadingContentColor,
    draggedTrailingContentColor = draggedTrailingContentColor,
    draggedOverlineContentColor = draggedOverlineContentColor,
    draggedSupportingContentColor = draggedSupportingContentColor
)

/** Builds a [ListItemShapesSchema] for the interactive list items (`ListItemShapes`). A parameter left `null` keeps the Compose default. */
fun listItemShapes(
    shape: ShapeSchema? = null,
    selectedShape: ShapeSchema? = null,
    pressedShape: ShapeSchema? = null,
    focusedShape: ShapeSchema? = null,
    hoveredShape: ShapeSchema? = null,
    draggedShape: ShapeSchema? = null
) = ListItemShapesSchema(
    shape = shape,
    selectedShape = selectedShape,
    pressedShape = pressedShape,
    focusedShape = focusedShape,
    hoveredShape = hoveredShape,
    draggedShape = draggedShape
)

/** Builds a [ListItemElevationSchema] for the interactive list items (`ListItemElevation`). A parameter left `null` keeps the Compose default. */
fun listItemElevation(
    elevation: ElevationSchema? = null,
    draggedElevation: ElevationSchema? = null
) = ListItemElevationSchema(
    elevation = elevation,
    draggedElevation = draggedElevation
)

/** Builds a [SliderColorsSchema] for `Slider` and `RangeSlider` (`SliderColors`). A parameter left `null` keeps the Compose default. */
fun sliderColors(
    thumbColor: ColorSchema? = null,
    activeTrackColor: ColorSchema? = null,
    activeTickColor: ColorSchema? = null,
    inactiveTrackColor: ColorSchema? = null,
    inactiveTickColor: ColorSchema? = null,
    disabledThumbColor: ColorSchema? = null,
    disabledActiveTrackColor: ColorSchema? = null,
    disabledActiveTickColor: ColorSchema? = null,
    disabledInactiveTrackColor: ColorSchema? = null,
    disabledInactiveTickColor: ColorSchema? = null
) = SliderColorsSchema(
    thumbColor = thumbColor,
    activeTrackColor = activeTrackColor,
    activeTickColor = activeTickColor,
    inactiveTrackColor = inactiveTrackColor,
    inactiveTickColor = inactiveTickColor,
    disabledThumbColor = disabledThumbColor,
    disabledActiveTrackColor = disabledActiveTrackColor,
    disabledActiveTickColor = disabledActiveTickColor,
    disabledInactiveTrackColor = disabledInactiveTrackColor,
    disabledInactiveTickColor = disabledInactiveTickColor
)

/** Builds a [FloatRangeSchema], the interval from [start] to [end], for a slider's `valueRange` or a `RangeSlider`'s `value`. */
fun floatRange(start: Float, end: Float) = FloatRangeSchema(start = start, end = end)

/** The on state of a `TriStateCheckbox`: a check mark. */
fun toggleableOn() = ToggleableStateSchema.ON

/** The off state of a `TriStateCheckbox`: an empty box. */
fun toggleableOff() = ToggleableStateSchema.OFF

/** The indeterminate state of a `TriStateCheckbox`: a dash, for a parent whose children are partly checked. */
fun toggleableIndeterminate() = ToggleableStateSchema.INDETERMINATE

/** Builds an [IconToggleButtonColorsSchema] for `IconToggleButton` (`IconToggleButtonColors`). A parameter left `null` keeps the Compose default. */
fun iconToggleButtonColors(
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    disabledContainerColor: ColorSchema? = null,
    disabledContentColor: ColorSchema? = null,
    checkedContainerColor: ColorSchema? = null,
    checkedContentColor: ColorSchema? = null
) = IconToggleButtonColorsSchema(
    containerColor = containerColor,
    contentColor = contentColor,
    disabledContainerColor = disabledContainerColor,
    disabledContentColor = disabledContentColor,
    checkedContainerColor = checkedContainerColor,
    checkedContentColor = checkedContentColor
)

/** Builds a [ToggleButtonColorsSchema] for `ToggleButton` (`ToggleButtonColors`). A parameter left `null` keeps the Compose default. */
fun toggleButtonColors(
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    disabledContainerColor: ColorSchema? = null,
    disabledContentColor: ColorSchema? = null,
    checkedContainerColor: ColorSchema? = null,
    checkedContentColor: ColorSchema? = null
) = ToggleButtonColorsSchema(
    containerColor = containerColor,
    contentColor = contentColor,
    disabledContainerColor = disabledContainerColor,
    disabledContentColor = disabledContentColor,
    checkedContainerColor = checkedContainerColor,
    checkedContentColor = checkedContentColor
)

/** Builds a [ToggleButtonShapesSchema] for `ToggleButton` (`ToggleButtonShapes`). A parameter left `null` keeps the Compose default. */
fun toggleButtonShapes(
    shape: ShapeSchema? = null,
    pressedShape: ShapeSchema? = null,
    checkedShape: ShapeSchema? = null
) = ToggleButtonShapesSchema(
    shape = shape,
    pressedShape = pressedShape,
    checkedShape = checkedShape
)

/** Builds a [SegmentedButtonColorsSchema] for the segments of the segmented button rows (`SegmentedButtonColors`). "Active" is the selected or checked segment. A parameter left `null` keeps the Compose default. */
fun segmentedButtonColors(
    activeContainerColor: ColorSchema? = null,
    activeContentColor: ColorSchema? = null,
    activeBorderColor: ColorSchema? = null,
    inactiveContainerColor: ColorSchema? = null,
    inactiveContentColor: ColorSchema? = null,
    inactiveBorderColor: ColorSchema? = null,
    disabledActiveContainerColor: ColorSchema? = null,
    disabledActiveContentColor: ColorSchema? = null,
    disabledActiveBorderColor: ColorSchema? = null,
    disabledInactiveContainerColor: ColorSchema? = null,
    disabledInactiveContentColor: ColorSchema? = null,
    disabledInactiveBorderColor: ColorSchema? = null
) = SegmentedButtonColorsSchema(
    activeContainerColor = activeContainerColor,
    activeContentColor = activeContentColor,
    activeBorderColor = activeBorderColor,
    inactiveContainerColor = inactiveContainerColor,
    inactiveContentColor = inactiveContentColor,
    inactiveBorderColor = inactiveBorderColor,
    disabledActiveContainerColor = disabledActiveContainerColor,
    disabledActiveContentColor = disabledActiveContentColor,
    disabledActiveBorderColor = disabledActiveBorderColor,
    disabledInactiveContainerColor = disabledInactiveContainerColor,
    disabledInactiveContentColor = disabledInactiveContentColor,
    disabledInactiveBorderColor = disabledInactiveBorderColor
)

/** Builds a [NavigationDrawerItemColorsSchema] for `NavigationDrawerItem` (`NavigationDrawerItemColors`). A parameter left `null` keeps the Compose default. */
fun navigationDrawerItemColors(
    selectedContainerColor: ColorSchema? = null,
    unselectedContainerColor: ColorSchema? = null,
    selectedIconColor: ColorSchema? = null,
    unselectedIconColor: ColorSchema? = null,
    selectedTextColor: ColorSchema? = null,
    unselectedTextColor: ColorSchema? = null,
    selectedBadgeColor: ColorSchema? = null,
    unselectedBadgeColor: ColorSchema? = null
) = NavigationDrawerItemColorsSchema(
    selectedContainerColor = selectedContainerColor,
    unselectedContainerColor = unselectedContainerColor,
    selectedIconColor = selectedIconColor,
    unselectedIconColor = unselectedIconColor,
    selectedTextColor = selectedTextColor,
    unselectedTextColor = unselectedTextColor,
    selectedBadgeColor = selectedBadgeColor,
    unselectedBadgeColor = unselectedBadgeColor
)

/** Builds a [NavigationItemColorsSchema] for the items of `ShortNavigationBar` and `WideNavigationRail` (`NavigationItemColors`). A parameter left `null` keeps the Compose default. */
fun navigationItemColors(
    selectedIconColor: ColorSchema? = null,
    selectedTextColor: ColorSchema? = null,
    selectedIndicatorColor: ColorSchema? = null,
    unselectedIconColor: ColorSchema? = null,
    unselectedTextColor: ColorSchema? = null,
    disabledIconColor: ColorSchema? = null,
    disabledTextColor: ColorSchema? = null
) = NavigationItemColorsSchema(
    selectedIconColor = selectedIconColor,
    selectedTextColor = selectedTextColor,
    selectedIndicatorColor = selectedIndicatorColor,
    unselectedIconColor = unselectedIconColor,
    unselectedTextColor = unselectedTextColor,
    disabledIconColor = disabledIconColor,
    disabledTextColor = disabledTextColor
)

fun navigationItemIconPositionTop() = NavigationItemIconPositionSchema.TOP

fun navigationItemIconPositionStart() = NavigationItemIconPositionSchema.START
