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
import dev.catbit.mosaic.core.data.schemas.tile.style.InputChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Material 3 `InputChip` with a toggleable [selected] state, [text] as its label and
 * optional [leadingIcon] / [trailingIcon]. [enabled] is forwarded to the underlying composable.
 * This tile has no variants — it always maps to the flat `InputChip`.
 *
 * **Selection:** tapping the chip flips [selected]. The renderer dispatches a local
 * `InputChipTileEvents.OnCheckChanged` that the holder applies to its own state, so the new
 * value survives without a round trip to the server.
 *
 * **Triggers dispatched (in this order, on every tap):**
 * - `OnCheckEventTrigger` — when the chip becomes selected.
 * - `OnUncheckEventTrigger` — when the chip becomes unselected.
 * - `OnCheckChangedEventTrigger` — always, right after one of the two above.
 *
 * **Value production:** the holder exposes the current [selected] boolean under a caller-chosen
 * key, so `GetData` / `EvaluateData` events can read this chip by its [id].
 *
 * **Notes:** the trailing icon is decorative — it does not fire a separate dismiss trigger;
 * tapping anywhere on the chip toggles it.
 *
 * **Shape:** [shape] is any [ShapeSchema] for the chip's container; when `null` the chip keeps the default shape
 * of its kind (`InputChipDefaults.shape`).
 *
 * **Colors:** [colors] overrides the chip's colors (`InputChipDefaults.inputChipColors()`); it has separate leading and trailing icon colors, and the `selected*` colors apply while the chip is selected. Each color that is set replaces the matching
 * default color; every one left `null` keeps that default.
 *
 * **Elevation:** [elevation] overrides the elevation per state; a state left `null` keeps its
 * default. The pressed, focused, hovered and disabled states default to the resting `elevation`. Nothing puts a chip in the dragged state on the client, so `draggedElevation` has no visible effect.
 *
 * **Border:** [border] is the chip's own border, drawn along its [shape]. An absent [border] keeps the default border for the current `enabled` and [selected] state (`inputChipBorder(enabled, selected)`). It is not
 * `style.border`, which wraps the whole tile box and takes its corners from its own radius.
 *
 * **Arrangement and padding:** [horizontalArrangement] lays out the icons and the label (defaults to
 * `InputChipDefaults.horizontalArrangement()`). [contentPadding] defaults to the Compose padding for whether the chip has an avatar, a leading icon and a trailing icon. It replaces the space inside the container
 * and is not `style.padding`, which sits outside it. The label keeps a padding of its own of 8dp on each side, besides [contentPadding].
 *
 * **Avatar:** [avatar] is a child tile rendered at the start of the chip, in the position of the leading icon, and
 * is typically a round image. It is a full tile with its own events and style, and can be found and updated by
 * its id like any other tile. The chip cuts it
 * into a circle. When both [avatar] and [leadingIcon] are set only the avatar is drawn. A tap on an avatar that has
 * `OnClickEventTrigger` events of its own runs them instead of toggling the chip.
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
@SerialName("InputChip")
data class InputChipTileSchema(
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
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("colors") val colors: InputChipColorsSchema? = null,
    @SerialName("elevation") val elevation: SelectableChipElevationSchema? = null,
    @SerialName("border") val border: BorderStrokeSchema? = null,
    @SerialName("horizontalArrangement") val horizontalArrangement: ArrangementSchema.Horizontal? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null,
    @SerialName("avatar") val avatar: TileSchema? = null,
) : TileSchema
