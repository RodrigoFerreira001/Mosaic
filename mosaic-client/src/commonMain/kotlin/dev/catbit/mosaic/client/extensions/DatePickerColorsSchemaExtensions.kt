package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.DatePickerColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema

/**
 * Applies this [DatePickerColorsSchema] over [base], the DatePickerColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerColorsSchema?.resolve(base: DatePickerColors): DatePickerColors = this?.let { schema ->
    base.copy(
        containerColor = schema.containerColor.toComposeColorOrUnspecified(),
        titleContentColor = schema.titleContentColor.toComposeColorOrUnspecified(),
        headlineContentColor = schema.headlineContentColor.toComposeColorOrUnspecified(),
        weekdayContentColor = schema.weekdayContentColor.toComposeColorOrUnspecified(),
        subheadContentColor = schema.subheadContentColor.toComposeColorOrUnspecified(),
        navigationContentColor = schema.navigationContentColor.toComposeColorOrUnspecified(),
        yearContentColor = schema.yearContentColor.toComposeColorOrUnspecified(),
        disabledYearContentColor = schema.disabledYearContentColor.toComposeColorOrUnspecified(),
        currentYearContentColor = schema.currentYearContentColor.toComposeColorOrUnspecified(),
        selectedYearContentColor = schema.selectedYearContentColor.toComposeColorOrUnspecified(),
        disabledSelectedYearContentColor = schema.disabledSelectedYearContentColor.toComposeColorOrUnspecified(),
        selectedYearContainerColor = schema.selectedYearContainerColor.toComposeColorOrUnspecified(),
        disabledSelectedYearContainerColor = schema.disabledSelectedYearContainerColor.toComposeColorOrUnspecified(),
        dayContentColor = schema.dayContentColor.toComposeColorOrUnspecified(),
        disabledDayContentColor = schema.disabledDayContentColor.toComposeColorOrUnspecified(),
        selectedDayContentColor = schema.selectedDayContentColor.toComposeColorOrUnspecified(),
        disabledSelectedDayContentColor = schema.disabledSelectedDayContentColor.toComposeColorOrUnspecified(),
        selectedDayContainerColor = schema.selectedDayContainerColor.toComposeColorOrUnspecified(),
        disabledSelectedDayContainerColor = schema.disabledSelectedDayContainerColor.toComposeColorOrUnspecified(),
        todayContentColor = schema.todayContentColor.toComposeColorOrUnspecified(),
        todayDateBorderColor = schema.todayDateBorderColor.toComposeColorOrUnspecified(),
        dayInSelectionRangeContentColor = schema.dayInSelectionRangeContentColor.toComposeColorOrUnspecified(),
        dayInSelectionRangeContainerColor = schema.dayInSelectionRangeContainerColor.toComposeColorOrUnspecified(),
        dividerColor = schema.dividerColor.toComposeColorOrUnspecified(),
        dateTextFieldColors = schema.dateTextFieldColors?.let { it.resolve(base = TextFieldDefaults.colors()) } ?: base.dateTextFieldColors
    )
} ?: base
