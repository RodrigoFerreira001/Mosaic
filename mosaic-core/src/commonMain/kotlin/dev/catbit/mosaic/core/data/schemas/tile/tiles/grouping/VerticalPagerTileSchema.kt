package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDisplayEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnLongPressEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPageChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Compose `VerticalPager` over [tiles], one page per child, scrolling vertically. It is the vertical
 * counterpart of the `Pager` tile and takes the same parameters, with the axes swapped: [pageSize] chooses between
 * full-height pages ([PagerTileSchema.PageSizeSchema.Fill]) and fixed-height pages
 * ([PagerTileSchema.PageSizeSchema.Fixed], in dp); [pageSpacing] and [contentPadding] are dp values (the padding is
 * vertical only), and [beyondViewportPageCount] controls how many off-screen pages stay composed.
 *
 * **Alignment and scrolling:** [horizontalAlignment] aligns pages narrower than the pager along its cross axis
 * (`Alignment.CenterHorizontally` when `null`). [userScrollEnabled] `false` stops the user from swiping it while the
 * page commands addressed to its [id] still work (`true` when `null`). [reverseLayout] lays the pages out from the
 * end; the pager still starts at the first page (`false` when `null`).
 *
 * **Page control:** the tile reacts to the same scroll-to-begin, scroll-to-end, next-page and previous-page commands
 * addressed to its [id] as `Pager`, each optionally animated, with the page clamped to the valid range.
 *
 * **Triggers dispatched:**
 * - `OnDisplayEventTrigger` — fired once when the tile enters composition (keyed by tile id).
 * - `OnPageChangedEventTrigger` — fired whenever the settled current page changes (the initial page is skipped),
 *   once per direction the new page matches, exactly as `Pager` does: `Direction.Any` always, `Direction.Start` on the
 *   first page, `Direction.End` on the last page and `Direction.Index(page)` for the new index.
 * - `OnLongPressEventTrigger` — fired when the pager is long-pressed, but **only if** an `OnLongPress` event is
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
@SerialName("VerticalPager")
data class VerticalPagerTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("pageSize") val pageSize: PagerTileSchema.PageSizeSchema = PagerTileSchema.PageSizeSchema.Fill,
    @SerialName("pageSpacing") val pageSpacing: Int = 0,
    @SerialName("contentPadding") val contentPadding: Int = 0,
    @SerialName("beyondViewportPageCount") val beyondViewportPageCount: Int = 0,
    @SerialName("horizontalAlignment") val horizontalAlignment: AlignmentSchema.Horizontal? = null,
    @SerialName("userScrollEnabled") val userScrollEnabled: Boolean? = null,
    @SerialName("reverseLayout") val reverseLayout: Boolean? = null
) : TileSchema
