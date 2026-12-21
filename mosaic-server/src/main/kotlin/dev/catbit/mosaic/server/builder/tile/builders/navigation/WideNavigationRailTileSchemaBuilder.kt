package dev.catbit.mosaic.server.builder.tile.builders.navigation

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemIconPositionSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.WideNavigationRailTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.GenericBuilder
import dev.catbit.mosaic.server.builder.GenericBuilderScope
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WideNavigationRailColorsSchema

internal class WideNavigationRailTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val items: WideNavigationRailItemSchemaBuilderScope.() -> Unit,
    private val selectedItemId: String,
    private val itemColors: NavigationItemColorsSchema?,
    private val containerInsets: WindowInsetsSchema?,
    private val iconPosition: NavigationItemIconPositionSchema?,
    private val expanded: Boolean?,
    private val header: (TileSchemaBuilderScope.() -> Unit)?,
    private val shape: ShapeSchema?,
    private val colors: WideNavigationRailColorsSchema?,
    private val arrangement: ArrangementSchema.Vertical?,
    private val contentPadding: PaddingSchema?
) : TileSchemaBuilder<WideNavigationRailTileSchema>() {

    override fun build() = WideNavigationRailTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        items = WideNavigationRailItemSchemaBuilderScope().apply(items).build(),
        selectedItemId = selectedItemId,
        itemColors = itemColors,
        containerInsets = containerInsets,
        iconPosition = iconPosition,
        expanded = expanded,
        header = header?.let { TileSchemaBuilderScope().apply(it).build().lastOrNull() },
        shape = shape,
        colors = colors,
        arrangement = arrangement,
        contentPadding = contentPadding
    )
}

/**
 * Declares a `WideNavigationRail` tile: a Material 3 (expressive, experimental) wide navigation rail that is collapsed or expanded.
 *
 * @param selectedItemId Id of the selected item. A tap on an item moves it in the client and fires `onNavigationRailItemClick`.
 * @param itemColors Color overrides for every item, built with `navigationItemColors`. Defaults to none.
 * @param containerInsets The component's own window insets. Defaults to the Compose default.
 * @param iconPosition Icon above or before the label; use `navigationItemIconPositionTop()` or `navigationItemIconPositionStart()`. Defaults to the Compose default.
 * @param expanded `true` shows the wide rail, `false` or `null` the collapsed one.
 * @param header Declares the tile drawn above the items. Only the last tile of the block is used. Defaults to none.
 * @param shape Shape of the rail. Defaults to the Compose default.
 * @param colors Rail colors, built with `wideNavigationRailColors`. Defaults to the Compose colors.
 * @param arrangement Vertical placement of the items. Defaults to the Compose default.
 * @param contentPadding Padding around the items. Defaults to the Compose default.
 * @param items Declares the entries with `addItem`.
 */
fun TileSchemaBuilderScope.WideNavigationRail(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    selectedItemId: String,
    itemColors: NavigationItemColorsSchema? = null,
    containerInsets: WindowInsetsSchema? = null,
    iconPosition: NavigationItemIconPositionSchema? = null,
    expanded: Boolean? = null,
    header: (TileSchemaBuilderScope.() -> Unit)? = null,
    shape: ShapeSchema? = null,
    colors: WideNavigationRailColorsSchema? = null,
    arrangement: ArrangementSchema.Vertical? = null,
    contentPadding: PaddingSchema? = null,
    items: WideNavigationRailItemSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        WideNavigationRailTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            items = items,
            selectedItemId = selectedItemId,
            itemColors = itemColors,
            containerInsets = containerInsets,
            iconPosition = iconPosition,
            expanded = expanded,
            header = header,
            shape = shape,
            colors = colors,
            arrangement = arrangement,
            contentPadding = contentPadding
        )
    )
}

class WideNavigationRailItemSchemaBuilder(
    private val id: String,
    private val icon: IconSchema,
    private val label: String?,
    private val enabled: Boolean?,
    private val badgeText: String?,
    private val selectedIcon: IconSchema?,
    private val screenId: String?,
    private val navigatorId: String?
) : GenericBuilder<WideNavigationRailTileSchema.WideNavigationRailItem>() {

    override fun build() = WideNavigationRailTileSchema.WideNavigationRailItem(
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

class WideNavigationRailItemSchemaBuilderScope :
    GenericBuilderScope<WideNavigationRailTileSchema.WideNavigationRailItem, WideNavigationRailItemSchemaBuilder>() {

    /**
     * Declares one entry of the `WideNavigationRail`.
     *
     * @param id Identifier matched against `selectedItemId` and carried by `onNavigationRailItemClick` when tapped.
     * @param icon Icon of the item, drawn filled when selected and outlined otherwise.
     * @param label Text next to the icon. Defaults to none (icon only).
     * @param enabled `false` turns the item off. Defaults to `null`, which is `true`.
     * @param badgeText Badge on the icon: `null` none, an empty string the small dot, any other value as the badge's text.
     * @param selectedIcon Icon drawn instead of [icon] while selected. Defaults to `null`, which draws [icon] filled.
     * @param screenId Screen this item stands for. When set, the item is selected while that screen is on top of [navigatorId]'s back stack, so the highlight follows deep links, the address bar and back navigation. Defaults to `null`: the item is selected only through `selectedItemId`.
     * @param navigatorId Navigator whose top screen is compared with [screenId]. Defaults to `null`, which is `root`.
     */
    fun addItem(
        id: String,
        icon: IconSchema,
        label: String? = null,
        enabled: Boolean? = null,
        badgeText: String? = null,
        selectedIcon: IconSchema? = null,
        screenId: String? = null,
        navigatorId: String? = null
    ) {
        addBuilder(WideNavigationRailItemSchemaBuilder(id, icon, label, enabled, badgeText, selectedIcon, screenId, navigatorId))
    }
}
