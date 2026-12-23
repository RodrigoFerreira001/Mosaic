package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnValueChangeFinishedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnValueChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatRangeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SliderColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 `RangeSlider` that lets the user pick a start and an end: the two thumbs sit at [value]'s
 * `start` and `end`, with the active track between them. A start or end outside [valueRange] is coerced into it.
 *
 * **Value production:** the holder exposes the current range as a list of two numbers, start first, under a
 * caller-chosen key, so `GetData` / `EvaluateData` events can read this slider by its [id]. The incoming data of both
 * triggers has the same shape.
 *
 * **Range and steps:** [valueRange] is the interval the slider covers and [steps] the number of discrete stops between
 * its two ends (`steps = 4` gives five positions, ends included); `0` is a continuous slider. Left out they keep the
 * Compose defaults, `0` to `1` and `0`. A [valueRange] whose start is not below its end falls back to `0` to `1`, and a
 * negative [steps] counts as `0`. A value outside the range is coerced into it.
 *
 * **Selection:** dragging a thumb dispatches a local tile event the holder applies to its own state, so the thumb
 * follows the finger without a round trip to the server. A later server update of the tile replaces that value.
 *
 * **Triggers dispatched (only while [enabled] is not `false`):**
 * - `OnValueChangedEventTrigger` — on every change of the value, carrying the new value as incoming data. It fires on
 *   every drag step, so use `OnValueChangeFinished` for anything costly.
 * - `OnValueChangeFinishedEventTrigger` — once, when the user lets go, carrying the final value in the same shape.
 *
 * **Colors:** [colors] overrides the colors of the component. Each color that is set replaces the matching color of
 * the default colors (`SliderDefaults.colors()`); every one left `null` keeps that default.
 *
 * **Not mapped:** the `thumb` and `track` composable slots, the `SliderState` overload and `interactionSource` are not
 * serializable; see the parity matrix.
 *
 * **Enabled:** [enabled] `null` keeps the Compose default (enabled); `false` makes the slider ignore touch.
 */
@Immutable
@Triggers(
    [
        OnValueChangedEventTrigger::class,
        OnValueChangeFinishedEventTrigger::class,
    ]
)
@Serializable
@SerialName("RangeSlider")
data class RangeSliderTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("value") val value: FloatRangeSchema,
    @SerialName("valueRange") val valueRange: FloatRangeSchema? = null,
    @SerialName("steps") val steps: Int? = null,
    @SerialName("enabled") val enabled: Boolean? = null,
    @SerialName("colors") val colors: SliderColorsSchema? = null
) : TileSchema
