package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnLongPressEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDisplayEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnScrollThresholdReachedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnScrolledEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Compose `LazyColumn` over [tiles] — one lazy item per child, keyed by the child's
 * `id` — spaced by [arrangement] and aligned horizontally by [alignment]. Only visible children
 * are composed, which makes this the tile to use for long or paginated lists.
 *
 * **Appearance and scrolling:** [contentPadding] is the padding around the items inside the list, on its four
 * sides in dp (the Compose `contentPadding`, so the first and last item can scroll clear of it), `PaddingValues(0.dp)` when `null`.
 * [reverseLayout] lays the items out from the bottom: the list still starts at the first item, which sits at the
 * bottom (`false` when `null`).
 * [userScrollEnabled] `false` stops the user from scrolling it by touch or wheel while the scroll commands
 * addressed to its [id] still work (`true` when `null`).
 *
 * **Child scope:** each item publishes its `LazyItemScope` as a CompositionLocal , the only parent
 * scope its children get.
 *
 * **In its parent:** the list obeys its own [style] like any other tile (`weight`, `align`,
 * `matchParentSize`, `zIndex`), with a scrollbar or without. A weight in one of its **items** means
 * that fraction of the list, not a share of what is left.
 *
 * **Filtering:** when [filterChildrenByTerm] is non-null and non-empty, only children whose
 * `searchableTerms` contain that term (case-insensitive, substring match) are rendered.
 * Children without `searchableTerms` are filtered out.
 *
 * **Pagination:** when [scrollThreshold] is set, the tile fires its threshold trigger as soon as
 * fewer than or exactly [scrollThreshold] items remain past the last visible one. It fires at
 * most once per item count, and again each time the list grows while its end stays that close, so
 * pages too short to fill the list keep asking for the next one.
 * [considerLoadingItemAtEndOnThresholdReached] (default `true`) additionally requires the list
 * to have grown by more than one item, which accounts for a loading placeholder appended at the
 * end while the next page is in flight. When the placeholder leaves without a page (a failure), the
 * trigger does not repeat by itself: it fires when the user scrolls away from the end and back.
 * Cutting the list by two items or more starts it over, and a [scrollThreshold] changed by the
 * server takes effect at once.
 *
 * **Scroll control:** the tile listens to the screen broadcast channel and reacts to
 * scroll-to-top, scroll-to-bottom and scroll-to-item commands addressed to its [id], each
 * optionally animated. The scroll-to variant takes a child index, and scroll-to-bottom shows the end
 * of the last child even when it is taller than the list. Commands wait for the
 * children added or removed just before them, so a chain can add tiles and scroll to them.
 *
 * **Triggers dispatched:**
 * - `OnDisplayEventTrigger` — fired once when the tile enters composition (keyed by tile id).
 * - `OnClickEventTrigger` — fired when the list itself is tapped, but **only if** an `OnClick`
 *   event is declared on this tile.
 * - `OnLongPressEventTrigger` — fired when the list is long-pressed, but **only if** an
 *   `OnLongPress` event is declared on this tile.
 * - `OnScrolledEventTrigger` — fired when the scroll direction changes, carrying
 *   `ScrollDirection.Bottom` when scrolling forward and `ScrollDirection.Top` when scrolling
 *   backward.
 * - `OnScrollThresholdReachedEventTrigger` — fired as described above; never fired when
 *   [scrollThreshold] is `null`.
 *
 * **Scrollbar:** when [displayScrollbar] is `true` the tile draws a vertical scrollbar on its
 * trailing edge, inside the margin of the list and hidden with it. It defaults to `false` and is honoured on every platform — enable it where a
 * pointer-driven scrollbar makes sense, typically desktop and web.
 */
@Immutable
@Triggers(
    [
        OnDisplayEventTrigger::class,
        OnClickEventTrigger::class,
        OnLongPressEventTrigger::class,
        OnScrolledEventTrigger::class,
        OnScrollThresholdReachedEventTrigger::class,
    ]
)
@Serializable
@SerialName("LazyColumn")
data class LazyColumnTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("filterChildrenByTerm") val filterChildrenByTerm: String?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("arrangement") val arrangement: ArrangementSchema.Vertical,
    @SerialName("alignment") val alignment: AlignmentSchema.Horizontal,
    @SerialName("scrollThreshold") val scrollThreshold: Int? = null,
    @SerialName("considerLoadingItemAtEndOnThresholdReached") val considerLoadingItemAtEndOnThresholdReached: Boolean = true,
    @SerialName("displayScrollbar") val displayScrollbar: Boolean = false,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null,
    @SerialName("reverseLayout") val reverseLayout: Boolean? = null,
    @SerialName("userScrollEnabled") val userScrollEnabled: Boolean? = null,
) : TileSchema
