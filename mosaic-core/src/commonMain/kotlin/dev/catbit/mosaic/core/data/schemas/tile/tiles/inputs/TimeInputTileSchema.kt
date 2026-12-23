package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnTimeSelectedEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TimePickerColorsSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders an inline Material 3 `TimeInput`: hour and minute text fields to type a time. Unlike the `TimePicker` tile
 * it has no text field anchor and no dialog, and no clock face; the input is part of the layout.
 *
 * **Selection:** [time] is an ISO `HH:mm` time, optional (midnight when `null` or when it is not a time of the day, such as `25:70`). The user's
 * input is kept in the client without a server round trip, and a server update of [time] replaces it. The tile
 * exposes the time under the key a data read asks for.
 *
 * **Appearance:** [is24Hour] `false` shows the 12-hour form with an AM/PM selector (24-hour when `null`) and [colors]
 * is the same schema `TimePicker.pickerColors` uses; left `null` it keeps the Compose default.
 *
 * **Triggers dispatched:**
 * - `OnTimeSelectedEventTrigger` — fired every time the user changes the time, never by a server update, carrying the time as an ISO `HH:mm`
 *   string as incoming data.
 */
@Immutable
@Triggers([OnTimeSelectedEventTrigger::class])
@Serializable
@SerialName("TimeInput")
data class TimeInputTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("time") val time: String? = null,
    @SerialName("is24Hour") val is24Hour: Boolean? = null,
    @SerialName("colors") val colors: TimePickerColorsSchema? = null
) : TileSchema
