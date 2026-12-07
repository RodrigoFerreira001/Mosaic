package dev.catbit.mosaic.server.builder.tile.builders.image

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class IconTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val icon: IconSchema,
    private val contentDescription: String?,
    private val badge: (TileSchemaBuilderScope.() -> Unit)?
) : TileSchemaBuilder<IconTileSchema>() {

    override fun build() = IconTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        icon = icon,
        contentDescription = contentDescription,
        badge = badge?.let { TileSchemaBuilderScope().apply(it).build().lastOrNull() }
    )
}

/**
 * Renders a single Material Symbol described by [icon], honouring its name, color, size and
 * style. This is the standalone icon tile — its `style` is applied to the icon's own layout
 * node. Dispatches `onClick` on a tap and `onLongPress` on a long press, and only when an event
 * for the trigger is declared — a tile with neither is not clickable. Set [contentDescription]
 * when the tile is made tappable. Use `IconButton` for a tappable icon with the Material button
 * styling.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (`onClick`, `onLongPress`).
 * @param style Layout/appearance modifiers (size, padding, background, etc). Defaults to wrapping its content.
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param icon Material Symbol rendered by this tile.
 * @param contentDescription Text assistive technology reads for the icon. Defaults to none.
 * @param badge Tile (typically a `Badge`) drawn at the top end of the icon, overlapping it without enlarging the tile; only the last tile of the block is used. Defaults to none.
 */
fun TileSchemaBuilderScope.Icon(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {
        size(
            width = wrapHorizontally(),
            height = wrapVertically()
        )
    },
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    icon: IconSchema,
    contentDescription: String? = null,
    badge: (TileSchemaBuilderScope.() -> Unit)? = null
) {
    addBuilder(
        IconTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            icon = icon,
            contentDescription = contentDescription,
            badge = badge
        )
    )
}