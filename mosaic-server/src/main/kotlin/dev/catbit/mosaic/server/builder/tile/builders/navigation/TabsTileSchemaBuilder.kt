package dev.catbit.mosaic.server.builder.tile.builders.navigation

import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabIndicatorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabDividerSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.TabsTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.GenericBuilder
import dev.catbit.mosaic.server.builder.GenericBuilderScope
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class TabsTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val selectedTabId: String,
    private val tabItems: TabItemSchemaBuilderScope.() -> Unit,
    private val tabType: TabsTileSchema.Type,
    private val scrollable: Boolean,
    private val containerColor: ColorSchema?,
    private val contentColor: ColorSchema?,
    private val selectedContentColor: ColorSchema?,
    private val unselectedContentColor: ColorSchema?,
    private val indicator: TabIndicatorSchema?,
    private val divider: TabDividerSchema?,
    private val iconPosition: TabsTileSchema.IconPosition?,
    private val edgePadding: Int?,
    private val minTabWidth: Int?
) : TileSchemaBuilder<TabsTileSchema>() {

    override fun build() = TabsTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        selectedTabId = selectedTabId,
        tabItems = TabItemSchemaBuilderScope().apply(tabItems).build(),
        tabType = tabType,
        scrollable = scrollable,
        containerColor = containerColor,
        contentColor = contentColor,
        selectedContentColor = selectedContentColor,
        unselectedContentColor = unselectedContentColor,
        indicator = indicator,
        divider = divider,
        iconPosition = iconPosition,
        edgePadding = edgePadding,
        minTabWidth = minTabWidth
    )
}

/**
 * Renders a Material 3 tab row with one tab per entry declared via [tabItems] (built with
 * `addTab`). [tabType] picks the emphasis — primary or secondary — and [scrollable] chooses
 * between a fixed row and a scrollable one. Each tab shows its label and icon, both optional; the
 * selected tab is the one whose id equals [selectedTabId] — when it matches none of [tabItems]
 * the indicator goes under the first tab and no tab is drawn as selected, and an empty [tabItems] renders nothing at all.
 * When a tab's badge text is set (via `addTab`), it gets a badge attached to its icon (or its
 * label when it has none) — an empty string renders a small dot badge, any other value renders
 * as the badge's text. Tapping a tab flips [selectedTabId] locally on the client (no server round
 * trip needed for the indicator to move); the tile only tracks the selection, so swapping the
 * content shown below the tabs is up to the events wired to the tab clicks. Dispatches
 * `onTabItemClick(tabId)` when a tab is tapped, so events can be wired per tab.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (e.g. `onTabItemClick`).
 * @param style Layout/appearance modifiers (size, padding, background, etc).
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param selectedTabId Id of the currently selected tab.
 * @param tabType Emphasis of the tab row — [primaryTabs] or [secondaryTabs]. Defaults to primary.
 * @param scrollable Whether the tab row scrolls horizontally instead of being fixed-width. Defaults to false.
 * @param containerColor Color of the row. Defaults to `null`, which keeps the Material 3 default.
 * @param contentColor Color of the row's content. Defaults to `null`, which keeps the Material 3 default.
 * @param selectedContentColor Content color of the selected tab. Defaults to `null`, which keeps the row's content color.
 * @param unselectedContentColor Content color of the other tabs. Defaults to `null`, which follows [selectedContentColor].
 * @param indicator Look of the indicator under the selected tab, built with [tabIndicator]; a secondary row takes only its color and height. Defaults to the row's default indicator.
 * @param divider Look of the line under the row, built with [tabDivider]; `tabDivider(visible = false)` hides it. Defaults to the default divider.
 * @param iconPosition Where a tab's icon sits relative to its label: [iconAboveLabel] (the default) or [iconBeforeLabel]. Applies to tabs that have both.
 * @param edgePadding Padding in dp before the first tab; only a scrollable row takes it. Defaults to the Material 3 default.
 * @param minTabWidth Minimum width in dp of a tab; only a scrollable row takes it. Defaults to the Material 3 default.
 * @param tabItems Tab entries, declared with `addTab`.
 */
fun TileSchemaBuilderScope.Tabs(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    selectedTabId: String,
    tabType: TabsTileSchema.Type = primaryTabs(),
    scrollable: Boolean = false,
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    selectedContentColor: ColorSchema? = null,
    unselectedContentColor: ColorSchema? = null,
    indicator: TabIndicatorSchema? = null,
    divider: TabDividerSchema? = null,
    iconPosition: TabsTileSchema.IconPosition? = null,
    edgePadding: Int? = null,
    minTabWidth: Int? = null,
    tabItems: TabItemSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        TabsTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            selectedTabId = selectedTabId,
            tabItems = tabItems,
            tabType = tabType,
            scrollable = scrollable,
            containerColor = containerColor,
            contentColor = contentColor,
            selectedContentColor = selectedContentColor,
            unselectedContentColor = unselectedContentColor,
            indicator = indicator,
            divider = divider,
            iconPosition = iconPosition,
            edgePadding = edgePadding,
            minTabWidth = minTabWidth
        )
    )
}

/** Primary tab row emphasis. */
fun primaryTabs() = TabsTileSchema.Type.PRIMARY

/** Secondary tab row emphasis. */
fun secondaryTabs() = TabsTileSchema.Type.SECONDARY

/** Tab icons drawn above their labels, the Compose `Tab`. */
fun iconAboveLabel() = TabsTileSchema.IconPosition.TOP

/** Tab icons drawn before their labels on the same line, the Compose `LeadingIconTab`. */
fun iconBeforeLabel() = TabsTileSchema.IconPosition.START

/**
 * Builds the look of the indicator under the selected tab. A property left `null` keeps the row's default; a secondary
 * row takes [color] and [height] only.
 *
 * @param color Color of the indicator.
 * @param width Width in dp (primary rows).
 * @param height Height in dp.
 * @param shape Shape of the indicator (primary rows).
 */
fun tabIndicator(
    color: ColorSchema? = null,
    width: Int? = null,
    height: Int? = null,
    shape: ShapeSchema? = null
) = TabIndicatorSchema(color = color, width = width, height = height, shape = shape)

/**
 * Builds the look of the line under a tab row.
 *
 * @param visible `false` draws no divider. Defaults to `null`, which draws it.
 * @param color Color of the divider.
 * @param thickness Thickness in dp.
 */
fun tabDivider(
    visible: Boolean? = null,
    color: ColorSchema? = null,
    thickness: Int? = null
) = TabDividerSchema(visible = visible, color = color, thickness = thickness)

class TabItemSchemaBuilder(
    private val id: String,
    private val label: String? = null,
    private val icon: IconSchema? = null,
    private val badgeText: String? = null,
    private val enabled: Boolean? = null,
    private val screenId: String? = null,
    private val navigatorId: String? = null
) : GenericBuilder<TabsTileSchema.TabItem>() {

    override fun build() = TabsTileSchema.TabItem(
        id = id,
        label = label,
        icon = icon,
        badgeText = badgeText,
        enabled = enabled,
        screenId = screenId,
        navigatorId = navigatorId
    )
}

class TabItemSchemaBuilderScope :
    GenericBuilderScope<TabsTileSchema.TabItem, TabItemSchemaBuilder>() {

    /**
     * Declares one tab of a `Tabs` row.
     *
     * @param id Identifier matched against `selectedTabId` and carried by `onTabItemClick` when this tab is tapped.
     * @param label Text shown for this tab. Defaults to none.
     * @param icon Icon shown for this tab. Defaults to none.
     * @param enabled `false` turns the tab off: it fires no click trigger and does not change the selection. Defaults to `null`, which is `true`.
     * @param badgeText Badge attached to the icon (or the label when there's no icon) — empty string for a dot badge, any other value as text, `null` for no badge. Defaults to none.
     * @param screenId Screen this tab stands for. When set, the tab is selected while that screen is on top of [navigatorId]'s back stack, so the indicator follows deep links, the address bar and back navigation. Defaults to `null`: the tab is selected only through `selectedTabId`.
     * @param navigatorId Navigator whose top screen is compared with [screenId]. Defaults to `null`, which is `root`.
     */
    fun addTab(
        id: String,
        label: String? = null,
        icon: IconSchema? = null,
        badgeText: String? = null,
        enabled: Boolean? = null,
        screenId: String? = null,
        navigatorId: String? = null
    ) {
        addBuilder(
            TabItemSchemaBuilder(
                id = id,
                label = label,
                icon = icon,
                badgeText = badgeText,
                enabled = enabled,
                screenId = screenId,
                navigatorId = navigatorId
            )
        )
    }
}
