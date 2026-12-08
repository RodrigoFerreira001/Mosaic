package dev.catbit.mosaic.server.builder.tile.builders.inputs

import dev.catbit.mosaic.core.data.schemas.tile.style.FloatRangeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SliderColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RangeSliderTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class RangeSliderTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val value: FloatRangeSchema,
    private val valueRange: FloatRangeSchema?,
    private val steps: Int?,
    private val enabled: Boolean?,
    private val colors: SliderColorsSchema?
) : TileSchemaBuilder<RangeSliderTileSchema>() {

    override fun build() = RangeSliderTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        value = value,
        valueRange = valueRange,
        steps = steps,
        enabled = enabled,
        colors = colors
    )
}

/**
 * Renders a Material 3 range slider that lets the user pick a start and an end.
 * Dragging either thumb updates the value locally on the client (no round trip needed), dispatching `onValueChanged` on
 * every change and `onValueChangeFinished` when the user lets go, both carrying the value as incoming data. The current
 * value can be read from this tile by its [id] via `GetData`. `onValueChanged` fires on every drag step, so use
 * `onValueChangeFinished` for anything costly.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (`onValueChanged`, `onValueChangeFinished`).
 * @param style Layout/appearance modifiers (size, padding, background, etc). Defaults to wrapping its content.
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param value The start and end the two thumbs sit at, built with [floatRange]. Required.
 * @param valueRange The interval the slider covers, built with [floatRange]. Defaults to the Compose default, 0 to 1.
 * @param steps Number of discrete stops between the two ends; 0 is continuous. Defaults to the Compose default, 0.
 * @param enabled Whether the slider is interactive. Defaults to the Compose default, enabled.
 * @param colors Overrides of the slider colors. Every color left unset keeps the Compose default. Build with [sliderColors]. Defaults to none.
 */
fun TileSchemaBuilderScope.RangeSlider(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    value: FloatRangeSchema,
    valueRange: FloatRangeSchema? = null,
    steps: Int? = null,
    enabled: Boolean? = null,
    colors: SliderColorsSchema? = null
) {
    addBuilder(
        RangeSliderTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            value = value,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            colors = colors
        )
    )
}
