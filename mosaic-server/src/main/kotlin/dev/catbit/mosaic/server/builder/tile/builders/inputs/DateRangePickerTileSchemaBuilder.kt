package dev.catbit.mosaic.server.builder.tile.builders.inputs

import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DateRangePickerTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class DateRangePickerTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val startDate: String?,
    private val endDate: String?,
    private val displayMode: DateRangePickerTileSchema.DisplayMode?,
    private val yearRange: DateRangePickerTileSchema.YearRange?,
    private val colors: DatePickerColorsSchema?,
    private val title: String?,
    private val headline: String?,
    private val showModeToggle: Boolean?
) : TileSchemaBuilder<DateRangePickerTileSchema>() {

    override fun build() = DateRangePickerTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        startDate = startDate,
        endDate = endDate,
        displayMode = displayMode,
        yearRange = yearRange,
        colors = colors,
        title = title,
        headline = headline,
        showModeToggle = showModeToggle
    )
}

/**
 * Declares a `DateRangePicker` tile: an inline Material 3 picker for a start and an end date.
 *
 * @param startDate Selected start, as an ISO `yyyy-MM-dd` date. Defaults to none.
 * @param endDate Selected end, as an ISO `yyyy-MM-dd` date. Defaults to none.
 * @param displayMode Initial mode, [pickerDateRangePickerMode] or [inputDateRangePickerMode]. Defaults to the calendar.
 * @param yearRange Years that can be chosen, built with [dateRangePickerYearRange]. Defaults to the Compose range, also used when the end is before the start.
 * @param colors Picker colors, built with `datePickerColors`. Defaults to the Compose colors.
 * @param title Replaces the default title. Defaults to the Compose title.
 * @param headline Replaces the default headline. Defaults to the Compose headline.
 * @param showModeToggle `false` hides the calendar/fields toggle. Defaults to `null`, which shows it.
 */
fun TileSchemaBuilderScope.DateRangePicker(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    startDate: String? = null,
    endDate: String? = null,
    displayMode: DateRangePickerTileSchema.DisplayMode? = null,
    yearRange: DateRangePickerTileSchema.YearRange? = null,
    colors: DatePickerColorsSchema? = null,
    title: String? = null,
    headline: String? = null,
    showModeToggle: Boolean? = null
) {
    addBuilder(
        DateRangePickerTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            startDate = startDate,
            endDate = endDate,
            displayMode = displayMode,
            yearRange = yearRange,
            colors = colors,
            title = title,
            headline = headline,
            showModeToggle = showModeToggle
        )
    )
}

fun dateRangePickerYearRange(start: Int, end: Int) = DateRangePickerTileSchema.YearRange(start = start, end = end)

fun pickerDateRangePickerMode() = DateRangePickerTileSchema.DisplayMode.PICKER

fun inputDateRangePickerMode() = DateRangePickerTileSchema.DisplayMode.INPUT
