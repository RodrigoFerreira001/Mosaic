package dev.catbit.mosaic.server.builder.tile.builders.search

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.ExpandedFullScreenSearchBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.SearchBarTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class ExpandedFullScreenSearchBarTileSchemaBuilder(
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
    private val containerColor: ColorSchema?,
    private val dividerColor: ColorSchema?,
    private val tonalElevation: ElevationSchema?,
    private val shadowElevation: ElevationSchema?,
    private val suggestions: (TileSchemaBuilderScope.() -> Unit)?,
    private val expanded: Boolean?,
    private val enabled: Boolean?,
    private val collapsedShape: ShapeSchema?,
    private val dismissOnBackPress: Boolean?,
    private val dismissOnClickOutside: Boolean?
) : TileSchemaBuilder<ExpandedFullScreenSearchBarTileSchema>() {

    override fun build() = ExpandedFullScreenSearchBarTileSchema(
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
        containerColor = containerColor,
        dividerColor = dividerColor,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
        suggestions = suggestions?.let { TileSchemaBuilderScope().apply(it).build().toImmutableList() },
        expanded = expanded,
        enabled = enabled,
        collapsedShape = collapsedShape,
        dismissOnBackPress = dismissOnBackPress,
        dismissOnClickOutside = dismissOnClickOutside
    )
}

/**
 * Declares a `ExpandedFullScreenSearchBar` tile: a native Material 3 search bar. Takes the content parameters of `SearchBar` (query,
 * placeholder, icons, suggestions, expanded) with the appearance parameters of Compose's search bar component.
 *
 * @param query Text in the input. Defaults to empty; typing keeps it in the client.
 * @param placeholder Text shown while the query is empty. Defaults to none.
 * @param leadingIcon Declares the tile drawn in the leading slot. Only the last tile of the block is used. Defaults to none.
 * @param trailingIcon Declares the tile drawn in the trailing slot while the query is empty. Only the last tile of the block is used. Defaults to none.
 * @param clearIconStyle Glyph style of the clear button; see `outlinedSearchBarClearIcon`. Defaults to outlined.
 * @param containerColor Container color. Defaults to the Compose default.
 * @param dividerColor Divider color between input and panel. Defaults to the Compose default.
 * @param tonalElevation Tonal elevation. Defaults to the Compose default.
 * @param shadowElevation Shadow elevation. Defaults to the Compose default.
 * @param suggestions Declares the tiles shown in the expanded panel. Defaults to none.
 * @param expanded Whether the panel is open. Defaults to `null`, which is `false`.
 * @param enabled `false` disables the input. Defaults to `null`, which is `true`.
 * @param collapsedShape Shape of the collapsed bar. Defaults to `SearchBarDefaults.inputFieldShape`.
 * @param dismissOnBackPress `false` keeps the expanded surface on Back. Defaults to `null`, which is `true`.
 * @param dismissOnClickOutside passed to the dialog, but it changes nothing: the expanded surface covers the screen, so no tap is outside it. Defaults to `null`, which is `true`.
 */
fun TileSchemaBuilderScope.ExpandedFullScreenSearchBar(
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
    containerColor: ColorSchema? = null,
    dividerColor: ColorSchema? = null,
    tonalElevation: ElevationSchema? = null,
    shadowElevation: ElevationSchema? = null,
    suggestions: (TileSchemaBuilderScope.() -> Unit)? = null,
    expanded: Boolean? = null,
    enabled: Boolean? = null,
    collapsedShape: ShapeSchema? = null,
    dismissOnBackPress: Boolean? = null,
    dismissOnClickOutside: Boolean? = null
) {
    addBuilder(
        ExpandedFullScreenSearchBarTileSchemaBuilder(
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
            containerColor = containerColor,
            dividerColor = dividerColor,
            tonalElevation = tonalElevation,
            shadowElevation = shadowElevation,
            suggestions = suggestions,
            expanded = expanded,
            enabled = enabled,
            collapsedShape = collapsedShape,
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = dismissOnClickOutside
        )
    )
}
