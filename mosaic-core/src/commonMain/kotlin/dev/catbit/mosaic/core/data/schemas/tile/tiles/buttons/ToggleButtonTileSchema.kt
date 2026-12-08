package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnUncheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonShapesSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 (expressive, experimental) toggle button with a label, in the variant picked by
 * [buttonType]: [Type.DEFAULT] → `ToggleButton`, [Type.ELEVATED] → `ElevatedToggleButton`, [Type.TONAL] →
 * `TonalToggleButton`, [Type.OUTLINED] → `OutlinedToggleButton`.
 *
 * **Content:** [text] is the label and [icon], when set, is drawn before it; at least one of them should be set.
 *
 * **State:** [checked] is the current state. A tap flips it in the client without waiting for the server (a local
 * `ToggleButtonTileEvents.OnCheckChanged` updates the holder) and fires the triggers below; a server update
 * replaces it. The tile exposes [checked] under the key a data read asks for.
 *
 * **Enabled:** [enabled] `false` makes the button ignore taps and fire nothing; `null` keeps the Compose default (`true`).
 *
 * **Appearance:** [shapes] sets the resting, pressed and checked shapes, [colors] the container and content colors
 * normal, disabled and checked, [elevation] the elevation per state (as on `Button`), [border] the outline and
 * [contentPadding] the inner padding. Every property left `null` keeps the Compose default of the chosen variant.
 *
 * **Triggers dispatched:**
 * - `OnCheckEventTrigger` — when the button becomes checked.
 * - `OnUncheckEventTrigger` — when the button becomes unchecked.
 * - `OnCheckChangedEventTrigger` — always, right after one of the two above.
 */
@Immutable
@Triggers(
    [
        OnCheckEventTrigger::class,
        OnUncheckEventTrigger::class,
        OnCheckChangedEventTrigger::class
    ]
)
@Serializable
@SerialName("ToggleButton")
data class ToggleButtonTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("checked") val checked: Boolean,
    @SerialName("text") val text: String? = null,
    @SerialName("icon") val icon: IconSchema? = null,
    @SerialName("enabled") val enabled: Boolean? = null,
    @SerialName("buttonType") val buttonType: Type = Type.DEFAULT,
    @SerialName("shapes") val shapes: ToggleButtonShapesSchema? = null,
    @SerialName("colors") val colors: ToggleButtonColorsSchema? = null,
    @SerialName("elevation") val elevation: ButtonElevationSchema? = null,
    @SerialName("border") val border: BorderStrokeSchema? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null,
) : TileSchema {

    enum class Type {
        @SerialName("default") DEFAULT,
        @SerialName("elevated") ELEVATED,
        @SerialName("tonal") TONAL,
        @SerialName("outlined") OUTLINED
    }
}
