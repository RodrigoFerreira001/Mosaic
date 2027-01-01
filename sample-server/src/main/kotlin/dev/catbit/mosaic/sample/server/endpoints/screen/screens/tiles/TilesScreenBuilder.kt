package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tiles

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorialRegistry
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.HubTone
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubCards
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubIllustratedCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubTitle
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.FieldUpdate
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.hidden
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.patch
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.setText
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.shown
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.goToHomeTab
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileCatalogData
import dev.catbit.mosaic.sample.server.endpoints.screen.ScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.CatalogEntry
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.EvaluateData
import dev.catbit.mosaic.server.builder.event.builders.data.incomingData
import dev.catbit.mosaic.server.builder.event.builders.data.isNotBlank
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.milliseconds
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.chips.FilterChip
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.search.SearchBar
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleLarge
import io.ktor.server.routing.RoutingCall

internal val tileCatalogEntries = listOf(
    CatalogEntry("SimpleText", "text_fields", "Text", "Displays a non-interactive text label, with typography and color fully configurable by the server."),
    CatalogEntry("RichText", "format_color_text", "Text", "Text with mixed styling: per-range styles, paragraph formats, superscripts, links that fire events, and inline icons."),
    CatalogEntry("Button", "smart_button", "Buttons", "Material 3 button in five visual styles — filled, elevated, tonal, outlined, or text."),
    CatalogEntry("IconButton", "touch_app", "Buttons", "Compact button with a single icon, in four Material 3 style variations."),
    CatalogEntry("FloatingActionButton", "add_circle", "Buttons", "Circular FAB with a single icon, in small, standard, medium, or large size, for the screen's primary action."),
    CatalogEntry("AssistChip", "label", "Chips", "Chip for smart, automated actions that span multiple apps, with optional icons."),
    CatalogEntry("FilterChip", "filter_alt", "Chips", "Chip with a toggleable selected state, used to filter a list's content."),
    CatalogEntry("InputChip", "input", "Chips", "Chip that represents a discrete piece of information chosen by the user, such as a tag or contact."),
    CatalogEntry("SuggestionChip", "lightbulb", "Chips", "Chip for displaying suggestions dynamically generated from the screen's context."),
    CatalogEntry("TextField", "edit", "Inputs", "Filled or outlined text field, with rich decoration and full keyboard configuration."),
    CatalogEntry("Checkbox", "check_box", "Inputs", "Material 3 checkbox whose checked state is fully controlled by the server."),
    CatalogEntry("RadioButton", "radio_button_checked", "Inputs", "Single radio button; several sharing the same groupId form a mutually exclusive selection group."),
    CatalogEntry("Switch", "toggle_on", "Inputs", "Material 3 on/off toggle switch with state fully controlled by the server."),
    CatalogEntry("Slider", "tune", "Inputs", "Material 3 slider to pick a single number, moving on the client with value-changed and value-change-finished triggers."),
    CatalogEntry("RangeSlider", "linear_scale", "Inputs", "Material 3 range slider with two thumbs to pick a start and an end."),
    CatalogEntry("TriStateCheckbox", "indeterminate_check_box", "Inputs", "Material 3 checkbox that can be on, off or indeterminate, for a parent over partly checked children."),
    CatalogEntry("Icon", "emoji_symbols", "Images and Icons", "Renders a single Material Symbol icon from an IconSchema."),
    CatalogEntry("Image", "image", "Images and Icons", "Displays a static image bundled with the app, resolved by resource name."),
    CatalogEntry("AsyncImage", "cloud_download", "Images and Icons", "Loads an image via Coil from a URL, raw bytes, or base64, with placeholders."),
    CatalogEntry("Column", "view_agenda", "Containers", "Stacks children vertically, with optional scrolling and search-term filtering of children."),
    CatalogEntry("LazyColumn", "list", "Containers", "Lazy vertical list that only composes visible items; each child is keyed by its id."),
    CatalogEntry("Row", "view_column", "Containers", "Positions children side by side horizontally, like a Compose Row."),
    CatalogEntry("LazyRow", "reorder", "Containers", "Lazy horizontal list that only composes items visible in the viewport."),
    CatalogEntry("Box", "layers", "Containers", "Stacks children on top of one another, useful for badges over icons or centered overlays."),
    CatalogEntry("Card", "dashboard", "Containers", "Groups content on a Material 3 surface with theme elevation, shape, and color."),
    CatalogEntry("Surface", "web_asset", "Containers", "Material 3 surface with a shape, color, content color, elevation and border; plain, clickable, selectable or toggleable."),
    CatalogEntry("Grid", "grid_view", "Containers", "Two-dimensional layout in the CSS grid style, with columns and rows defined as typed tracks."),
    CatalogEntry("FlexBox", "space_dashboard", "Containers", "Flexible container in the CSS flexbox style, with control over direction, alignment, and line wrapping."),
    CatalogEntry("FlowRow", "wrap_text", "Containers", "Row that automatically wraps onto new lines when children exceed the available width."),
    CatalogEntry("Pager", "swipe", "Containers", "Swipeable horizontal pager where each child occupies a full page of the screen."),
    CatalogEntry("Carousel", "view_carousel", "Containers", "Horizontal carousel of navigable cards, in multi-browse or uncontained mode."),
    CatalogEntry("Shimmer", "blur_on", "Containers", "Applies an animated shimmer effect over children while the real content is still loading."),
    CatalogEntry("PullToRefresh", "refresh", "Containers", "Wraps children with the Material 3 pull-to-refresh gesture and its spinning indicator."),
    CatalogEntry("AdaptiveVisibility", "visibility", "Containers", "Shows children only when the window meets the configured breakpoint constraints."),
    CatalogEntry("LazyTiles", "cloud_sync", "Containers", "Self-loading container that fetches its own children from a remote endpoint on first composition."),
    CatalogEntry("SelectionContainer", "highlight_alt", "Containers", "Transparent wrapper that makes text rendered by its descendants selectable and copyable."),
    CatalogEntry("AnimatedTransform", "animation", "Animation", "Animates alpha, rotation, scale and position of its children, controlled by play, pause, resume, stop and seek events."),
    CatalogEntry("AnimatedVisibility", "visibility", "Animation", "Shows or hides its children with enter and exit transitions."),
    CatalogEntry("AnimatedContent", "swap_horiz", "Animation", "Swaps its content by key with a transition between the entries."),
    CatalogEntry("TopAppBar", "web_asset", "App Bars", "Material 3 top bar in four styles: default, center-aligned, medium, or collapsible large."),
    CatalogEntry("BottomAppBar", "vertical_align_bottom", "App Bars", "Bottom bar with actions on the left and an optional FAB anchored to the right."),
    CatalogEntry("Tabs", "tab", "Navigation", "Material 3 tab row in four variants, with or without horizontal scrolling."),
    CatalogEntry("NavigationBar", "dock_to_bottom", "Navigation", "Bottom navigation bar with a fixed set of destinations, ideal for compact screens."),
    CatalogEntry("NavigationRail", "vertical_split", "Navigation", "Vertical navigation rail with optional header and footer, ideal for medium-sized screens."),
    CatalogEntry("NestedNavigationGraph", "account_tree", "Navigation", "Hosts a complete Mosaic screen back-stack embedded inside the current screen."),
    CatalogEntry("CircularProgressIndicator", "progress_activity", "Progress Indicators", "Material 3 circular indicator, determinate when a progress value is set or spinning when indeterminate."),
    CatalogEntry("LinearProgressIndicator", "linear_scale", "Progress Indicators", "Material 3 linear indicator, determinate or animated according to the progress value."),
    CatalogEntry("ListItem", "list", "Lists", "Material 3 list row with headline, overline, supporting, leading and trailing parts; static or clickable, selectable or toggleable."),
    CatalogEntry("SegmentedListItem", "view_agenda", "Lists", "List row of a visually segmented group with its own shapes, experimental in Material 3."),
    CatalogEntry("HorizontalDivider", "horizontal_rule", "Dividers", "Thin horizontal line as wide as its parent, with a thickness and a color, that separates content."),
    CatalogEntry("VerticalDivider", "more_vert", "Dividers", "Thin vertical line as tall as its parent, with a thickness and a color, that separates content side by side."),
    CatalogEntry("Badge", "notifications", "Badge", "Small colored indicator — a dot or a pill with text — for counts and notifications."),
    CatalogEntry("SearchBar", "search", "Search", "Search field with Material 3 surface styling, a leading icon, and an animated clear button."),
    CatalogEntry("Menu", "menu", "Menu", "Overlays a DropdownMenu anchored to the child content, shown or hidden via the expanded state."),
    CatalogEntry("Popup", "picture_in_picture", "Popup", "Freeform content displayed over the anchor, without a Menu's fixed item list."),
    CatalogEntry("Tooltip", "help_outline", "Popup", "Shows text on long-press/hover of an anchor tile, purely client-side with no server-controlled state."),
    CatalogEntry("DropdownList", "arrow_drop_down_circle", "Inputs", "Material 3 dropdown menu with a list of selectable options, filled or outlined."),
    CatalogEntry("DatePicker", "calendar_month", "Inputs", "Field that opens a DatePickerDialog to select a date when tapped."),
    CatalogEntry("TimePicker", "schedule", "Inputs", "Field that opens a TimePickerDialog to select a time when tapped."),
    CatalogEntry("SystemBroadcastListener", "sensors", "System", "Transparent container that listens for system broadcasts and fires events when received."),
    CatalogEntry("ExtendedFloatingActionButton", "add_circle", "Buttons", "Material 3 extended floating action button with a label and an optional icon, in four sizes."),
    CatalogEntry("IconToggleButton", "toggle_on", "Buttons", "Icon button that flips between checked and unchecked, in filled, tonal and outlined variants."),
    CatalogEntry("ToggleButton", "check_box_outline_blank", "Buttons", "Material 3 toggle button with a label, checked state, elevated, tonal and outlined variants."),
    CatalogEntry("ButtonGroup", "view_column", "Buttons", "Material 3 button group of clickable and toggleable items that overflow into a menu."),
    CatalogEntry("SingleChoiceSegmentedButtonRow", "segment", "Buttons", "Material 3 segmented button row where exactly one segment is selected."),
    CatalogEntry("MultiChoiceSegmentedButtonRow", "segment", "Buttons", "Material 3 segmented button row where any number of segments can be checked."),
    CatalogEntry("SplitButton", "arrow_drop_down_circle", "Buttons", "Material 3 split button: a primary action and a menu of related actions."),
    CatalogEntry("FloatingActionButtonMenu", "menu_open", "Buttons", "Material 3 toggle floating action button that opens a menu of labeled actions."),
    CatalogEntry("DateRangePicker", "date_range", "Inputs", "Material 3 date range picker for a start and an end date, in picker or input mode."),
    CatalogEntry("TimeInput", "schedule", "Inputs", "Material 3 inline time input with hour and minute text fields."),
    CatalogEntry("LoadingIndicator", "autorenew", "Progress Indicators", "Material 3 expressive loading indicator, indeterminate or driven by a progress value."),
    CatalogEntry("ContainedLoadingIndicator", "autorenew", "Progress Indicators", "Material 3 expressive loading indicator inside a container."),
    CatalogEntry("CircularWavyProgressIndicator", "donut_large", "Progress Indicators", "Material 3 expressive circular progress indicator with a wavy stroke."),
    CatalogEntry("LinearWavyProgressIndicator", "linear_scale", "Progress Indicators", "Material 3 expressive linear progress indicator with a wavy stroke."),
    CatalogEntry("VerticalPager", "swipe_vertical", "Containers", "Swipeable vertical pager where each child occupies a page."),
    CatalogEntry("LazyVerticalGrid", "grid_view", "Containers", "Lazy vertical grid that only composes the visible cells."),
    CatalogEntry("LazyHorizontalGrid", "view_column", "Containers", "Lazy horizontal grid that only composes the visible cells."),
    CatalogEntry("LazyVerticalStaggeredGrid", "dashboard", "Containers", "Lazy vertical staggered grid with cells of different heights."),
    CatalogEntry("LazyHorizontalStaggeredGrid", "view_quilt", "Containers", "Lazy horizontal staggered grid with cells of different widths."),
    CatalogEntry("HorizontalCenteredHeroCarousel", "view_carousel", "Containers", "Material 3 hero carousel with a large centered item between two small ones."),
    CatalogEntry("DockedSearchBar", "manage_search", "Search", "Material 3 docked search bar whose suggestions open in a dropdown below it."),
    CatalogEntry("ExpandedFullScreenSearchBar", "search", "Search", "Material 3 search bar that expands to a full-screen dialog of suggestions."),
    CatalogEntry("NavigationDrawerItem", "menu_book", "Navigation", "Material 3 navigation drawer item with a label, icon and optional badge."),
    CatalogEntry("ModalNavigationDrawer", "menu", "Navigation", "A drawer that slides over the content with a scrim."),
    CatalogEntry("DismissibleNavigationDrawer", "menu", "Navigation", "A drawer that pushes the content aside and can be dismissed."),
    CatalogEntry("PermanentNavigationDrawer", "view_sidebar", "Navigation", "Material 3 navigation drawer that is always visible beside the content."),
    CatalogEntry("ShortNavigationBar", "bottom_navigation", "Navigation", "Material 3 expressive short navigation bar with icon and label items."),
    CatalogEntry("WideNavigationRail", "side_navigation", "Navigation", "Material 3 expressive navigation rail that collapses to icons or expands to labels."),
    CatalogEntry("FlexibleBottomAppBar", "call_to_action", "App Bars", "Material 3 expressive bottom app bar whose content is laid out freely in a row."),
)

private class TileCategory(val name: String, val icon: String, val description: String)

private val tileCategories = listOf(
    TileCategory("Text", "text_fields", "Display text, plain or with mixed styles, links and inline icons."),
    TileCategory("Buttons", "smart_button", "Every action control: buttons, toggles, groups, floating actions and split buttons."),
    TileCategory("Chips", "label", "Compact elements for filtering, suggesting and collecting small pieces of input."),
    TileCategory("Inputs", "edit", "Fields and selectors that collect a value: text, choices, sliders, dates and times."),
    TileCategory("Images & icons", "image", "Icons and pictures, bundled with the app or loaded from the network."),
    TileCategory("Containers & layout", "view_agenda", "Stack, grid, scroll, page and load content, and decide what shows at each window size."),
    TileCategory("Animation", "animation", "Move, fade, scale and swap content over time, and control the motion with events."),
    TileCategory("App bars", "web_asset", "Top and bottom bars that carry a screen's title and its actions."),
    TileCategory("Navigation", "explore", "Move between destinations with bars, rails, drawers, tabs and nested graphs."),
    TileCategory("Progress", "progress_activity", "Show that something is loading, or how far it has got."),
    TileCategory("Dividers", "horizontal_rule", "Thin lines that separate content."),
    TileCategory("Lists", "list", "Rows with headline, supporting text and leading or trailing content."),
    TileCategory("Feedback & overlays", "layers", "Badges, search, menus, popups and tooltips: the layers above the content."),
)

private class TileCard(val name: String, val icon: String, val category: String, val summary: String)

private val tileCards: List<TileCard> = tileCatalogEntries.map { entry ->
    TileCard(
        name = entry.name,
        icon = entry.icon,
        category = tileCatalogData(entry.name)?.category ?: entry.category,
        summary = (ShowroomEditorialRegistry.find(ShowroomKind.TILE, entry.name)?.summary ?: entry.description).let { full ->
            if (full.contains(". ")) full.substringBefore(". ") + "." else full
        },
    )
}

private val tileCardsByCategory = tileCategories.associate { category -> category.name to tileCards.filter { it.category == category.name } }

private fun categoryKey(name: String) = "tiles_cat_" + name.lowercase().replace(Regex("[^a-z]+"), "_")

private fun TileSchemaBuilderScope.featured(iconName: String, name: String, why: String, tone: HubTone) {
    ShowroomHubCard(
        iconName = iconName,
        title = name,
        text = why,
        tone = tone,
        events = {
            Navigate(trigger = EventTriggers.onClick(), navigatorId = "root", destination = ShowroomKind.TILE.destination, data = mapOf("event" to name))
        }
    )
}

private fun EventSchemaBuilderScope.searchTiles() {
    val ids = tileCategories.map { categoryKey(it.name) + "_grid" }
    EvaluateData(
        trigger = EventTriggers.onQueryChanged(),
        expression = incomingData().isNotBlank(),
        events = {
            UpdateTiles(
                trigger = EventTriggers.onSuccess(),
                updates = {
                    ids.forEach { update(it, mappedIncomingTileUpdateData("filterChildrenByTerm" to "<||>")) }
                    update("tiles_filter_line", inlineTileUpdateData("visibility" to "GONE"))
                }
            )
            showAllTiles(EventTriggers.onFailure(), ids)
        }
    )
    showAllTiles(EventTriggers.onQueryCleared(), ids)
}

private fun EventSchemaBuilderScope.showAllTiles(trigger: EventTrigger, gridIds: List<String>) {
    UpdateTiles(
        trigger = trigger,
        updates = {
            gridIds.forEach { update(it, inlineTileUpdateData("filterChildrenByTerm" to null)) }
            update("tiles_filter_line", inlineTileUpdateData("visibility" to "VISIBLE"))
        }
    )
}

private fun EventSchemaBuilderScope.keepSelected(chipId: String) {
    StartCountdownTimer(
        trigger = EventTriggers.onUncheck(),
        timerData = milliseconds(initial = 300, step = 100),
        events = { patch(EventTriggers.onTimeFinish(), FieldUpdate(chipId, "selected", true)) }
    )
}

private fun chooseCategory(selected: Int?): List<FieldUpdate> {
    val chips = listOf("tiles_chip_all") + tileCategories.map { categoryKey(it.name) + "_chip" }
    val chipUpdates = chips.mapIndexed { index, id -> FieldUpdate(id, "selected", index == (selected?.plus(1) ?: 0)) }
    val sectionUpdates = tileCategories.mapIndexed { index, category ->
        if (selected == null || selected == index) shown(categoryKey(category.name)) else hidden(categoryKey(category.name))
    }
    val line = if (selected == null) "Category: all, ${tileCards.size} tiles" else tileCategories[selected].let { "Category: ${it.name}, ${tileCardsByCategory.getValue(it.name).size} tiles" }
    return chipUpdates + sectionUpdates + FieldUpdate("tiles_filter_line", "text", line)
}

object TilesScreenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = screenId == "tiles"

    override suspend fun RoutingCall.build() = Screen(id = "tiles") {
        ShowroomHubScaffold(id = "tiles_screen_root") {
            ShowroomHubHero(
                eyebrow = "Catalog",
                iconName = "widgets",
                title = "Tiles",
                text = "A tile is one visual building block of a screen. The server describes it as a typed schema and the client renders it with Compose Multiplatform, " +
                    "so a screen is a tree of tiles and the tree is data. Every page here lets you use the tile, shows a real scenario, and lists its properties and the triggers it fires.",
            )

            ShowroomHubTitle("Start here", iconName = "flag", tone = HubTone.PRIMARY, description = "Three pages that show what a tile page gives you, one for each thing you do most: act, lay out and collect input.")
            ShowroomHubCards(basis = 380) {
                featured("smart_button", "Button", "The reference page. A checkout flow, a button that guards against double taps and every style, with the whole page structure filled in.", HubTone.PRIMARY)
                featured("view_agenda", "Column", "The layout tile you use everywhere. A team directory filtered as you type, and how arrangement and alignment really work.", HubTone.SECONDARY)
                featured("edit", "TextField", "Input that cannot get stuck: values that mirror elsewhere, clear and reset, and validation by trigger.", HubTone.TERTIARY)
            }

            ShowroomHubTitle("Browse by category", iconName = "search", tone = HubTone.SECONDARY, description = "Pick a category, or search by name, category or what the tile does. Search narrows the cards, and a category with no match disappears.")
            Column(arrangement = arrangeVerticallySpacedBy(12), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                SearchBar(
                    id = "tiles_search",
                    placeholder = "Search tiles, for example chip, list or slider",
                    style = { size(width = fillHorizontally(), height = wrapVertically()) },
                    events = { searchTiles() }
                )
                Row(arrangement = arrangeHorizontallySpacedBy(8), scrollable = true, style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    FilterChip(
                        id = "tiles_chip_all",
                        text = "All " + tileCards.size,
                        selected = true,
                        events = {
                            patch(EventTriggers.onCheck(), *chooseCategory(null).toTypedArray())
                            keepSelected("tiles_chip_all")
                        }
                    )
                    tileCategories.forEachIndexed { index, category ->
                        FilterChip(
                            id = categoryKey(category.name) + "_chip",
                            text = category.name + " " + tileCardsByCategory.getValue(category.name).size,
                            selected = false,
                            events = {
                                patch(EventTriggers.onCheck(), *chooseCategory(index).toTypedArray())
                                keepSelected(categoryKey(category.name) + "_chip")
                            }
                        )
                    }
                }
                SimpleText(id = "tiles_filter_line", text = "Category: all, ${tileCards.size} tiles", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
            }

            Column(style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
            tileCategories.forEachIndexed { categoryIndex, category ->
                val cards = tileCardsByCategory.getValue(category.name)
                Column(id = categoryKey(category.name), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    ShowroomHubCards(id = categoryKey(category.name) + "_grid", basis = 260) {
                        Column(
                            searchableTerms = cards.flatMap { listOf(it.name, it.category, it.summary) },
                            style = { size(width = flexHorizontally(grow = 1f, basis = flexBasisFraction(1f)), height = wrapVertically()); padding(top = 32) }
                        ) {
                            ShowroomHubTitle(category.name, category.description, category.icon, HubTone.cycle(categoryIndex))
                        }
                        cards.forEach { card ->
                            ShowroomHubIllustratedCard(
                                id = "tile_card_${card.name}",
                                iconName = card.icon,
                                title = card.name,
                                text = card.summary,
                                tone = HubTone.cycle(categoryIndex),
                                searchableTerms = listOf(card.name, card.category, card.summary),
                                events = {
                                    Navigate(trigger = EventTriggers.onClick(), navigatorId = "root", destination = ShowroomKind.TILE.destination, data = mapOf("event" to card.name))
                                }
                            )
                        }
                    }
                }
            }

            }

            ShowroomHubTitle("Next", iconName = "arrow_forward", tone = HubTone.TERTIARY, description = "Tiles describe what is on screen. Events describe what happens, and Style describes how it looks.")
            ShowroomHubCards(basis = 380) {
                ShowroomHubCard(iconName = "bolt", tone = HubTone.PRIMARY, title = "Events", text = "The behavior side: chain events, read data and react to triggers.", events = { goToHomeTab("events") })
                ShowroomHubCard(iconName = "palette", tone = HubTone.SECONDARY, title = "Style", text = "Size, spacing, color, shape and the order the server applies them in.", events = { goToHomeTab("style") })
                ShowroomHubCard(iconName = "extension", tone = HubTone.TERTIARY, title = "Extend", text = "Add your own tile or event without touching the framework.", events = { goToHomeTab("extend") })
            }
        }
    }
}
