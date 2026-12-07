package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnUncheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SwitchColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a bare Material 3 `Switch` reflecting [checked]. [enabled] is forwarded to the
 * composable. The tile draws only the switch — no label is rendered, so pair it
 * with a `SimpleText` inside a `Row` when a caption is needed.
 *
 * **Selection:** toggling the switch dispatches a local `SwitchTileEvents.OnCheckChanged` that
 * the holder applies to its own state, so the new value survives without a round trip to the
 * server.
 *
 * **Triggers dispatched (in this order, on every toggle):**
 * - `OnCheckEventTrigger` — when the switch turns on.
 * - `OnUncheckEventTrigger` — when the switch turns off.
 * - `OnCheckChangedEventTrigger` — always, right after one of the two above.
 *
 * **Value production:** the holder exposes the current [checked] boolean under a caller-chosen
 * key, so `GetData` / `EvaluateData` events can read this switch by its [id].
 *
 * **Colors:** [colors] overrides the colors of the component. Each color that is set replaces the matching color
 * of the default colors (`SwitchDefaults.colors()`); every one left `null` keeps that default, so setting one color changes
 * only that color.
 *
 * **Thumb icon:** [thumbIcon] is drawn inside the thumb, in both the checked and the unchecked state. When `null`
 * the thumb has no content, as before. The thumb is sized for a 16dp icon (`SwitchDefaults.IconSize`): give
 * the icon `size = 16`.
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
@SerialName("Switch")
data class SwitchTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("checked") val checked: Boolean,
    @SerialName("enabled") val enabled: Boolean,
    @SerialName("colors") val colors: SwitchColorsSchema? = null,
    @SerialName("thumbIcon") val thumbIcon: IconSchema? = null
) : TileSchema
