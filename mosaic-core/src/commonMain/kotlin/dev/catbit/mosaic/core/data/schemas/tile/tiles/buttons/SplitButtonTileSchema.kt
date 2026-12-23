package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.ItemTrigger
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSplitButtonItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 (expressive, experimental) split button: a leading button with the primary action and a
 * trailing button that opens a menu of related actions, joined by `SplitButtonLayout`.
 *
 * **Content:** [text] is the label of the leading button and [icon], when set, is drawn before it, taking the room of
 * its own size, or of the size Compose defines for the button when it has none. The trailing button
 * shows an arrow that flips while the menu is open; the menu lists [items], each with a label and an optional icon.
 * The menu state is kept in the client.
 *
 * **Appearance:** [buttonType] picks the variant — [Type.FILLED] (the default), [Type.TONAL], [Type.ELEVATED] or
 * [Type.OUTLINED] — and [size] the height, shapes and padding set Compose defines for each size ([Size.SMALL] by
 * default). [enabled] `false` disables both buttons (`true` when `null`).
 *
 * **Triggers dispatched:**
 * - `OnClickEventTrigger` — when the leading button is tapped.
 * - `OnSplitButtonItemClickEventTrigger` — when a menu item is tapped, carrying that item's [SplitButtonItem.id]; the
 *   menu closes. A disabled item fires nothing.
 */
@Immutable
@Triggers(
    [
        OnClickEventTrigger::class,
        OnSplitButtonItemClickEventTrigger::class
    ],
    itemTriggers = [ItemTrigger(OnSplitButtonItemClickEventTrigger::class, "items")]
)
@Serializable
@SerialName("SplitButton")
data class SplitButtonTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("text") val text: String,
    @SerialName("items") val items: SerializableImmutableList<SplitButtonItem>,
    @SerialName("icon") val icon: IconSchema? = null,
    @SerialName("buttonType") val buttonType: Type = Type.FILLED,
    @SerialName("size") val size: Size = Size.SMALL,
    @SerialName("enabled") val enabled: Boolean? = null
) : TileSchema {

    @Serializable
    data class SplitButtonItem(
        @SerialName("id") val id: String,
        @SerialName("label") val label: String,
        @SerialName("icon") val icon: IconSchema? = null,
        @SerialName("enabled") val enabled: Boolean? = null
    )

    enum class Type {
        @SerialName("filled") FILLED,
        @SerialName("tonal") TONAL,
        @SerialName("elevated") ELEVATED,
        @SerialName("outlined") OUTLINED
    }

    enum class Size {
        @SerialName("extraSmall") EXTRA_SMALL,
        @SerialName("small") SMALL,
        @SerialName("medium") MEDIUM,
        @SerialName("large") LARGE,
        @SerialName("extraLarge") EXTRA_LARGE
    }
}
