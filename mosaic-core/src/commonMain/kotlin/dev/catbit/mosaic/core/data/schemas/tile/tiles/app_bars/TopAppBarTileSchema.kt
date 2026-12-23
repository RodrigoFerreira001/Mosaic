package dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars

import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TopAppBarColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Material 3 top app bar. [barStyle] picks the composable:
 * [TopAppBarStyle.DEFAULT] → `TopAppBar`, [TopAppBarStyle.CENTER_ALIGNED] →
 * `CenterAlignedTopAppBar`, [TopAppBarStyle.MEDIUM] → `MediumTopAppBar`,
 * [TopAppBarStyle.LARGE] → `LargeTopAppBar`.
 *
 * **Slots:** [title] is rendered in the title slot (any tile, most often a `SimpleText`),
 * [navigationIcon] in the leading slot, and [actions] in the trailing slot, laid out inside a
 * `RowScope`. Both [navigationIcon] and [actions] are optional and render as empty slots when
 * omitted. Each action can use a horizontal weight and a vertical align.
 *
 * **Appearance:** every field below is optional and, when `null`, keeps the Compose default of the [barStyle].
 * [colors] is applied over the defaults of the bar, so a color left out keeps its default (including the scrolled
 * container color). [containerInsets] are the bar's own window insets: the bar's background extends under the
 * system area and its content sits below it, unlike `style.windowInsets`, which pads outside the tile. [expandedHeight]
 * is the bar's height in dp when expanded; [collapsedHeight] its height in dp when collapsed.
 *
 * **What each style takes:** [collapsedHeight] only the [TopAppBarStyle.MEDIUM] and [TopAppBarStyle.LARGE] bars;
 * [contentPadding] only the [TopAppBarStyle.DEFAULT] and [TopAppBarStyle.CENTER_ALIGNED] bars; [subtitle] and
 * [titleHorizontalAlignment] only the [TopAppBarStyle.DEFAULT] bar. A field the style does not take is ignored.
 * [subtitle] (a tile drawn under the title) and [titleHorizontalAlignment] use the Material 3 Expressive overload of
 * `TopAppBar`, which is experimental in the version in use and may change with it.
 *
 * **Scrolling:** [scrollBehavior] makes the bar react to the vertical scrolling of the content of its screen:
 * [TopAppBarScrollBehaviorSchema.PINNED] keeps it in place and applies its scrolled container color,
 * [TopAppBarScrollBehaviorSchema.ENTER_ALWAYS] hides it on scroll down and shows it on scroll up, and
 * [TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED] collapses the [TopAppBarStyle.MEDIUM] and
 * [TopAppBarStyle.LARGE] bars to their collapsed height. The screen drives it through the scroll of any vertical
 * scrollable tile it holds, with no field on that tile; with several bars that set it, the last composed wins.
 * Without it the bar does not react to scrolling.
 *
 * **Triggers dispatched:** none. The bar itself emits no trigger and is not clickable, so any
 * `events` declared on it are never fired — wire events on the slot tiles (typically
 * `IconButton`s) instead.
 */
@Immutable
@Triggers([])
@Serializable
@SerialName("TopAppBar")
data class TopAppBarTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("title") val title: TileSchema,
    @SerialName("navigationIcon") val navigationIcon: TileSchema? = null,
    @SerialName("actions") val actions: SerializableImmutableList<TileSchema>? = null,
    @SerialName("barStyle") val barStyle: TopAppBarStyle = TopAppBarStyle.DEFAULT,
    @SerialName("colors") val colors: TopAppBarColorsSchema? = null,
    @SerialName("containerInsets") val containerInsets: WindowInsetsSchema? = null,
    @SerialName("expandedHeight") val expandedHeight: Int? = null,
    @SerialName("collapsedHeight") val collapsedHeight: Int? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null,
    @SerialName("subtitle") val subtitle: TileSchema? = null,
    @SerialName("titleHorizontalAlignment") val titleHorizontalAlignment: AlignmentSchema.Horizontal? = null,
    @SerialName("scrollBehavior") val scrollBehavior: TopAppBarScrollBehaviorSchema? = null
) : TileSchema {

    enum class TopAppBarStyle {
        DEFAULT, CENTER_ALIGNED, MEDIUM, LARGE
    }

    @Serializable
    enum class TopAppBarScrollBehaviorSchema {
        @SerialName("pinned") PINNED,
        @SerialName("enter_always") ENTER_ALWAYS,
        @SerialName("exit_until_collapsed") EXIT_UNTIL_COLLAPSED
    }
}
