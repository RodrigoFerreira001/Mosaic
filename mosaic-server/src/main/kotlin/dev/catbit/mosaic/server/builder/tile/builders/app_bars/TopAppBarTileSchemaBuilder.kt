package dev.catbit.mosaic.server.builder.tile.builders.app_bars

import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TopAppBarColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class TopAppBarTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val title: TileSchemaBuilderScope.() -> Unit,
    private val navigationIcon: (TileSchemaBuilderScope.() -> Unit)?,
    private val actions: (TileSchemaBuilderScope.() -> Unit)?,
    private val barStyle: TopAppBarTileSchema.TopAppBarStyle,
    private val colors: TopAppBarColorsSchema?,
    private val containerInsets: WindowInsetsSchema?,
    private val expandedHeight: Int?,
    private val collapsedHeight: Int?,
    private val contentPadding: PaddingSchema?,
    private val subtitle: (TileSchemaBuilderScope.() -> Unit)?,
    private val titleHorizontalAlignment: AlignmentSchema.Horizontal?,
    private val scrollBehavior: TopAppBarTileSchema.TopAppBarScrollBehaviorSchema?
) : TileSchemaBuilder<TopAppBarTileSchema>() {

    override fun build() = TopAppBarTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        title = TileSchemaBuilderScope().apply(title).build().lastOrNull()
            ?: throw IllegalArgumentException("TopAppBar requires at least one title"),
        navigationIcon = navigationIcon?.let { TileSchemaBuilderScope().apply(it).build().lastOrNull() },
        actions = actions?.let { TileSchemaBuilderScope().apply(it).build() },
        barStyle = barStyle,
        colors = colors,
        containerInsets = containerInsets,
        expandedHeight = expandedHeight,
        collapsedHeight = collapsedHeight,
        contentPadding = contentPadding,
        subtitle = subtitle?.let { TileSchemaBuilderScope().apply(it).build().lastOrNull() },
        titleHorizontalAlignment = titleHorizontalAlignment,
        scrollBehavior = scrollBehavior
    )
}

/**
 * Renders a Material 3 top app bar. [barStyle] picks the visual variant — default, center
 * aligned, medium or large. [title] fills the title slot, [navigationIcon] the leading slot
 * and [actions] the trailing slot; the latter two render as empty slots when omitted. The bar
 * itself dispatches no triggers and is not clickable — wire events on the slot tiles (typically
 * `IconButton`s) instead.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile. Never fired, since the bar dispatches no triggers.
 * @param style Layout/appearance modifiers (size, padding, background, etc).
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param navigationIcon Tile rendered in the leading slot (typically an `IconButton`). Only the last tile of the block is used. Defaults to none.
 * @param actions Tiles rendered in the trailing slot. Defaults to none.
 * @param barStyle Visual variant of the bar — [defaultTopAppBar], [centerAlignedTopAppBar], [mediumTopAppBar] or [largeTopAppBar]. Defaults to default.
 * @param colors Color overrides built with `topAppBarColors(...)`; each color left out keeps the default of the bar. Defaults to none.
 * @param containerInsets The bar's own window insets, built with `containerInsetsStatusBar()` and the like: the background extends under the system area and the content sits below it. Not `style { windowInsets(...) }`, which pads outside the tile. Defaults to the bar's default insets.
 * @param expandedHeight Height of the expanded bar in dp. Defaults to the bar's default.
 * @param collapsedHeight Height of the collapsed bar in dp; only the medium and large bars take it, others ignore it. Defaults to the bar's default.
 * @param contentPadding Padding around the bar's content built with `paddingValues(...)`; only the default and center-aligned bars take it. Defaults to the bar's default.
 * @param subtitle Tile drawn under the title; only the default bar takes it, and it uses the Material 3 Expressive overload, which is experimental. Only the last tile of the block is used. Defaults to none.
 * @param titleHorizontalAlignment Horizontal alignment of the title, `alignHorizontallyTo…()`; only the default bar takes it, and it uses the Material 3 Expressive overload, which is experimental. Defaults to the start.
 * @param scrollBehavior How the bar reacts to the vertical scrolling of the screen's content: [pinnedScrollBehavior], [enterAlwaysScrollBehavior] or [exitUntilCollapsedScrollBehavior]. Defaults to none, so the bar does not react. With several bars that set it, the last wins.
 * @param title Tile rendered in the title slot (most often a `SimpleText`). Only the last tile of the block is used; required.
 */
fun TileSchemaBuilderScope.TopAppBar(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    navigationIcon: (TileSchemaBuilderScope.() -> Unit)? = null,
    actions: (TileSchemaBuilderScope.() -> Unit)? = null,
    barStyle: TopAppBarTileSchema.TopAppBarStyle = defaultTopAppBar(),
    colors: TopAppBarColorsSchema? = null,
    containerInsets: WindowInsetsSchema? = null,
    expandedHeight: Int? = null,
    collapsedHeight: Int? = null,
    contentPadding: PaddingSchema? = null,
    subtitle: (TileSchemaBuilderScope.() -> Unit)? = null,
    titleHorizontalAlignment: AlignmentSchema.Horizontal? = null,
    scrollBehavior: TopAppBarTileSchema.TopAppBarScrollBehaviorSchema? = null,
    title: TileSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        TopAppBarTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            title = title,
            navigationIcon = navigationIcon,
            actions = actions,
            barStyle = barStyle,
            colors = colors,
            containerInsets = containerInsets,
            expandedHeight = expandedHeight,
            collapsedHeight = collapsedHeight,
            contentPadding = contentPadding,
            subtitle = subtitle,
            titleHorizontalAlignment = titleHorizontalAlignment,
            scrollBehavior = scrollBehavior
        )
    )
}

/** Default top app bar variant — leading-aligned title. */
fun defaultTopAppBar() = TopAppBarTileSchema.TopAppBarStyle.DEFAULT

/** Center-aligned top app bar variant — title centered in the bar. */
fun centerAlignedTopAppBar() = TopAppBarTileSchema.TopAppBarStyle.CENTER_ALIGNED

/** Medium top app bar variant — taller bar with a larger title. */
fun mediumTopAppBar() = TopAppBarTileSchema.TopAppBarStyle.MEDIUM

/** Large top app bar variant — tallest bar with the largest title. */
fun largeTopAppBar() = TopAppBarTileSchema.TopAppBarStyle.LARGE

/** The bar stays in place while content scrolls and takes its scrolled container color. */
fun pinnedScrollBehavior() = TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.PINNED

/** The bar hides on scroll down and shows on scroll up. */
fun enterAlwaysScrollBehavior() = TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.ENTER_ALWAYS

/** The bar collapses to its collapsed height on scroll; meant for the medium and large bars. */
fun exitUntilCollapsedScrollBehavior() = TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED
