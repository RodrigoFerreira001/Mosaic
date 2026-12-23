package dev.catbit.mosaic.server.builder.tile.builders.inputs

import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TimePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimeInputTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class TimeInputTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val time: String?,
    private val is24Hour: Boolean?,
    private val colors: TimePickerColorsSchema?
) : TileSchemaBuilder<TimeInputTileSchema>() {

    override fun build() = TimeInputTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        time = time,
        is24Hour = is24Hour,
        colors = colors
    )
}

/**
 * Declares a `TimeInput` tile: inline hour and minute fields to type a time.
 *
 * @param time Time shown, as an ISO `HH:mm` string. Defaults to none (midnight, as is anything that is not a time of the day).
 * @param is24Hour `false` shows the 12-hour form with AM/PM. Defaults to `null`, which is 24-hour.
 * @param colors Colors, built with `timePickerColors`. Defaults to the Compose colors.
 */
fun TileSchemaBuilderScope.TimeInput(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    time: String? = null,
    is24Hour: Boolean? = null,
    colors: TimePickerColorsSchema? = null
) {
    addBuilder(
        TimeInputTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            time = time,
            is24Hour = is24Hour,
            colors = colors
        )
    )
}
