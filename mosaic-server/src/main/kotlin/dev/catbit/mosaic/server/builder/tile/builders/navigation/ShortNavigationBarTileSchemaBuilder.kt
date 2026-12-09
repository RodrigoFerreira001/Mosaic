package dev.catbit.mosaic.server.builder.tile.builders.navigation

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemIconPositionSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.GenericBuilder
import dev.catbit.mosaic.server.builder.GenericBuilderScope
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ShortNavigationBarTileSchema

internal class ShortNavigationBarTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val items: ShortNavigationBarItemSchemaBuilderScope.() -> Unit,
    private val selectedItemId: String,
    private val itemColors: NavigationItemColorsSchema?,
    private val containerInsets: WindowInsetsSchema?,
    private val iconPosition: NavigationItemIconPositionSchema?,
    private val containerColor: ColorSchema?,
    private val contentColor: ColorSchema?,
    private val arrangement: ShortNavigationBarTileSchema.Arrangement?
) : TileSchemaBuilder<ShortNavigationBarTileSchema>() {

    override fun build() = ShortNavigationBarTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        items = ShortNavigationBarItemSchemaBuilderScope().apply(items).build(),
        selectedItemId = selectedItemId,
        itemColors = itemColors,
        containerInsets = containerInsets,
        iconPosition = iconPosition,
        containerColor = containerColor,
        contentColor = contentColor,
        arrangement = arrangement
    )
}

/**
 * Declares a `ShortNavigationBar` tile: a Material 3 (expressive, experimental) short navigation bar.
 *
 * @param selectedItemId Id of the selected item. A tap on an item moves it in the client and fires `onNavigationBarItemClick`.
 * @param itemColors Color overrides for every item, built with `navigationItemColors`. Defaults to none.
 * @param containerInsets The component's own window insets. Defaults to the Compose default.
 * @param iconPosition Icon above or before the label; use `navigationItemIconPositionTop()` or `navigationItemIconPositionStart()`. Defaults to the Compose default.
 * @param containerColor Color of the bar. Defaults to the Compose default.
 * @param contentColor Color of the bar content. Defaults to the Compose default.
 * @param arrangement Item placement; use `shortNavigationBarEqualWeight()` or `shortNavigationBarCentered()`. Defaults to the Compose default.
 * @param items Declares the entries with `addItem`.
 */
fun TileSchemaBuilderScope.ShortNavigationBar(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    selectedItemId: String,
    itemColors: NavigationItemColorsSchema? = null,
    containerInsets: WindowInsetsSchema? = null,
    iconPosition: NavigationItemIconPositionSchema? = null,
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    arrangement: ShortNavigationBarTileSchema.Arrangement? = null,
    items: ShortNavigationBarItemSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        ShortNavigationBarTileSchemaBuilder(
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
            containerColor = containerColor,
            contentColor = contentColor,
            arrangement = arrangement
        )
    )
}

class ShortNavigationBarItemSchemaBuilder(
    private val id: String,
    private val icon: IconSchema,
    private val label: String?,
    private val enabled: Boolean?,
    private val badgeText: String?,
    private val selectedIcon: IconSchema?,
    private val screenId: String?,
    private val navigatorId: String?
) : GenericBuilder<ShortNavigationBarTileSchema.ShortNavigationBarItem>() {

    override fun build() = ShortNavigationBarTileSchema.ShortNavigationBarItem(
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

class ShortNavigationBarItemSchemaBuilderScope :
    GenericBuilderScope<ShortNavigationBarTileSchema.ShortNavigationBarItem, ShortNavigationBarItemSchemaBuilder>() {

    /**
     * Declares one entry of the `ShortNavigationBar`.
     *
     * @param id Identifier matched against `selectedItemId` and carried by `onNavigationBarItemClick` when tapped.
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
        addBuilder(ShortNavigationBarItemSchemaBuilder(id, icon, label, enabled, badgeText, selectedIcon, screenId, navigatorId))
    }
}

fun shortNavigationBarEqualWeight() = ShortNavigationBarTileSchema.Arrangement.EQUAL_WEIGHT

fun shortNavigationBarCentered() = ShortNavigationBarTileSchema.Arrangement.CENTERED
