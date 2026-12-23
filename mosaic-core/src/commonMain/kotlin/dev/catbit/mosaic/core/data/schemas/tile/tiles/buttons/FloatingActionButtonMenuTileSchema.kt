package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.ItemTrigger
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnFabMenuItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnUncheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 (expressive, experimental) `FloatingActionButtonMenu`: a `ToggleFloatingActionButton` that
 * opens a column of labeled action items.
 *
 * **State:** [expanded] `true` opens the menu (closed when `null`). A tap on the toggle button changes it in the
 * client without a server round trip, and a server update of [expanded] replaces it. [icon] is the toggle button icon
 * while closed and [checkedIcon] while open (the Compose `close` icon when `null`). The color of each defaults to the
 * Compose one; their size is ignored, because the button animates it according to [size].
 *
 * **Items:** each [FabMenuItem] has a [FabMenuItem.label], an [FabMenuItem.icon] and optional container and content
 * colors; a tap closes the menu. [itemsAlignment] aligns the items horizontally (end when `null`) and
 * [buttonContainerColor] and [buttonCheckedContainerColor] are the toggle button colors while closed and open (the
 * Compose colors when `null`). [size] is the toggle button size, [Size.DEFAULT] when `null`.
 *
 * **Triggers dispatched:**
 * - `OnCheckEventTrigger` — when the menu opens.
 * - `OnUncheckEventTrigger` — when the menu closes.
 * - `OnFabMenuItemClickEventTrigger` — when an item is tapped, carrying that item's [FabMenuItem.id].
 */
@Immutable
@Triggers(
    [
        OnCheckEventTrigger::class,
        OnUncheckEventTrigger::class,
        OnFabMenuItemClickEventTrigger::class
    ],
    itemTriggers = [ItemTrigger(OnFabMenuItemClickEventTrigger::class, "items")]
)
@Serializable
@SerialName("FloatingActionButtonMenu")
data class FloatingActionButtonMenuTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("icon") val icon: IconSchema,
    @SerialName("items") val items: SerializableImmutableList<FabMenuItem>,
    @SerialName("checkedIcon") val checkedIcon: IconSchema? = null,
    @SerialName("expanded") val expanded: Boolean? = null,
    @SerialName("itemsAlignment") val itemsAlignment: AlignmentSchema.Horizontal? = null,
    @SerialName("buttonContainerColor") val buttonContainerColor: ColorSchema? = null,
    @SerialName("buttonCheckedContainerColor") val buttonCheckedContainerColor: ColorSchema? = null,
    @SerialName("size") val size: Size? = null
) : TileSchema {

    @Serializable
    data class FabMenuItem(
        @SerialName("id") val id: String,
        @SerialName("label") val label: String,
        @SerialName("icon") val icon: IconSchema,
        @SerialName("containerColor") val containerColor: ColorSchema? = null,
        @SerialName("contentColor") val contentColor: ColorSchema? = null
    )

    enum class Size {
        @SerialName("default") DEFAULT,
        @SerialName("medium") MEDIUM,
        @SerialName("large") LARGE
    }
}
