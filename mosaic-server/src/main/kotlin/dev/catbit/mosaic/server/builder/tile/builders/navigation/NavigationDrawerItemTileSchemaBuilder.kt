package dev.catbit.mosaic.server.builder.tile.builders.navigation

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationDrawerItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationDrawerItemTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class NavigationDrawerItemTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val label: String,
    private val selected: Boolean,
    private val icon: IconSchema?,
    private val badge: (TileSchemaBuilderScope.() -> Unit)?,
    private val shape: ShapeSchema?,
    private val colors: NavigationDrawerItemColorsSchema?,
    private val screenId: String?,
    private val navigatorId: String?
) : TileSchemaBuilder<NavigationDrawerItemTileSchema>() {

    override fun build() = NavigationDrawerItemTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        label = label,
        selected = selected,
        icon = icon,
        badge = badge?.let { TileSchemaBuilderScope().apply(it).build().lastOrNull() },
        shape = shape,
        colors = colors,
        screenId = screenId,
        navigatorId = navigatorId
    )
}

/**
 * Declares a `NavigationDrawerItem` tile: a destination of a navigation drawer.
 *
 * @param label Text of the item.
 * @param selected Whether the item is drawn selected. The server drives it; a tap fires `onClick`.
 * @param icon Icon drawn before the label. Defaults to none.
 * @param badge Declares the tile drawn as the badge at the end. Only the last tile of the block is used. Defaults to none.
 * @param shape Shape of the item and its selection indicator. Defaults to the Compose indicator shape.
 * @param colors Color overrides; see `navigationDrawerItemColors`. Defaults to the Compose colors.
 * @param screenId Screen this item stands for. When set, the item is selected while that screen is on top of [navigatorId]'s back stack, whatever [selected] says. Defaults to `null`: only [selected] applies.
 * @param navigatorId Navigator whose top screen is compared with [screenId]. Defaults to `null`, which is `root`.
 */
fun TileSchemaBuilderScope.NavigationDrawerItem(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    label: String,
    selected: Boolean,
    icon: IconSchema? = null,
    badge: (TileSchemaBuilderScope.() -> Unit)? = null,
    shape: ShapeSchema? = null,
    colors: NavigationDrawerItemColorsSchema? = null,
    screenId: String? = null,
    navigatorId: String? = null
) {
    addBuilder(
        NavigationDrawerItemTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            label = label,
            selected = selected,
            icon = icon,
            badge = badge,
            shape = shape,
            colors = colors,
            screenId = screenId,
            navigatorId = navigatorId
        )
    )
}
