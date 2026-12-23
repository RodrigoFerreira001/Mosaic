package dev.catbit.mosaic.core.data.schemas.event.events.tiles

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnFailureEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSuccessEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Swaps the whole children list of the grouping tile identified by [groupingTileId] for [tiles].
 *
 * **Which tiles:** only containers, the tiles with a single list of children: `Row`, `Column`, `Box`,
 * `FlowRow`, `FlexBox`, `Grid`, the lazy columns, rows and grids, the pagers and carousels, `Card`,
 * `Surface`, `Shimmer`, `SelectionContainer`, `PullToRefresh`, `AnimatedTransform`, `AnimatedVisibility`,
 * `AdaptiveVisibility`, `SystemBroadcastListener`, `Menu` and `Tooltip` (their anchor),
 * `FlexibleBottomAppBar` and the screen. A tile that takes tiles in slots is not a target: `Popup`,
 * `AnimatedContent`, `LazyTiles`, the other app bars, the navigation drawers and rails, the search bars,
 * the list items, and the badge or avatar of an icon, button, chip or drawer item. Put a container in
 * the slot and use its id.
 *
 * **incomingData consumed:** not used.
 *
 * **Triggers fired:**
 * - `OnSuccessEventTrigger` — when the children were replaced. No data is passed downstream.
 * - `OnFailureEventTrigger` — when no grouping tile carries [groupingTileId]; the `Throwable` is
 *   passed as incomingData and the error is logged. A tile that exists but has no children list
 *   (a text, a button) is not a failure: nothing changes and `OnSuccessEventTrigger` still fires.
 */
@Immutable
@Triggers(
    [
        OnSuccessEventTrigger::class,
        OnFailureEventTrigger::class,
    ]
)
@Serializable
@SerialName("ReplaceTiles")
data class ReplaceTilesEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("groupingTileId") val groupingTileId: String,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
) : EventSchema
