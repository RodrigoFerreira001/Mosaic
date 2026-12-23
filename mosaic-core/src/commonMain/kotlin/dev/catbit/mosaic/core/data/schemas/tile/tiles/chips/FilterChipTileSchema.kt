package dev.catbit.mosaic.core.data.schemas.tile.tiles.chips

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnUncheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Material 3 filter chip with a toggleable [selected] state, [text] as its label and
 * optional [leadingIcon] / [trailingIcon]. [variant] selects the composable:
 * [Variant.DEFAULT] → `FilterChip` (outlined), [Variant.ELEVATED] → `ElevatedFilterChip`.
 * [enabled] is forwarded to the underlying composable.
 *
 * **Selection:** tapping the chip flips [selected]. The renderer dispatches a local
 * `FilterChipTileEvents.OnCheckChanged` that the holder applies to its own state, so the new
 * value survives without a round trip to the server. Being selected adds no check icon: set [leadingIcon] for that.
 *
 * **Triggers dispatched (in this order, on every tap):**
 * - `OnCheckEventTrigger` — when the chip becomes selected.
 * - `OnUncheckEventTrigger` — when the chip becomes unselected.
 * - `OnCheckChangedEventTrigger` — always, right after one of the two above.
 *
 * **Value production:** the holder exposes the current [selected] boolean under a caller-chosen
 * key, so `GetData` / `EvaluateData` events can read this chip by its [id].
 *
 * **Shape:** [shape] is any [ShapeSchema] for the chip's container; when `null` the chip keeps the default shape
 * of its kind (`FilterChipDefaults.shape`).
 *
 * **Colors:** [colors] overrides the chip's colors (`FilterChipDefaults.filterChipColors()` or `elevatedFilterChipColors()`); its single `iconColor` paints both the leading and the trailing icon, and the `selected*` colors apply while the chip is selected. Each color that is set replaces the matching
 * color of the selected variant's default colors; every one left `null` keeps that default.
 *
 * **Elevation:** [elevation] overrides the elevation per state; a state left `null` keeps the default of the
 * selected variant. For the default variant the pressed, focused and hovered states keep their own defaults (0, 0 and 1dp) and only the disabled state follows the resting `elevation`; the elevated variant has a fixed default per state. Nothing puts a chip in the dragged state on the client, so `draggedElevation` has no visible effect.
 *
 * **Border:** [border] is the chip's own border, drawn along its [shape]. An absent [border] keeps the default border for the current `enabled` and [selected] state in the default variant (`filterChipBorder(enabled, selected)`) and no border for the elevated variant. It is not
 * `style.border`, which wraps the whole tile box and takes its corners from its own radius.
 *
 * **Arrangement and padding:** [horizontalArrangement] lays out the icons and the label (defaults to
 * `FilterChipDefaults.horizontalArrangement()`). [contentPadding] defaults to `FilterChipDefaults.ContentPadding`. It replaces the space inside the container
 * and is not `style.padding`, which sits outside it. The label keeps a padding of its own of 8dp on each side, besides [contentPadding].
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
@SerialName("FilterChip")
data class FilterChipTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("text") val text: String,
    @SerialName("selected") val selected: Boolean,
    @SerialName("leadingIcon") val leadingIcon: IconSchema? = null,
    @SerialName("trailingIcon") val trailingIcon: IconSchema? = null,
    @SerialName("enabled") val enabled: Boolean,
    @SerialName("variant") val variant: Variant = Variant.DEFAULT,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("colors") val colors: FilterChipColorsSchema? = null,
    @SerialName("elevation") val elevation: SelectableChipElevationSchema? = null,
    @SerialName("border") val border: BorderStrokeSchema? = null,
    @SerialName("horizontalArrangement") val horizontalArrangement: ArrangementSchema.Horizontal? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null,
) : TileSchema {

    enum class Variant { DEFAULT, ELEVATED }
}
