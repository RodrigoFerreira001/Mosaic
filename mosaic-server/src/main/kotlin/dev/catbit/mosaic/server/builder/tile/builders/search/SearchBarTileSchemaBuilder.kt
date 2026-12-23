package dev.catbit.mosaic.server.builder.tile.builders.search

import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.SearchBarTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class SearchBarTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val query: String,
    private val placeholder: String?,
    private val leadingIcon: (TileSchemaBuilderScope.() -> Unit)?,
    private val trailingIcon: (TileSchemaBuilderScope.() -> Unit)?,
    private val clearIconStyle: SearchBarTileSchema.Style,
    private val shape: ShapeSchema?,
    private val containerColor: ColorSchema?,
    private val contentColor: ColorSchema?,
    private val tonalElevation: ElevationSchema?,
    private val shadowElevation: ElevationSchema?,
    private val border: BorderStrokeSchema?,
    private val suggestions: (TileSchemaBuilderScope.() -> Unit)?,
    private val expanded: Boolean?
) : TileSchemaBuilder<SearchBarTileSchema>() {

    override fun build() = SearchBarTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        query = query,
        placeholder = placeholder,
        leadingIcon = leadingIcon?.let { TileSchemaBuilderScope().apply(it).build().lastOrNull() },
        trailingIcon = trailingIcon?.let { TileSchemaBuilderScope().apply(it).build().lastOrNull() },
        clearIconStyle = clearIconStyle,
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
        border = border,
        suggestions = suggestions?.let { TileSchemaBuilderScope().apply(it).build().toImmutableList() },
        expanded = expanded
    )
}

/**
 * Renders a Material search field showing [query], with [placeholder] shown when
 * empty. The keyboard's IME action is always "Search". [leadingIcon] is an arbitrary tile
 * rendered in the leading slot. The trailing slot is shared: while [query] is empty it shows
 * [trailingIcon] (if any); as soon as [query] has text it cross-fades to a built-in clear icon
 * button, so a custom trailing icon is never visible at the same time as the clear button. Typing
 * and pressing clear update the query locally on the client (no server round trip needed for the
 * text to change). With [suggestions] it also shows a docked dropdown of tiles directly under the
 * field while [expanded] is `true`: focusing the field expands it, and running a search, tapping outside or
 * pressing Back collapses it. Dispatches `onQueryChanged` (carrying the new text) on every keystroke
 * and also when clear is pressed (with an empty string); `onQueryCleared` when the clear button
 * is pressed, right before the query-changed trigger; and `onSearch` (carrying the current
 * [query]) when the IME "Search" action is pressed; `onSearchBarExpand` and `onSearchBarCollapse` once each time
 * the dropdown opens or closes, only when an event for them is declared.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (`onQueryChanged`, `onQueryCleared`, `onSearch`).
 * @param style Layout/appearance modifiers (size, padding, background, etc).
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param query Current text shown in the field. Defaults to empty.
 * @param placeholder Text shown when the field is empty. Defaults to none.
 * @param leadingIcon Tile rendered in the leading slot. Only the last tile of the block is used. Defaults to none.
 * @param trailingIcon Tile rendered in the trailing slot while [query] is empty; replaced by a clear button once it has text. Only the last tile of the block is used. Defaults to none.
 * @param clearIconStyle Glyph style variant of the built-in `clear` icon — outlined, rounded, or sharp. Defaults to outlined.
 * @param shape Shape of the field's surface and of the dropdown, any shape schema. Defaults to `null`, which keeps the extra-large theme shape.
 * @param containerColor Color of the surface. Defaults to `null`, which keeps the `surfaceContainerHigh` color.
 * @param contentColor Color of the typed text, the placeholder, the icons and the suggestions. Defaults to `null`, which uses the color that goes with a theme [containerColor] and, on any other color, the theme's default text colors.
 * @param tonalElevation Tonal elevation of the surface built with `elevation(...)`. Defaults to none.
 * @param shadowElevation Shadow elevation of the surface built with `elevation(...)`. Defaults to none.
 * @param border The surface's border built with `borderStroke(...)`. Defaults to none.
 * @param suggestions Tiles drawn in a dropdown under the field while [expanded] is `true`; they are child tiles findable by id. Defaults to none, which never draws the dropdown.
 * @param expanded Whether the dropdown starts open. Defaults to `null`, which is closed.
 */
fun TileSchemaBuilderScope.SearchBar(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    query: String = "",
    placeholder: String? = null,
    leadingIcon: (TileSchemaBuilderScope.() -> Unit)? = null,
    trailingIcon: (TileSchemaBuilderScope.() -> Unit)? = null,
    clearIconStyle: SearchBarTileSchema.Style = outlinedSearchBarClearIcon(),
    shape: ShapeSchema? = null,
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    tonalElevation: ElevationSchema? = null,
    shadowElevation: ElevationSchema? = null,
    border: BorderStrokeSchema? = null,
    suggestions: (TileSchemaBuilderScope.() -> Unit)? = null,
    expanded: Boolean? = null
) {
    addBuilder(
        SearchBarTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            query = query,
            placeholder = placeholder,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            clearIconStyle = clearIconStyle,
            shape = shape,
            containerColor = containerColor,
            contentColor = contentColor,
            tonalElevation = tonalElevation,
            shadowElevation = shadowElevation,
            border = border,
            suggestions = suggestions,
            expanded = expanded
        )
    )
}

/** Outlined glyph style for the search bar's built-in clear icon. */
fun outlinedSearchBarClearIcon() = SearchBarTileSchema.Style.OUTLINED

/** Rounded glyph style for the search bar's built-in clear icon. */
fun roundedSearchBarClearIcon() = SearchBarTileSchema.Style.ROUNDED

/** Sharp glyph style for the search bar's built-in clear icon. */
fun sharpSearchBarClearIcon() = SearchBarTileSchema.Style.SHARP
