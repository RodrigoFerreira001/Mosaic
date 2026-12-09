package dev.catbit.mosaic.server.builder.tile.builders.navigation

import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationBarItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationBarTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.GenericBuilder
import dev.catbit.mosaic.server.builder.GenericBuilderScope
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class NavigationBarTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val items: NavigationBarItemSchemaBuilderScope.() -> Unit,
    private val selectedItemId: String,
    private val containerColor: ColorSchema?,
    private val contentColor: ColorSchema?,
    private val tonalElevation: ElevationSchema?,
    private val containerInsets: WindowInsetsSchema?,
    private val colors: NavigationBarItemColorsSchema?,
    private val alwaysShowLabel: Boolean?
) : TileSchemaBuilder<NavigationBarTileSchema>() {

    override fun build() = NavigationBarTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        items = NavigationBarItemSchemaBuilderScope().apply(items).build(),
        selectedItemId = selectedItemId,
        containerColor = containerColor,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        containerInsets = containerInsets,
        colors = colors,
        alwaysShowLabel = alwaysShowLabel
    )
}

/**
 * Renders a Material 3 navigation bar with one entry per item declared via [items] (built with
 * `item`). An item is selected when its id equals [selectedItemId]; the selected item's icon is
 * drawn in its filled variant, the others outlined, and its label is centered under the icon (or
 * omitted when not given). Tapping an item flips [selectedItemId] locally on the client (no
 * server round trip needed for the highlight to move) — tapping the already-selected item still
 * fires everything again. The bar itself is not clickable and fires no display trigger; it only
 * tracks the selected item, so performing the actual navigation is up to the events wired to the
 * item clicks. Dispatches `onNavigationBarItemClick(itemId)` when an item is tapped, so events
 * can be wired per item.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (e.g. `onNavigationBarItemClick`).
 * @param style Layout/appearance modifiers (size, padding, background, etc).
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param selectedItemId Id of the currently selected item.
 * @param containerColor Color of the bar. Defaults to `null`, which keeps the Material 3 default.
 * @param contentColor Color of the bar's content. Defaults to `null`, which follows [containerColor].
 * @param tonalElevation Elevation of the bar built with `elevation(...)`. Defaults to the Material 3 default.
 * @param containerInsets The bar's own window insets, built with `containerInsets…()` (e.g. `containerInsetsNavigationBar()`): the background extends under the system area. Not `style { windowInsets(...) }`, which pads outside the tile. Defaults to the default insets.
 * @param colors Color overrides for every item built with `navigationBarItemColors(...)`; each color left out keeps the default. Defaults to none.
 * @param alwaysShowLabel `true` shows every item's label, `false` only the selected item's. Defaults to `null`, which is `true`.
 * @param items Bar entries, declared with `item`.
 */
fun TileSchemaBuilderScope.NavigationBar(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    selectedItemId: String,
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    tonalElevation: ElevationSchema? = null,
    containerInsets: WindowInsetsSchema? = null,
    colors: NavigationBarItemColorsSchema? = null,
    alwaysShowLabel: Boolean? = null,
    items: NavigationBarItemSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        NavigationBarTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            items = items,
            selectedItemId = selectedItemId,
            containerColor = containerColor,
            contentColor = contentColor,
            tonalElevation = tonalElevation,
            containerInsets = containerInsets,
            colors = colors,
            alwaysShowLabel = alwaysShowLabel
        )
    )
}

class NavigationBarItemSchemaBuilder(
    private val id: String,
    private val icon: IconSchema,
    private val label: String? = null,
    private val enabled: Boolean? = null,
    private val badgeText: String? = null,
    private val selectedIcon: IconSchema? = null,
    private val screenId: String? = null,
    private val navigatorId: String? = null
) : GenericBuilder<NavigationBarTileSchema.NavigationBarItem>() {

    override fun build() = NavigationBarTileSchema.NavigationBarItem(
        id = id,
        icon = icon,
        label = label,
        enabled = enabled,
        badgeText = badgeText,
        selectedIcon = selectedIcon,
        screenId = screenId,
        navigatorId = navigatorId
    )
}

class NavigationBarItemSchemaBuilderScope :
    GenericBuilderScope<NavigationBarTileSchema.NavigationBarItem, NavigationBarItemSchemaBuilder>() {

    /**
     * Declares one entry of a `NavigationBar`.
     *
     * @param id Identifier matched against `selectedItemId` and carried by `onNavigationBarItemClick` when this item is tapped.
     * @param icon Icon shown for this item, drawn filled when selected and outlined otherwise.
     * @param label Text shown centered under the icon. Defaults to none (icon only).
     * @param enabled `false` turns the item off: it fires no click trigger and does not change the selection. Defaults to `null`, which is `true`.
     * @param badgeText Badge on the icon: `null` none, an empty string the small dot, any other value as the badge's text. Defaults to none.
     * @param selectedIcon Icon drawn instead of [icon] while the item is selected. Defaults to `null`, which draws [icon] filled.
     * @param screenId Screen this item stands for. When set, the item is selected while that screen is on top of [navigatorId]'s back stack, so the highlight follows deep links, the address bar and back navigation. Defaults to `null`: the item is selected only through `selectedItemId`.
     * @param navigatorId Navigator whose top screen is compared with [screenId]. Defaults to `null`, which is `root`.
     */
    fun item(
        id: String,
        icon: IconSchema,
        label: String? = null,
        enabled: Boolean? = null,
        badgeText: String? = null,
        selectedIcon: IconSchema? = null,
        screenId: String? = null,
        navigatorId: String? = null
    ) {
        addBuilder(
            NavigationBarItemSchemaBuilder(
                id = id,
                icon = icon,
                label = label,
                enabled = enabled,
                badgeText = badgeText,
                selectedIcon = selectedIcon,
                screenId = screenId,
                navigatorId = navigatorId
            )
        )
    }
}
