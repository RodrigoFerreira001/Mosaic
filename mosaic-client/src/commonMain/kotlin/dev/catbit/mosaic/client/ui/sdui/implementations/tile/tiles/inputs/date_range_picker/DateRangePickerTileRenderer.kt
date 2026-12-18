package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.date_range_picker

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DateRangePickerDefaults
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.epochMillisToIsoDate
import dev.catbit.mosaic.client.extensions.isoDateToEpochMillis
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DateRangePickerTileSchema

object DateRangePickerTileRenderer : TileRenderer<DateRangePickerTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: DateRangePickerTileSchema,
    ) {
        with(tileSchema) {
            val startMillis = startDate?.let(::isoDateToEpochMillis)
            val endMillis = endDate?.let(::isoDateToEpochMillis)
            val state = rememberDateRangePickerState(
                initialSelectedStartDateMillis = startMillis,
                initialSelectedEndDateMillis = endMillis,
                yearRange = yearRange?.let { it.start..it.end } ?: DatePickerDefaults.YearRange,
                initialDisplayMode = when (displayMode) {
                    DateRangePickerTileSchema.DisplayMode.INPUT -> DisplayMode.Input
                    DateRangePickerTileSchema.DisplayMode.PICKER, null -> DisplayMode.Picker
                }
            )
            val resolvedColors = colors.resolve(DatePickerDefaults.colors())
            val dateFormatter = remember { DatePickerDefaults.dateFormatter() }

            LaunchedEffect(startMillis, endMillis) {
                if (state.selectedStartDateMillis != startMillis || state.selectedEndDateMillis != endMillis) {
                    state.setSelection(startMillis, endMillis)
                }
            }

            LaunchedEffect(state) {
                snapshotFlow { state.selectedStartDateMillis to state.selectedEndDateMillis }
                    .collect { (start, end) ->
                        val newStart = start?.let(::epochMillisToIsoDate)
                        val newEnd = end?.let(::epochMillisToIsoDate)
                        if (newStart != startDate || newEnd != endDate) {
                            dispatchEvent(DateRangePickerTileEvents.OnRangeChanged(newStart, newEnd))
                            triggerEvent(trigger = EventTriggers.onDateRangeSelected(), data = listOf(newStart, newEnd))
                        }
                    }
            }

            DateRangePicker(
                state = state,
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                dateFormatter = dateFormatter,
                colors = resolvedColors,
                title = {
                    title?.let {
                        Text(
                            text = it,
                            modifier = Modifier.padding(TitlePadding),
                            color = resolvedColors.titleContentColor
                        )
                    } ?: DateRangePickerDefaults.DateRangePickerTitle(
                        displayMode = state.displayMode,
                        modifier = Modifier.padding(TitlePadding),
                        contentColor = resolvedColors.titleContentColor
                    )
                },
                headline = {
                    headline?.let {
                        Text(
                            text = it,
                            modifier = Modifier.padding(HeadlinePadding),
                            color = resolvedColors.headlineContentColor
                        )
                    } ?: DateRangePickerDefaults.DateRangePickerHeadline(
                        selectedStartDateMillis = state.selectedStartDateMillis,
                        selectedEndDateMillis = state.selectedEndDateMillis,
                        displayMode = state.displayMode,
                        dateFormatter = dateFormatter,
                        modifier = Modifier.padding(HeadlinePadding),
                        contentColor = resolvedColors.headlineContentColor
                    )
                },
                showModeToggle = showModeToggle ?: true
            )
        }
    }
}

private val TitlePadding = PaddingValues(start = 64.dp, end = 12.dp)
private val HeadlinePadding = PaddingValues(start = 64.dp, end = 12.dp, bottom = 12.dp)
