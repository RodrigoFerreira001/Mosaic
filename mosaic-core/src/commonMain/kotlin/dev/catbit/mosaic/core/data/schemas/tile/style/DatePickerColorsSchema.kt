package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `DatePickerColors`, passed to `DatePickerDefaults.colors`.
 *
 * Each property is the parameter of the same name of those factories. A property left `null` keeps
 * the default Compose picks for that component and variant, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme
 * roles
 * with alpha. `dateTextFieldColors` carries the [TextFieldColorsSchema] of the date text field shown
 * in input mode.
 */
@Immutable
@Serializable
data class DatePickerColorsSchema(
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("titleContentColor") val titleContentColor: ColorSchema? = null,
    @SerialName("headlineContentColor") val headlineContentColor: ColorSchema? = null,
    @SerialName("weekdayContentColor") val weekdayContentColor: ColorSchema? = null,
    @SerialName("subheadContentColor") val subheadContentColor: ColorSchema? = null,
    @SerialName("navigationContentColor") val navigationContentColor: ColorSchema? = null,
    @SerialName("yearContentColor") val yearContentColor: ColorSchema? = null,
    @SerialName("disabledYearContentColor") val disabledYearContentColor: ColorSchema? = null,
    @SerialName("currentYearContentColor") val currentYearContentColor: ColorSchema? = null,
    @SerialName("selectedYearContentColor") val selectedYearContentColor: ColorSchema? = null,
    @SerialName("disabledSelectedYearContentColor") val disabledSelectedYearContentColor: ColorSchema? = null,
    @SerialName("selectedYearContainerColor") val selectedYearContainerColor: ColorSchema? = null,
    @SerialName("disabledSelectedYearContainerColor") val disabledSelectedYearContainerColor: ColorSchema? = null,
    @SerialName("dayContentColor") val dayContentColor: ColorSchema? = null,
    @SerialName("disabledDayContentColor") val disabledDayContentColor: ColorSchema? = null,
    @SerialName("selectedDayContentColor") val selectedDayContentColor: ColorSchema? = null,
    @SerialName("disabledSelectedDayContentColor") val disabledSelectedDayContentColor: ColorSchema? = null,
    @SerialName("selectedDayContainerColor") val selectedDayContainerColor: ColorSchema? = null,
    @SerialName("disabledSelectedDayContainerColor") val disabledSelectedDayContainerColor: ColorSchema? = null,
    @SerialName("todayContentColor") val todayContentColor: ColorSchema? = null,
    @SerialName("todayDateBorderColor") val todayDateBorderColor: ColorSchema? = null,
    @SerialName("dayInSelectionRangeContentColor") val dayInSelectionRangeContentColor: ColorSchema? = null,
    @SerialName("dayInSelectionRangeContainerColor") val dayInSelectionRangeContainerColor: ColorSchema? = null,
    @SerialName("dividerColor") val dividerColor: ColorSchema? = null,
    @SerialName("dateTextFieldColors") val dateTextFieldColors: TextFieldColorsSchema? = null
)
