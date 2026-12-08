package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.ItemTrigger
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSegmentedButtonItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 `SingleChoiceSegmentedButtonRow`: its [items] as joined `SegmentedButton`s, spaced by [space], each
 * with the shape of its position (rounded start, square middles, rounded end).
 *
 * **Selection:** the item whose id is [selectedItemId] is drawn selected and a tap selects the tapped one, clearing the previous. The change is kept in the client without a server round trip; a server update replaces it.
 * [space] is the overlap between neighbouring borders in dp, the Compose default (`SegmentedButtonDefaults.BorderWidth`)
 * when `null`.
 *
 * **Triggers dispatched:**
 * - `OnSegmentedButtonItemClickEventTrigger` — when a segment is tapped, carrying that segment's id; a disabled segment fires nothing.
 */
@Immutable
@Triggers(
    [OnSegmentedButtonItemClickEventTrigger::class],
    itemTriggers = [ItemTrigger(OnSegmentedButtonItemClickEventTrigger::class, "items")]
)
@Serializable
@SerialName("SingleChoiceSegmentedButtonRow")
data class SingleChoiceSegmentedButtonRowTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("items") val items: SerializableImmutableList<SegmentedButtonItemSchema>,
    @SerialName("selectedItemId") val selectedItemId: String? = null,
    @SerialName("space") val space: Int? = null
) : TileSchema
