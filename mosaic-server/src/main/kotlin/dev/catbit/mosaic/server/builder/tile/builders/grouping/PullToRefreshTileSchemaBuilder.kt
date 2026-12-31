package dev.catbit.mosaic.server.builder.tile.builders.grouping

import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PullToRefreshTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class PullToRefreshTileSchemaBuilder(
    private val id: String,
    private val tiles: TileSchemaBuilderScope.() -> Unit,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val isRefreshing: Boolean,
    private val enabled: Boolean?,
    private val threshold: Int?,
    private val contentAlignment: AlignmentSchema.TwoDimensional?,
    private val indicator: (TileSchemaBuilderScope.() -> Unit)?
) : TileSchemaBuilder<PullToRefreshTileSchema>() {

    override fun build() = PullToRefreshTileSchema(
        id = id,
        tiles = TileSchemaBuilderScope().apply(tiles).build(),
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        isRefreshing = isRefreshing,
        enabled = enabled,
        threshold = threshold,
        contentAlignment = contentAlignment,
        indicator = indicator?.let { TileSchemaBuilderScope().apply(it).build().lastOrNull() }
    )
}

/**
 * Renders a Material 3 pull-to-refresh container wrapping [tiles], showing the refresh indicator
 * while [isRefreshing] is `true`. Pulling flips [isRefreshing] to `true` locally on the client
 * (no round trip needed for the spinner to appear) and dispatches `onPull` — hook the refresh
 * work to that trigger. Stopping the indicator is the server's job: chain a
 * `StopRefreshingEventSchema` pointing at this tile's [id] onto the end of the refresh flow, on
 * both the success and failure branch, otherwise it keeps spinning. Children are laid out with
 * `Box` semantics and a child can use `style { align(...) }`; put a scrollable tile inside for the gesture to
 * feel natural. Dispatches `onDisplay` once when composed.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (`onDisplay`, `onPull`).
 * @param style Layout/appearance modifiers (size, padding, background, etc).
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param isRefreshing Whether the refresh indicator is currently shown.
 * @param enabled `false` turns the pull gesture off, so `onPull` never fires. Defaults to `null`, which is `true`.
 * @param threshold Distance in dp the indicator must be pulled before the refresh starts; the finger moves about twice that. Defaults to `null`, which is the Material 3 default.
 * @param contentAlignment Alignment of [tiles] inside the container, built with `alignTo…()`. Defaults to `null`, which is the top start.
 * @param indicator Tile drawn at the top center instead of the default spinner while refreshing; it gets no pull progress, so use a static or self-animated tile. Only the last tile of the block is used. Defaults to none.
 * @param tiles Child tiles wrapped by the pull-to-refresh container; the trailing lambda.
 */
fun TileSchemaBuilderScope.PullToRefresh(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    isRefreshing: Boolean = false,
    enabled: Boolean? = null,
    threshold: Int? = null,
    contentAlignment: AlignmentSchema.TwoDimensional? = null,
    indicator: (TileSchemaBuilderScope.() -> Unit)? = null,
    tiles: TileSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        PullToRefreshTileSchemaBuilder(
            id = id,
            tiles = tiles,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            isRefreshing = isRefreshing,
            enabled = enabled,
            threshold = threshold,
            contentAlignment = contentAlignment,
            indicator = indicator
        )
    )
}
