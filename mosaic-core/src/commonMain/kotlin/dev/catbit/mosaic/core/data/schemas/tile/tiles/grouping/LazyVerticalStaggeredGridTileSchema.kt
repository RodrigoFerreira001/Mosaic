package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDisplayEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnLongPressEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.GridCellsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Compose `LazyVerticalStaggeredGrid`; items keep their own height, so columns are not aligned in rows, and [columns] divides its width. Only the visible children of [tiles] are composed, and each child is laid out in a cell of
 * [columns] ([GridCellsSchema.Fixed], [GridCellsSchema.Adaptive] or [GridCellsSchema.FixedSize]).
 *
 * **Layout:** [contentPadding] pads the content, [verticalSpacing] and [horizontalSpacing] are the gaps between
 * cells in dp (none when `null`), [reverseLayout] lays the items out from the end, where they stay when they do not
 * fill the grid (`false` when `null`) and
 * [userScrollEnabled] `false` stops the user from scrolling it (`true` when `null`).
 *
 * **Filtering:** when [filterChildrenByTerm] is set, only children whose own `searchableTerms` contain it
 * (case-insensitive) are shown; a child without `searchableTerms` is hidden while the filter is active.
 *
 * **Triggers dispatched:**
 * - `OnDisplayEventTrigger` — fired once when the tile enters composition (keyed by tile id).
 * - `OnClickEventTrigger` — fired when the grid itself is tapped, but **only if** an `OnClick` event is declared on
 *   this tile.
 * - `OnLongPressEventTrigger` — fired when the grid is long-pressed, but **only if** an `OnLongPress` event is
 *   declared on this tile.
 *
 * **Notes:** unlike `LazyColumn` and `LazyRow`, the grids have no scroll threshold, scroll direction triggers or scroll
 * commands: Mosaic's pagination helpers observe a `LazyListState`, which grids do not have.
 */
@Immutable
@Triggers(
    [
        OnDisplayEventTrigger::class,
        OnClickEventTrigger::class,
        OnLongPressEventTrigger::class,
    ]
)
@Serializable
@SerialName("LazyVerticalStaggeredGrid")
data class LazyVerticalStaggeredGridTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("columns") val columns: GridCellsSchema,
    @SerialName("filterChildrenByTerm") val filterChildrenByTerm: String? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null,
    @SerialName("verticalSpacing") val verticalSpacing: Int? = null,
    @SerialName("horizontalSpacing") val horizontalSpacing: Int? = null,
    @SerialName("reverseLayout") val reverseLayout: Boolean? = null,
    @SerialName("userScrollEnabled") val userScrollEnabled: Boolean? = null
) : TileSchema
