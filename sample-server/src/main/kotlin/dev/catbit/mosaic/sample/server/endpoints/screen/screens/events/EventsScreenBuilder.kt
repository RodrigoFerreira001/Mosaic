package dev.catbit.mosaic.sample.server.endpoints.screen.screens.events

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.HubTone
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorialRegistry
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubCards
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubIllustratedCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubTitle
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNavigation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.FieldUpdate
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.hidden
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.patch
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.shown
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventCatalogData
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.goToHomeTab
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
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.milliseconds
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
import io.ktor.server.routing.RoutingCall

internal val eventCatalogEntries = listOf(
    CatalogEntry("AddTiles", "add_box", "Tile Management", "Inserts one or more new tiles into a container's child list, at a specific position, without reloading the screen."),
    CatalogEntry("RemoveTiles", "delete", "Tile Management", "Removes specific tiles from a container's child list by their ids."),
    CatalogEntry("UpdateTiles", "sync", "Tile Management", "Applies data patches to existing tiles without changing the tree structure."),
    CatalogEntry("ReplaceTiles", "swap_horiz", "Tile Management", "Atomically replaces a container's entire child list with a new set."),
    CatalogEntry("WipeTiles", "delete_sweep", "Tile Management", "Removes all children of a container in a single operation, leaving it empty."),
    CatalogEntry("ReloadLazyTiles", "autorenew", "Tile Management", "Signals a LazyColumn/LazyRow to discard its content and fetch tiles again, resetting pagination."),
    CatalogEntry("CheckIfTileContainsChildren", "checklist", "Tile Management", "Synchronously checks whether a container holds all the specified children."),
    CatalogEntry("GetTileChildrenCount", "pin", "Tile Management", "Returns the current number of direct children of a container."),
    CatalogEntry("RunEvents", "playlist_play", "Tile Management", "Runs all child events unconditionally, grouping a chain under a single trigger."),
    CatalogEntry("UpdateEvents", "edit_note", "Tile Management", "Patches the incomingData of already-registered events without a network round-trip."),
    CatalogEntry("Navigate", "arrow_forward", "Navigation", "Pushes a destination onto a navigator's stack, optionally popping earlier entries and carrying data."),
    CatalogEntry("NavigateClearingStack", "restart_alt", "Navigation", "Navigates to a destination while clearing the entire current navigation stack."),
    CatalogEntry("NavigateUp", "arrow_back", "Navigation", "Removes the current destination from the stack, equivalent to the system back button."),
    CatalogEntry("GetScreen", "download", "Screen", "Fetches a screen definition from the server and exposes the result as incomingData."),
    CatalogEntry("RefreshScreen", "refresh", "Screen", "Reloads the current screen from scratch, automatically fetching and applying the new definition."),
    CatalogEntry("ChangeScreenState", "tune", "Screen", "Immediately transitions the screen to Success, Failure, or Initial without a network call."),
    CatalogEntry("SendData", "outbox", "Data", "Publishes a value onto the DataMailer bus, available to other screens via CheckForReceivedData."),
    CatalogEntry("CheckForReceivedData", "inbox", "Data", "Reads a value off the DataMailer bus and forwards it as incomingData."),
    CatalogEntry("GetData", "download_for_offline", "Data", "Reads data from one or more sources — tile, screen memory, persistent database — and aggregates the result."),
    CatalogEntry("UpdateData", "save", "Data", "Writes key-value data to one or more data stores, in-memory or persistent."),
    CatalogEntry("RemoveData", "delete_forever", "Data", "Deletes data from a data store — a single key, a batch of keys, or the entire store."),
    CatalogEntry("ProcessData", "memory", "Data", "Delegates the incomingData to a DataProcessor registered on the client for platform-native logic."),
    CatalogEntry("TransformData", "transform", "Data", "Reshapes the incomingData by substituting placeholders with values resolved from it."),
    CatalogEntry("EvaluateData", "rule", "Data", "Evaluates a boolean expression tree and branches the chain between onSuccess and onFailure."),
    CatalogEntry("SendNetworkRequest", "cloud", "Networking", "Performs an HTTP request and propagates the response through the child events."),
    CatalogEntry("DownloadFile", "cloud_download", "Networking", "Downloads a file from a URL directly to the device's public storage."),
    CatalogEntry("DownloadFileToDisk", "save_alt", "Networking", "Downloads a file from a URL into the app's own private storage."),
    CatalogEntry("DownloadFileToMemory", "memory", "Networking", "Downloads a file from a URL entirely in memory, without touching the filesystem."),
    CatalogEntry("UploadFile", "cloud_upload", "Networking", "Uploads a PlatformFile to a URL, typically a pre-signed storage URL."),
    CatalogEntry("SetIncomingDataToNetworkParamsHolderBody", "data_object", "Networking", "Stores the incomingData as the body of the chain's next network request."),
    CatalogEntry("SetIncomingDataToNetworkParamsHolderHeaders", "list_alt", "Networking", "Stores the incomingData as the headers of the chain's next network request."),
    CatalogEntry("SetIncomingDataToNetworkParamsHolderUrl", "link", "Networking", "Stores the incomingData as the URL of the chain's next network request."),
    CatalogEntry("SetIncomingDataToNetworkParamsHolderQueryParameters", "filter_list", "Networking", "Stores the incomingData as the query parameters of the chain's next network request."),
    CatalogEntry("SaveFile", "save", "File System", "Saves data to a local file on the device."),
    CatalogEntry("GetFile", "folder_open", "File System", "Reads a locally stored file, shaped by the configured outputType."),
    CatalogEntry("DeleteFiles", "delete", "File System", "Deletes one or several locally stored files, selected by name."),
    CatalogEntry("ListFiles", "folder", "File System", "Lists the files stored in a directory of the app's private storage."),
    CatalogEntry("OpenFilePicker", "attach_file", "File System", "Opens the system file picker for the user to choose a file."),
    CatalogEntry("TakePicture", "photo_camera", "File System", "Opens the device camera for the user to take a photo."),
    CatalogEntry("GetImageFromGallery", "photo_library", "File System", "Opens the device gallery for the user to choose an image."),
    CatalogEntry("DisplayDialog", "open_in_new", "Overlays", "Shows a modal dialog with a tile tree defined by the server."),
    CatalogEntry("DismissDialog", "close", "Overlays", "Programmatically closes the currently displayed dialog."),
    CatalogEntry("DisplayModalBottomSheet", "vertical_align_bottom", "Overlays", "Shows a modal bottom sheet with a tile tree defined by the server."),
    CatalogEntry("DismissModalBottomSheet", "expand_more", "Overlays", "Closes the modal bottom sheet with the given id."),
    CatalogEntry("DisplayBottomSheet", "bottom_panel_open", "Overlays", "Shows a non-modal bottom sheet, without a scrim, that coexists with the screen behind it."),
    CatalogEntry("DismissBottomSheet", "bottom_panel_close", "Overlays", "Closes the non-modal bottom sheet with the given id."),
    CatalogEntry("DisplayNavigationDrawer", "menu_open", "Overlays", "Opens the screen's side navigation drawer."),
    CatalogEntry("DismissNavigationDrawer", "menu", "Overlays", "Closes the screen's side navigation drawer."),
    CatalogEntry("DisplaySnackbar", "chat_bubble", "Overlays", "Shows a Material 3 snackbar with a message, optional action, and configurable duration."),
    CatalogEntry("DismissSnackbar", "cancel", "Overlays", "Programmatically closes the currently displayed snackbar."),
    CatalogEntry("TriggerEvent", "bolt", "Events / Meta", "Locates another registered event by id and runs it inline, like a reusable subroutine."),
    CatalogEntry("RunCancellableEvents", "play_circle", "Events / Meta", "Runs an event chain that can be interrupted by a matching CancelEvents."),
    CatalogEntry("CancelEvents", "cancel", "Events / Meta", "Interrupts execution of a cancellable event chain started by RunCancellableEvents."),
    CatalogEntry("ToggleMenu", "more_vert", "Menu", "Toggles the open/closed state of a Menu tile."),
    CatalogEntry("TogglePopup", "picture_in_picture", "Popup", "Toggles the open/closed state of a Popup tile."),
    CatalogEntry("StartCountdownTimer", "timer", "Time", "Starts a countdown on the client, firing triggers every second and when it reaches zero."),
    CatalogEntry("StartTimeLoop", "loop", "Time", "Starts a recurring time loop on the client, firing triggers at configured intervals."),
    CatalogEntry("PlayAnimation", "play_arrow", "Animation", "Starts an AnimatedTransform, or shows or hides an AnimatedVisibility."),
    CatalogEntry("PauseAnimation", "pause", "Animation", "Freezes an AnimatedTransform at its current progress."),
    CatalogEntry("ResumeAnimation", "resume", "Animation", "Continues a paused AnimatedTransform from where it stopped."),
    CatalogEntry("StopAnimation", "stop", "Animation", "Stops a running or paused AnimatedTransform, back to its start or where it is."),
    CatalogEntry("SeekAnimation", "commit", "Animation", "Moves an AnimatedTransform to a point of its iteration without playing it."),
    CatalogEntry("ScrollColumnTile", "swap_vert", "Scroll", "Imperatively scrolls a Column or LazyColumn to a position via broadcast."),
    CatalogEntry("ScrollRowTile", "swap_horiz", "Scroll", "Imperatively scrolls a Row or LazyRow to a position via broadcast."),
    CatalogEntry("ScrollPagerTile", "view_carousel", "Scroll", "Imperatively navigates a Pager to a target page via broadcast."),
    CatalogEntry("StopRefreshing", "check_circle", "Pull to Refresh", "Signals a PullToRefresh to stop its loading indicator and return to the idle state."),
    CatalogEntry("RequestPermission", "lock", "Security", "Requests one or more runtime permissions using each platform's native mechanism."),
    CatalogEntry("BroadcastToSystem", "podcasts", "System", "Emits a named broadcast, notifying any app subscriber listening on the broadcastId."),
    CatalogEntry("CheckIfHasInternetConnection", "wifi", "System", "Checks whether the device has an active internet connection."),
    CatalogEntry("DropCaches", "delete_sweep", "System", "Clears internal Mosaic caches — data, images, or screens — held in memory or on disk."),
    CatalogEntry("OpenExternalLink", "open_in_new", "System", "Opens a URL in the browser or an external system app, outside the Mosaic context."),
    CatalogEntry("SetTheme", "palette", "Theme", "Overrides the app's Material 3 color scheme at runtime, until reverted."),
    CatalogEntry("ResetTheme", "format_color_reset", "Theme", "Reverts a previous SetTheme, restoring the app's default color scheme."),
    CatalogEntry("SetColorMode", "contrast", "Theme", "Sets the app's color mode — light, dark, or following the system setting."),
)

private class EventCategory(val name: String, val icon: String, val description: String)

private val eventCategories = listOf(
    EventCategory("Data", "database", "Read, write, check, reshape and branch on the values that flow through a chain."),
    EventCategory("Event orchestration", "account_tree", "Group chains, cancel them, fire a trigger by hand and change what a chain carries."),
    EventCategory("Tile management", "dashboard_customize", "Add, remove, replace, update and inspect the tiles of a screen while it is shown."),
    EventCategory("Navigation", "explore", "Push, pop and reset the back stack of a navigator."),
    EventCategory("Screen", "web", "Fetch a screen, reload it and move it between its states."),
    EventCategory("Overlays", "layers", "Dialogs, sheets, drawers and snackbars, opened and dismissed by events."),
    EventCategory("Menu & popup", "menu_open", "Open and close the menus and popups attached to a tile."),
    EventCategory("Networking", "cloud", "Requests, downloads, uploads, and the parameters a request carries."),
    EventCategory("File system", "folder", "Save, read, list, pick and delete files on the device."),
    EventCategory("Image", "photo_camera", "Take a picture or pick one from the gallery."),
    EventCategory("Animation", "animation", "Start, pause, resume, stop and seek the animated tiles of a screen."),
    EventCategory("Scroll", "swap_vert", "Scroll a column, a row or a pager to a position."),
    EventCategory("Pull to refresh", "refresh", "End the refreshing state of a pull-to-refresh container."),
    EventCategory("Time", "timer", "Run events after a countdown or on a repeating loop."),
    EventCategory("Theme", "palette", "Swap the color scheme or choose light and dark at runtime."),
    EventCategory("Security & system", "security", "Permissions, connectivity, caches, system broadcasts and external links."),
)

private class EventCard(val name: String, val icon: String, val category: String, val summary: String)

private val eventCards: List<EventCard> = eventCatalogEntries.map { entry ->
    EventCard(
        name = entry.name,
        icon = entry.icon,
        category = eventCatalogData(entry.name)?.category ?: entry.category,
        summary = (ShowroomEditorialRegistry.find(ShowroomKind.EVENT, entry.name)?.summary ?: entry.description).let { full ->
            if (full.contains(". ")) full.substringBefore(". ") + "." else full
        },
    )
}

private val eventCardsByCategory = eventCategories.associate { category -> category.name to eventCards.filter { it.category == category.name } }

private fun categoryKey(name: String) = "events_cat_" + name.lowercase().replace(Regex("[^a-z]+"), "_")

private fun TileSchemaBuilderScope.featured(iconName: String, name: String, why: String, tone: HubTone) {
    ShowroomHubCard(
        iconName = iconName,
        title = name,
        text = why,
        tone = tone,
        events = {
            Navigate(trigger = EventTriggers.onClick(), navigatorId = "root", destination = ShowroomNavigation.destination(ShowroomKind.EVENT.destination), data = mapOf("event" to name))
        }
    )
}

private fun EventSchemaBuilderScope.showAllEvents(trigger: EventTrigger, gridIds: List<String>) {
    UpdateTiles(
        trigger = trigger,
        updates = {
            gridIds.forEach { update(it, inlineTileUpdateData("filterChildrenByTerm" to null)) }
            update("events_filter_line", inlineTileUpdateData("visibility" to "VISIBLE"))
        }
    )
}

private fun EventSchemaBuilderScope.searchEvents() {
    val ids = eventCategories.map { categoryKey(it.name) + "_grid" }
    EvaluateData(
        trigger = EventTriggers.onQueryChanged(),
        expression = incomingData().isNotBlank(),
        events = {
            UpdateTiles(
                trigger = EventTriggers.onSuccess(),
                updates = {
                    ids.forEach { update(it, mappedIncomingTileUpdateData("filterChildrenByTerm" to "<||>")) }
                    update("events_filter_line", inlineTileUpdateData("visibility" to "GONE"))
                }
            )
            showAllEvents(EventTriggers.onFailure(), ids)
        }
    )
    showAllEvents(EventTriggers.onQueryCleared(), ids)
}

private fun EventSchemaBuilderScope.keepSelected(chipId: String) {
    StartCountdownTimer(
        trigger = EventTriggers.onUncheck(),
        timerData = milliseconds(initial = 300, step = 100),
        events = { patch(EventTriggers.onTimeFinish(), FieldUpdate(chipId, "selected", true)) }
    )
}

private fun chooseCategory(selected: Int?): List<FieldUpdate> {
    val chips = listOf("events_chip_all") + eventCategories.map { categoryKey(it.name) + "_chip" }
    val chipUpdates = chips.mapIndexed { index, id -> FieldUpdate(id, "selected", index == (selected?.plus(1) ?: 0)) }
    val sectionUpdates = eventCategories.mapIndexed { index, category ->
        if (selected == null || selected == index) shown(categoryKey(category.name)) else hidden(categoryKey(category.name))
    }
    val line = if (selected == null) "Category: all, ${eventCards.size} events" else eventCategories[selected].let { "Category: ${it.name}, ${eventCardsByCategory.getValue(it.name).size} events" }
    return chipUpdates + sectionUpdates + FieldUpdate("events_filter_line", "text", line)
}

object EventsScreenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = screenId == "events"

    override suspend fun RoutingCall.build() = Screen(id = "events") {
        ShowroomHubScaffold(id = "events_screen_root") {
            ShowroomHubHero(
                eyebrow = "Catalog",
                iconName = "bolt",
                title = "Events",
                text = "An event is what happens when something occurs on a screen: a tap, a text change, a response arriving. Events chain: each one declares the trigger it answers to, " +
                    "and what a parent produces reaches its children as incomingData. Every page here lets you run the event, shows a real flow, and lists its parameters and the triggers it fires.",
            )

            ShowroomHubTitle("Start here", iconName = "flag", tone = HubTone.PRIMARY, description = "Three pages that show how events work: change the screen, branch on a value, and move between screens.")
            ShowroomHubCards(basis = 300, fillRow = true) {
                featured("sync", "UpdateTiles", "Change a tile's field in place: a counter, a status line, a button that disables itself while a request runs.", HubTone.PRIMARY)
                featured("rule", "EvaluateData", "Branch a chain on a condition, with the empty, blank and repeated cases handled and a way back to the start.", HubTone.SECONDARY)
                featured("arrow_forward", "Navigate", "Push a screen with data, and how the back stack behaves when you go forward, back and forward again.", HubTone.TERTIARY)
            }

            ShowroomHubTitle("Browse by category", iconName = "search", tone = HubTone.SECONDARY, description = "Pick a category, or search by name, category or what the event does. Search narrows the cards, and a category with no match disappears.")
            Column(arrangement = arrangeVerticallySpacedBy(12), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                SearchBar(
                    id = "events_search",
                    placeholder = "Search events, for example navigate, timer or dialog",
                    style = { size(width = fillHorizontally(), height = wrapVertically()) },
                    events = { searchEvents() }
                )
                Row(arrangement = arrangeHorizontallySpacedBy(8), scrollable = true, style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    FilterChip(
                        id = "events_chip_all",
                        text = "All " + eventCards.size,
                        selected = true,
                        events = {
                            patch(EventTriggers.onCheck(), *chooseCategory(null).toTypedArray())
                            keepSelected("events_chip_all")
                        }
                    )
                    eventCategories.forEachIndexed { index, category ->
                        FilterChip(
                            id = categoryKey(category.name) + "_chip",
                            text = category.name + " " + eventCardsByCategory.getValue(category.name).size,
                            selected = false,
                            events = {
                                patch(EventTriggers.onCheck(), *chooseCategory(index).toTypedArray())
                                keepSelected(categoryKey(category.name) + "_chip")
                            }
                        )
                    }
                }
                SimpleText(id = "events_filter_line", text = "Category: all, ${eventCards.size} events", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
            }

            Column(style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                eventCategories.forEachIndexed { categoryIndex, category ->
                    val cards = eventCardsByCategory.getValue(category.name)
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
                                    id = "event_card_${card.name}",
                                    iconName = card.icon,
                                    title = card.name,
                                    text = card.summary,
                                    tone = HubTone.cycle(categoryIndex),
                                    searchableTerms = listOf(card.name, card.category, card.summary),
                                    events = {
                                        Navigate(trigger = EventTriggers.onClick(), navigatorId = "root", destination = ShowroomNavigation.destination(ShowroomKind.EVENT.destination), data = mapOf("event" to card.name))
                                    }
                                )
                            }
                        }
                    }
                }
            }

            ShowroomHubTitle("Next", iconName = "arrow_forward", tone = HubTone.TERTIARY, description = "Events describe what happens. Tiles describe what is on screen, and Style describes how it looks.")
            ShowroomHubCards(basis = 380) {
                ShowroomHubCard(iconName = "widgets", tone = HubTone.PRIMARY, title = "Tiles", text = "The visual side: the building blocks a screen is made of.", events = { goToHomeTab("tiles") })
                ShowroomHubCard(iconName = "palette", tone = HubTone.SECONDARY, title = "Style", text = "Size, spacing, color, shape and the order the server applies them in.", events = { goToHomeTab("style") })
                ShowroomHubCard(iconName = "extension", tone = HubTone.TERTIARY, title = "Extend", text = "Add your own tile or event without touching the framework.", events = { goToHomeTab("extend") })
            }
        }
    }
}
