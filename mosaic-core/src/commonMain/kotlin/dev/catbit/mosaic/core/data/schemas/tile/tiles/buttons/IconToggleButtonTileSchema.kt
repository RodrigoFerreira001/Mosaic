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
import dev.catbit.mosaic.core.data.schemas.tile.style.IconToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 icon button that keeps an on/off state, in the variant picked by [buttonType]:
 * [Type.DEFAULT] → `IconToggleButton`, [Type.FILLED] → `FilledIconToggleButton`, [Type.FILLED_TONAL] →
 * `FilledTonalIconToggleButton`, [Type.OUTLINED] → `OutlinedIconToggleButton`.
 *
 * **State:** [checked] is the current state. A tap flips it in the client without waiting for the server (a local
 * `IconToggleButtonTileEvents.OnCheckChanged` updates the holder) and fires the triggers below; a server update
 * replaces it. The tile exposes [checked] under the key a data read asks for.
 *
 * **Icon:** [icon] is drawn unchecked and [checkedIcon] while checked; when [checkedIcon] is `null` [icon] is drawn
 * in both states.
 *
 * **Enabled:** [enabled] `false` makes the button ignore taps and fire nothing; `null` keeps the Compose default (`true`).
 *
 * **Appearance:** [colors] overrides any of the container, content, disabled and checked colors of the chosen
 * variant; [shape] is any [ShapeSchema], defaulting to the shape of the variant; [border] only applies to
 * [Type.OUTLINED] and replaces the outline Compose draws. Every property left `null` keeps the Compose default.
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
@SerialName("IconToggleButton")
data class IconToggleButtonTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("icon") val icon: IconSchema,
    @SerialName("checked") val checked: Boolean,
    @SerialName("checkedIcon") val checkedIcon: IconSchema? = null,
    @SerialName("enabled") val enabled: Boolean? = null,
    @SerialName("buttonType") val buttonType: Type = Type.DEFAULT,
    @SerialName("colors") val colors: IconToggleButtonColorsSchema? = null,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("border") val border: BorderStrokeSchema? = null,
) : TileSchema {

    enum class Type {
        @SerialName("default") DEFAULT,
        @SerialName("filled") FILLED,
        @SerialName("filledTonal") FILLED_TONAL,
        @SerialName("outlined") OUTLINED
    }
}
