package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnFailureEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSuccessEventTrigger
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Tests whether the grouping tile identified by [groupingTileId] currently has every id in
 * [childrenIds] among its direct children, and branches on the answer. Only direct children
 * count (the id of a nested tile does not match), and children that are not listed are ignored,
 * so this tests "contains all", not "contains exactly". An empty [childrenIds] succeeds on any
 * container, even an empty one.
 *
 * **incomingData consumed:** not used.
 *
 * **Triggers fired:**
 * - `OnSuccessEventTrigger` — when every listed id is a direct child. No data is passed
 *   downstream.
 * - `OnFailureEventTrigger` — when at least one listed id is not a direct child, when no grouping
 *   tile carries [groupingTileId], and when that tile has no children list (a leaf tile). No data
 *   is passed downstream, so the causes are indistinguishable downstream.
 */
@Immutable
@Triggers(
    [
        OnSuccessEventTrigger::class,
        OnFailureEventTrigger::class,
    ]
)
@Serializable
@SerialName("CheckIfTileContainsChildren")
data class CheckIfTileContainsChildrenEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("groupingTileId") val groupingTileId: String,
    @SerialName("childrenIds") val childrenIds: SerializableImmutableList<String>
) : EventSchema
