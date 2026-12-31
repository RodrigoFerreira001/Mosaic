package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDisplayEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPullEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Material 3 `PullToRefreshBox` wrapping [tiles], showing the refresh indicator while
 * [isRefreshing] is `true`.
 *
 * **Refresh lifecycle:** pulling dispatches a local `PullToRefreshTileEvents.OnRefreshStart`,
 * and the holder immediately sets [isRefreshing] to `true` so the spinner appears without a
 * server round trip. Stopping it is the server's job: chain a `StopRefreshingEventSchema`
 * pointing at this tile's [id] onto the end of the refresh flow — on both the success and the
 * failure branch — otherwise the indicator keeps spinning.
 *
 * **Appearance:** every field is optional and, when `null`, keeps the Compose default. [enabled] `false` turns
 * the pull gesture off, so no `OnPull` is fired and nothing is refreshed (`true` when `null`). [threshold] is the
 * distance in dp the indicator must be pulled before the refresh starts, and the finger moves about twice that
 * (`PullToRefreshDefaults.PositionalThreshold` when `null`). [contentAlignment] aligns [tiles] inside the box (`Alignment.TopStart` when `null`). [indicator] is a tile
 * drawn at the top center in place of the default spinner while refreshing; it gets no pull progress, so use a
 * static or self-animated tile (a `CircularProgressIndicator`, an icon).
 *
 * **Triggers dispatched:**
 * - `OnDisplayEventTrigger` — fired once when the tile enters composition (keyed by tile id).
 * - `OnPullEventTrigger` — fired when the user completes a pull gesture; hook the refresh work
 *   to this trigger.
 *
 * **Notes:** children are laid out with `Box` semantics and the tile publishes its `BoxScope`, so a child can set
 * `style { align(...) }` and `style { matchParentSize() }`; put a scrollable tile inside for the gesture to feel
 * natural.
 */
@Immutable
@Triggers(
    [
        OnDisplayEventTrigger::class,
        OnPullEventTrigger::class,
    ]
)
@Serializable
@SerialName("PullToRefresh")
data class PullToRefreshTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("isRefreshing") val isRefreshing: Boolean = false,
    @SerialName("enabled") val enabled: Boolean? = null,
    @SerialName("threshold") val threshold: Int? = null,
    @SerialName("contentAlignment") val contentAlignment: AlignmentSchema.TwoDimensional? = null,
    @SerialName("indicator") val indicator: TileSchema? = null,
) : TileSchema