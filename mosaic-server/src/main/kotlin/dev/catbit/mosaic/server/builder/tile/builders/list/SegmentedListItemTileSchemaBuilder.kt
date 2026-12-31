package dev.catbit.mosaic.server.builder.tile.builders.list

import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.SegmentedListItemTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class SegmentedListItemTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val headline: TileSchemaBuilderScope.() -> Unit,
    private val overline: (TileSchemaBuilderScope.() -> Unit)?,
    private val supporting: (TileSchemaBuilderScope.() -> Unit)?,
    private val leading: (TileSchemaBuilderScope.() -> Unit)?,
    private val trailing: (TileSchemaBuilderScope.() -> Unit)?,
    private val shapes: ListItemShapesSchema,
    private val colors: ListItemColorsSchema?,
    private val elevation: ListItemElevationSchema?,
    private val enabled: Boolean?,
    private val selected: Boolean?,
    private val checked: Boolean?,
    private val verticalAlignment: AlignmentSchema.Vertical?,
    private val contentPadding: PaddingSchema?,
    private val onLongClickLabel: String?
) : TileSchemaBuilder<SegmentedListItemTileSchema>() {

    override fun build() = SegmentedListItemTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        headline = TileSchemaBuilderScope().apply(headline).build().lastOrNull()
            ?: throw IllegalArgumentException("SegmentedListItem requires a headline"),
        overline = overline?.let { TileSchemaBuilderScope().apply(it).build().lastOrNull() },
        supporting = supporting?.let { TileSchemaBuilderScope().apply(it).build().lastOrNull() },
        leading = leading?.let { TileSchemaBuilderScope().apply(it).build().lastOrNull() },
        trailing = trailing?.let { TileSchemaBuilderScope().apply(it).build().lastOrNull() },
        shapes = shapes,
        colors = colors,
        elevation = elevation,
        enabled = enabled,
        selected = selected,
        checked = checked,
        verticalAlignment = verticalAlignment,
        contentPadding = contentPadding,
        onLongClickLabel = onLongClickLabel
    )
}

/**
 * Renders a Material 3 `SegmentedListItem` with a [headline] and optional [overline], [supporting], [leading] and [trailing] parts, each filled with a tile
 * (the last tile of its block). A `SegmentedListItem` is a list row of a visually segmented group; [shapes] is required and gives the row its own corners. It is selectable with [selected], toggleable with [checked] (which wins over [selected]) and clickable otherwise, and a row with no event is a clickable one whose click does nothing. **Experimental in Material 3.**
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (`onClick`, `onLongPress`, `onCheck`, `onUncheck`, `onCheckChanged`).
 * @param style Layout/appearance modifiers (size, padding, background, etc).
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param shapes Shapes of the row built with `listItemShapes(...)`; required, each shape left out keeps the Compose default.
 * @param colors Color overrides built with `listItemColors(...)`; each color left out keeps the segmented Compose color. Defaults to none.
 * @param elevation Elevation overrides of the row built with `listItemElevation(...)`; each state left out keeps the Compose default. Defaults to none.
 * @param enabled `false` stops an interactive row from reacting and from firing its triggers. Defaults to `null`, which is `true`.
 * @param selected Makes the row selectable and sets its selected state. Defaults to `null`, which is not selectable.
 * @param checked Makes the row toggleable and sets its checked state; wins over [selected]. A data read gets it from the tile. Defaults to `null`, which is not toggleable and exposes nothing.
 * @param verticalAlignment How the parts are aligned vertically, any `alignVerticallyTo...()`. Defaults to `null`, which keeps the Compose default.
 * @param contentPadding Padding inside the row built with `paddingValues(...)`. Defaults to `null`, which keeps the Material 3 list item padding.
 * @param onLongClickLabel Accessibility label of the long-press action. Defaults to none.
 * @param overline Block that fills the overline slot above the headline. Only the last tile of the block is used. Defaults to none.
 * @param supporting Block that fills the supporting slot below the headline. Only the last tile of the block is used. Defaults to none.
 * @param leading Block that fills the leading slot at the start of the row. Only the last tile of the block is used. Defaults to none.
 * @param trailing Block that fills the trailing slot at the end of the row. Only the last tile of the block is used. Defaults to none.
 * @param headline Block that fills the headline slot; the last tile it adds is used and one is required.
 */
fun TileSchemaBuilderScope.SegmentedListItem(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    shapes: ListItemShapesSchema,
    colors: ListItemColorsSchema? = null,
    elevation: ListItemElevationSchema? = null,
    enabled: Boolean? = null,
    selected: Boolean? = null,
    checked: Boolean? = null,
    verticalAlignment: AlignmentSchema.Vertical? = null,
    contentPadding: PaddingSchema? = null,
    onLongClickLabel: String? = null,
    overline: (TileSchemaBuilderScope.() -> Unit)? = null,
    supporting: (TileSchemaBuilderScope.() -> Unit)? = null,
    leading: (TileSchemaBuilderScope.() -> Unit)? = null,
    trailing: (TileSchemaBuilderScope.() -> Unit)? = null,
    headline: TileSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        SegmentedListItemTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            headline = headline,
            overline = overline,
            supporting = supporting,
            leading = leading,
            trailing = trailing,
            shapes = shapes,
            colors = colors,
            elevation = elevation,
            enabled = enabled,
            selected = selected,
            checked = checked,
            verticalAlignment = verticalAlignment,
            contentPadding = contentPadding,
            onLongClickLabel = onLongClickLabel
        )
    )
}
