package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnUncheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 `TriStateCheckbox` in the [state] it names: on (a check mark), off (an empty box) or
 * indeterminate (a dash), the state of a parent checkbox whose children are partly checked. The tile draws only the
 * box, with no label, so pair it with a `SimpleText` inside a `Row` when a caption is needed.
 *
 * **Selection:** a tap dispatches a local `TriStateCheckboxTileEvents.OnStateChanged` that the holder applies to its own
 * state, so the new state survives without a round trip to the server. The tap advances the state: off or
 * indeterminate becomes on, and on becomes off. A backend that wants another rule sets the state itself with
 * `UpdateTiles` from `OnCheckChanged`. The tile is always interactive unless [enabled] is `false`.
 *
 * **Triggers dispatched (in this order, on every tap, only while [enabled] is not `false`):**
 * - `OnCheckEventTrigger` — when the new state is on.
 * - `OnUncheckEventTrigger` — when the new state is off.
 * - `OnCheckChangedEventTrigger` — always, right after one of the two above, carrying the new state as incoming data
 *   (the wire name of the state: `"on"` or `"off"`).
 *
 * **Value production:** the holder exposes the current [state] as its wire name (`"on"`, `"off"` or `"indeterminate"`)
 * under a caller-chosen key, so `GetData` / `EvaluateData` events can read this checkbox by its [id].
 *
 * **Colors:** [colors] is the same schema `Checkbox` uses. Each color that is set replaces the matching color of the
 * default colors (`CheckboxDefaults.colors()`); every one left `null` keeps that default. [enabled] `null` keeps the
 * Compose default (enabled).
 */
@Immutable
@Triggers(
    [
        OnCheckEventTrigger::class,
        OnUncheckEventTrigger::class,
        OnCheckChangedEventTrigger::class,
    ]
)
@Serializable
@SerialName("TriStateCheckbox")
data class TriStateCheckboxTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("state") val state: ToggleableStateSchema,
    @SerialName("enabled") val enabled: Boolean? = null,
    @SerialName("colors") val colors: CheckboxColorsSchema? = null
) : TileSchema
