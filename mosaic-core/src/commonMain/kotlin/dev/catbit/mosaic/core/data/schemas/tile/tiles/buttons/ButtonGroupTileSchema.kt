package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.ItemTrigger
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnButtonGroupItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnUncheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 (expressive, experimental) `ButtonGroup`: a row of [items] where the pressed item grows and
 * its neighbours shrink. Items that do not fit move into an overflow menu opened by a "more" icon button at the end
 * of the row.
 *
 * **Items:** each [ButtonGroupItem] is a button with a [ButtonGroupItem.label] and an optional icon. An item with
 * [ButtonGroupItem.checked] `null` is clickable (`clickableItem`); one with a [ButtonGroupItem.checked] value is
 * toggleable (`toggleableItem`) and keeps that state in the client, flipping on each tap without a server round trip.
 *
 * **Layout:** [expandedRatio] is how much the pressed item grows (the Compose default `0.15f` when `null`; `0f`
 * disables the animation), [arrangement] places the items horizontally and [verticalAlignment] aligns vertically an
 * item shorter than the others (the Compose defaults when `null`). With a fixed or fill height every item is stretched
 * to it, so [verticalAlignment] has no effect.
 *
 * **Triggers dispatched:**
 * - `OnButtonGroupItemClickEventTrigger` — when an item is tapped, carrying that item's [ButtonGroupItem.id]; a
 *   disabled item fires nothing.
 * - `OnCheckEventTrigger` and `OnUncheckEventTrigger` — when a toggleable item becomes checked or unchecked, carrying
 *   the item id as incoming data.
 * - `OnCheckChangedEventTrigger` — right after one of the two above, carrying the item id as incoming data.
 *
 * **Test tags:** the tile carries its [id] as its `testTag`. Its items carry no tag of their own, because
 * Compose's `clickableItem`/`toggleableItem` take no `modifier`; a test finds an item by its [ButtonGroupItem.label].
 */
@Immutable
@Triggers(
    [
        OnButtonGroupItemClickEventTrigger::class,
        OnCheckEventTrigger::class,
        OnUncheckEventTrigger::class,
        OnCheckChangedEventTrigger::class
    ],
    itemTriggers = [ItemTrigger(OnButtonGroupItemClickEventTrigger::class, "items")]
)
@Serializable
@SerialName("ButtonGroup")
data class ButtonGroupTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("items") val items: SerializableImmutableList<ButtonGroupItem>,
    @SerialName("expandedRatio") val expandedRatio: Float? = null,
    @SerialName("arrangement") val arrangement: ArrangementSchema.Horizontal? = null,
    @SerialName("verticalAlignment") val verticalAlignment: AlignmentSchema.Vertical? = null
) : TileSchema {

    @Serializable
    data class ButtonGroupItem(
        @SerialName("id") val id: String,
        @SerialName("label") val label: String,
        @SerialName("icon") val icon: IconSchema? = null,
        @SerialName("checked") val checked: Boolean? = null,
        @SerialName("weight") val weight: Float? = null,
        @SerialName("enabled") val enabled: Boolean? = null
    )
}
