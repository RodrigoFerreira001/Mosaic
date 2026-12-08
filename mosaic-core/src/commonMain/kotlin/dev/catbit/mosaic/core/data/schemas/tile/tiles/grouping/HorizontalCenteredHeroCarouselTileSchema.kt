package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDisplayEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnLongPressEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPageChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Compose `HorizontalCenteredHeroCarousel` over [tiles], one item per child: a carousel whose focused item
 * is centered and large, flanked by a smaller item on each side. It is a separate tile from `Carousel`, which covers
 * the multi-browse and uncontained layouts.
 *
 * **Sizing:** [maxItemWidth] caps the width of the focused item in dp (unbounded when `null`) and
 * [minSmallItemWidth] and [maxSmallItemWidth] bound the shrunken side items in dp (the `CarouselDefaults` values
 * when `null`).
 *
 * **Layout:** [itemSpacing] and [contentPadding] are dp values (the padding is horizontal only) and
 * [userScrollEnabled] toggles manual swiping.
 *
 * **Item control:** like `Carousel`, the tile reacts to the pager scroll commands (to begin, to end, next, previous,
 * each optionally animated) addressed to its [id], with the item clamped to the valid range.
 *
 * **Triggers dispatched:**
 * - `OnDisplayEventTrigger` — fired once when the tile enters composition (keyed by tile id).
 * - `OnPageChangedEventTrigger` — fired whenever the current item changes (the initial item is skipped), once per
 *   direction the new item matches: `Direction.Any` always, `Direction.Start` on the first item, `Direction.End` on
 *   the last item and `Direction.Index(item)` for the new index.
 * - `OnLongPressEventTrigger` — fired when the carousel is long-pressed, but **only if** an `OnLongPress` event is
 *   declared on this tile. The tile fires no `OnClick`: a plain tap passes through.
 */
@Immutable
@Triggers(
    [
        OnDisplayEventTrigger::class,
        OnPageChangedEventTrigger::class,
        OnLongPressEventTrigger::class,
    ]
)
@Serializable
@SerialName("HorizontalCenteredHeroCarousel")
data class HorizontalCenteredHeroCarouselTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("maxItemWidth") val maxItemWidth: Int? = null,
    @SerialName("itemSpacing") val itemSpacing: Int = 0,
    @SerialName("contentPadding") val contentPadding: Int = 0,
    @SerialName("userScrollEnabled") val userScrollEnabled: Boolean = true,
    @SerialName("minSmallItemWidth") val minSmallItemWidth: Int? = null,
    @SerialName("maxSmallItemWidth") val maxSmallItemWidth: Int? = null
) : TileSchema
