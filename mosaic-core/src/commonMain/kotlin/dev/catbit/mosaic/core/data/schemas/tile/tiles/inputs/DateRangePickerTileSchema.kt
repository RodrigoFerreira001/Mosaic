package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDateRangeSelectedEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders an inline Material 3 `DateRangePicker`: a calendar where the user picks a start and an end date. Unlike
 * the `DatePicker` tile it has no text field and no dialog; the picker is part of the layout.
 *
 * **Selection:** [startDate] and [endDate] are ISO `yyyy-MM-dd` dates and both optional. A selection the calendar cannot
 * show (a date that does not parse or is outside of [yearRange], an end without a start or before it) shows as no
 * selection, and fires nothing. The user's picks are kept in the client without a server round trip, and a server update of the dates
 * replaces the selection. The tile exposes the selection under the key a data read asks for, as a list of the two
 * dates (the end `null` while it is not chosen), and produces nothing while no start date is chosen.
 *
 * **Appearance:** [displayMode] picks the calendar ([DisplayMode.PICKER], the default) or the text fields
 * ([DisplayMode.INPUT]) as the initial mode; [yearRange] limits the selectable years (the Compose default when
 * `null` or when its end is before its start); [colors] is the same schema `DatePicker.pickerColors` uses; [title] and [headline] replace the default
 * title and headline text; [showModeToggle] `false` hides the button that switches between calendar and fields
 * (shown when `null`).
 *
 * **Triggers dispatched:**
 * - `OnDateRangeSelectedEventTrigger` — fired every time the user changes the selection, never by a server update, carrying the list of start and end
 *   ISO dates as incoming data (the end `null` while it is not chosen).
 */
@Immutable
@Triggers([OnDateRangeSelectedEventTrigger::class])
@Serializable
@SerialName("DateRangePicker")
data class DateRangePickerTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("startDate") val startDate: String? = null,
    @SerialName("endDate") val endDate: String? = null,
    @SerialName("displayMode") val displayMode: DisplayMode? = null,
    @SerialName("yearRange") val yearRange: YearRange? = null,
    @SerialName("colors") val colors: DatePickerColorsSchema? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("headline") val headline: String? = null,
    @SerialName("showModeToggle") val showModeToggle: Boolean? = null
) : TileSchema {

    @Serializable
    data class YearRange(
        @SerialName("start") val start: Int,
        @SerialName("end") val end: Int
    )

    enum class DisplayMode {
        @SerialName("picker") PICKER,
        @SerialName("input") INPUT
    }
}
