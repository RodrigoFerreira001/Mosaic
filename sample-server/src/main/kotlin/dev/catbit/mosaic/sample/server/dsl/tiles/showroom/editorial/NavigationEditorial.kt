package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.data.tile
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.EvaluateData
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.data.incomingData
import dev.catbit.mosaic.server.builder.event.builders.data.isTrue
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.milliseconds
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.badges.Badge
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Checkbox
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationBar
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationDrawerItem
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationRail
import dev.catbit.mosaic.server.builder.tile.builders.navigation.ShortNavigationBar
import dev.catbit.mosaic.server.builder.tile.builders.navigation.Tabs
import dev.catbit.mosaic.server.builder.tile.builders.navigation.WideNavigationRail
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge

internal fun navigationEditorial() = mapOf(
    "NavigationBar" to destinationEditorial(DestinationKind.BAR),
    "NavigationRail" to destinationEditorial(DestinationKind.RAIL),
    "ShortNavigationBar" to destinationEditorial(DestinationKind.SHORT),
    "WideNavigationRail" to destinationEditorial(DestinationKind.WIDE),
    "Tabs" to tabsEditorial(),
    "NavigationDrawerItem" to drawerItemEditorial(),
)

private enum class DestinationKind(val tile: String, val vertical: Boolean) {
    BAR("NavigationBar", false),
    RAIL("NavigationRail", true),
    SHORT("ShortNavigationBar", false),
    WIDE("WideNavigationRail", true),
}

private val sectionIds = listOf("home", "editor", "settings")
private val sectionNames = listOf("Home", "Editor", "Settings")
private val sectionIcons = listOf("home", "edit", "settings")

private fun DestinationKind.trigger(id: String): EventTrigger =
    if (vertical) EventTriggers.onNavigationRailItemClick(itemId = id) else EventTriggers.onNavigationBarItemClick(itemId = id)

private fun DestinationKind.draw(scope: TileSchemaBuilderScope, id: String, events: EventSchemaBuilderScope.() -> Unit) {
    val barStyle: StyleSchemaBuilderScope.() -> Unit = { size(width = fillHorizontally(), height = wrapVertically()) }
    val railStyle: StyleSchemaBuilderScope.() -> Unit = { size(width = wrapHorizontally(), height = fixedVertically(280)) }
    with(scope) {
        when (this@draw) {
            DestinationKind.BAR -> NavigationBar(
                id = id,
                selectedItemId = "home",
                style = barStyle,
                items = { sectionIds.forEachIndexed { i, s -> item(id = s, icon = icon(sectionIcons[i]), label = sectionNames[i]) } },
                events = events
            )
            DestinationKind.RAIL -> NavigationRail(
                id = id,
                selectedItemId = "home",
                style = railStyle,
                items = { sectionIds.forEachIndexed { i, s -> addItem(id = s, icon = icon(sectionIcons[i]), label = sectionNames[i]) } },
                events = events
            )
            DestinationKind.SHORT -> ShortNavigationBar(selectedItemId = "home", id = id, style = barStyle, events = events) {
                sectionIds.forEachIndexed { i, s -> addItem(id = s, icon = icon(sectionIcons[i]), label = sectionNames[i]) }
            }
            DestinationKind.WIDE -> WideNavigationRail(selectedItemId = "home", id = id, style = railStyle, expanded = true, events = events) {
                sectionIds.forEachIndexed { i, s -> addItem(id = s, icon = icon(sectionIcons[i]), label = sectionNames[i]) }
            }
        }
    }
}

private fun TileSchemaBuilderScope.sectionPanels(prefix: String, extra: TileSchemaBuilderScope.(String) -> Unit = {}) {
    Column(arrangement = arrangeVerticallySpacedBy(8), style = { size(width = fillHorizontally(), height = wrapVertically()); padding(8) }) {
        sectionIds.forEachIndexed { i, s ->
            Column(
                id = "${prefix}_p_$s",
                arrangement = arrangeVerticallySpacedBy(8),
                visibility = if (i == 0) dev.catbit.mosaic.server.builder.tile.visible() else gone()
            ) {
                SimpleText(text = "${sectionNames[i]} section", typography = typographyBodyLarge())
                extra(s)
            }
        }
    }
}

private fun showOnly(prefix: String, section: String) = sectionIds.map { if (it == section) shown("${prefix}_p_$it") else hidden("${prefix}_p_$it") }

private fun EventSchemaBuilderScope.switchTo(trigger: EventTrigger, prefix: String, section: String, vararg more: FieldUpdate, events: EventSchemaBuilderScope.() -> Unit = {}) {
    patch(trigger, *(showOnly(prefix, section) + more).toTypedArray(), events = events)
}

private fun TileSchemaBuilderScope.layout(kind: DestinationKind, bar: TileSchemaBuilderScope.() -> Unit, panels: TileSchemaBuilderScope.() -> Unit) {
    if (kind.vertical) {
        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            bar()
            Column(style = { size(width = fillHorizontally(), height = wrapVertically()) }) { panels() }
        }
    } else {
        Column(arrangement = arrangeVerticallySpacedBy(8)) {
            panels()
            bar()
        }
    }
}

private fun destinationEditorial(kind: DestinationKind): ShowroomEditorial {
    val name = kind.tile
    val key = name.lowercase()
    val tryBar = "${key}_try"
    val tryP = "${key}_try"
    val guardBar = "${key}_guard"
    val guardP = "${key}_guard"
    val guardLine = "${key}_guard_line"
    val guardDirty = "${key}_guard_dirty"
    val jumpBar = "${key}_jump"
    val jumpP = "${key}_jump"
    val position = if (kind.vertical) "side" else "bottom"
    return ShowroomEditorial(
        summary = when (kind) {
            DestinationKind.BAR -> "The Material 3 bottom bar: a few top-level destinations with icons, labels and badges."
            DestinationKind.RAIL -> "The Material 3 side rail: top-level destinations in a column, with optional header and footer tiles."
            DestinationKind.SHORT -> "The Material 3 Expressive short bar: a compact bar of destinations that can place its items and its icons."
            DestinationKind.WIDE -> "The Material 3 Expressive wide rail: a rail that is either collapsed to icons or expanded with labels."
        },
        overview = "$name is a $position bar of top-level destinations. Each item has an id, an icon, an optional label, an optional badge, an `enabled` flag and a " +
            "`selectedIcon`, and the item whose id equals `selectedItemId` is drawn selected, with the filled icon. A tap moves the selection in the client at once, with no round trip, " +
            "and fires ${if (kind.vertical) "OnNavigationRailItemClick" else "OnNavigationBarItemClick"} with the item's id, so each destination can have its own reaction. Tapping the item that is already " +
            "selected fires it again.\n\nThe bar only tracks which item is highlighted. What the destination does, show a panel, navigate to a screen, is the job of the events you wire to the " +
            "click, and when the app must refuse a move the server moves the selection back by patching `selectedItemId`. The examples below show the three things a real bar needs: the panels that " +
            "follow the selection, a guard that bounces the user back, and a jump that moves the selection from outside." +
            if (kind == DestinationKind.WIDE) " `expanded` is set by the server: the rail does not expand by itself." else "",
        use = listOf("The top-level destinations of an app, three to five of them.", "Destinations that stay visible while the user moves between sections.", "A selection that other tiles must follow.", "A bar whose selection the server can move or refuse."),
        avoid = listOf("Secondary sections of one screen: Tabs.", "More destinations than fit: a drawer.", "A command, not a destination: a button.", "A step flow that goes one way: a stepper built from tiles."),
        mainDemo = {
            layout(
                kind,
                bar = {
                    kind.draw(this, tryBar) {
                        sectionIds.forEach { s -> switchTo(kind.trigger(s), tryP, s) }
                    }
                },
                panels = { sectionPanels(tryP) }
            )
            Button(text = "Reset", buttonType = textButton(), events = { switchTo(EventTriggers.onClick(), tryP, "home", FieldUpdate(tryBar, "selectedItemId", "home")) })
        },
        useCases = listOf(
            ShowroomUseCase(
                title = "A guard that sends the user back when there are unsaved changes",
                scenario = "The Editor panel has an Unsaved changes toggle and a Save button. While the toggle is on, tapping Home or Settings reads the toggle, sees true and moves the selection back to " +
                    "Editor with a message, so the panel the user sees always matches the highlighted item. Save turns the toggle off and writes Saved, after which every destination is free again. " +
                    "The click handler reads the toggle, never the item that was tapped, so it always sees the value before the tap.",
                code = """
                    $name(
                        id = "main_nav",
                        selectedItemId = "editor",
                        items = { /* home, editor, settings */ },
                        events = {
                            GetData(
                                trigger = EventTriggers.onNavigationBarItemClick("home"),
                                readings = { reading(dataSource = tile("dirty", "checked"), accessMode = singleAccessMode("checked")) },
                                events = {
                                    EvaluateData(
                                        trigger = EventTriggers.onSuccess(),
                                        expression = incomingData().isTrue(),
                                        events = {
                                            StartCountdownTimer(
                                                trigger = EventTriggers.onSuccess(),
                                                timerData = milliseconds(initial = 300, step = 100),
                                                events = {
                                                    UpdateTiles(trigger = EventTriggers.onTimeFinish(), updates = { update("main_nav", inlineTileUpdateData("selectedItemId" to "editor")) })
                                                }
                                            )
                                            UpdateTiles(trigger = EventTriggers.onFailure(), updates = { /* show the Home panel */ })
                                        }
                                    )
                                }
                            )
                        }
                    )
                """,
                demo = {
                    layout(
                        kind,
                        bar = {
                            kind.draw(this, guardBar) {
                                switchTo(kind.trigger("editor"), guardP, "editor")
                                listOf("home", "settings").forEach { target ->
                                    GetData(
                                        trigger = kind.trigger(target),
                                        readings = { reading(dataSource = tile(guardDirty, "checked"), accessMode = singleAccessMode("checked")) },
                                        events = {
                                            EvaluateData(
                                                trigger = EventTriggers.onSuccess(),
                                                expression = incomingData().isTrue(),
                                                events = {
                                                    switchTo(
                                                        EventTriggers.onSuccess(), guardP, "editor",
                                                        FieldUpdate(guardLine, "text", "Save before leaving the editor"),
                                                        events = {
                                                            StartCountdownTimer(
                                                                trigger = EventTriggers.onSuccess(),
                                                                timerData = milliseconds(initial = 300, step = 100),
                                                                events = { patch(EventTriggers.onTimeFinish(), FieldUpdate(guardBar, "selectedItemId", "editor")) }
                                                            )
                                                        }
                                                    )
                                                    switchTo(EventTriggers.onFailure(), guardP, target, FieldUpdate(guardLine, "text", "Free to move"))
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        },
                        panels = {
                            sectionPanels(guardP) { section ->
                                if (section == "editor") {
                                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                                        ToggleButton(
                                            id = guardDirty,
                                            checked = false,
                                            text = "Unsaved changes",
                                            events = { setText(EventTriggers.onCheck(), guardLine, "You have unsaved changes") }
                                        )
                                        Button(
                                            text = "Save",
                                            buttonType = outlinedButton(),
                                            events = { patch(EventTriggers.onClick(), FieldUpdate(guardDirty, "checked", false), FieldUpdate(guardLine, "text", "Saved")) }
                                        )
                                    }
                                }
                            }
                            SimpleText(id = guardLine, text = "Free to move", typography = typographyBodyLarge())
                        }
                    )
                    Button(
                        text = "Reset",
                        buttonType = textButton(),
                        events = { switchTo(EventTriggers.onClick(), guardP, "home", FieldUpdate(guardBar, "selectedItemId", "home"), FieldUpdate(guardDirty, "checked", false), FieldUpdate(guardLine, "text", "Free to move")) }
                    )
                }
            ),
            ShowroomUseCase(
                title = "A button inside a panel that moves the selection",
                scenario = "The Home panel has an Open settings button. It patches `selectedItemId` to settings and shows the Settings panel in the same event, so the highlighted item and the panel move together " +
                    "even though no one tapped the bar. Settings has a Back home button that does the reverse, so the two panels can be crossed in a loop and a tap on the bar still works afterwards.",
                code = """
                    Button(
                        text = "Open settings",
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("main_nav", inlineTileUpdateData("selectedItemId" to "settings"))
                                    update("panel_home", inlineTileUpdateData("visibility" to "GONE"))
                                    update("panel_settings", inlineTileUpdateData("visibility" to "VISIBLE"))
                                }
                            )
                        }
                    )
                """,
                demo = {
                    layout(
                        kind,
                        bar = { kind.draw(this, jumpBar) { sectionIds.forEach { s -> switchTo(kind.trigger(s), jumpP, s) } } },
                        panels = {
                            sectionPanels(jumpP) { section ->
                                if (section == "home") {
                                    Button(text = "Open settings", buttonType = outlinedButton(), events = { switchTo(EventTriggers.onClick(), jumpP, "settings", FieldUpdate(jumpBar, "selectedItemId", "settings")) })
                                }
                                if (section == "settings") {
                                    Button(text = "Back home", buttonType = outlinedButton(), events = { switchTo(EventTriggers.onClick(), jumpP, "home", FieldUpdate(jumpBar, "selectedItemId", "home")) })
                                }
                            }
                        }
                    )
                }
            ),
        ),
        related = listOf(
            tileRelation(if (kind.vertical) "NavigationBar" else "NavigationRail", if (kind.vertical) "The same destinations at the bottom" else "The same destinations on the side"),
            tileRelation("Tabs", "Sections inside one screen"),
            tileRelation("Badge", "Counts on a destination"),
            tileRelation("ModalNavigationDrawer", "More destinations than fit"),
            eventRelation("Navigate", "Take the user to the screen"),
            eventRelation("UpdateTiles", "Move the selection with `selectedItemId`"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "A tap moves the highlight in the client with no round trip and fires the item click with the item's id. Tapping the selected item fires it again."),
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "The bar never navigates by itself. Wire the click to a Navigate or to a patch, and when you refuse a move, patch `selectedItemId` back or the highlight lies. The tap has already moved the highlight in the client, so a patch sent inside the click handler itself is overwritten by the tap: the client applies the tap after the click events run, so move the selection back from a short timer (a few hundred milliseconds) and it wins."),
            ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Read other tiles in the handler, not the tile that was tapped. A guard that reads the toggle it depends on always sees the value before the tap."),
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`badgeText` on an item: null is no badge, an empty string is the small dot, any other value is the text. Items can also be bound to a screen with `screenId`, so the selection follows the back stack."),
        ),
    )
}

private fun tabsEditorial(): ShowroomEditorial {
    val tabIds = listOf("all", "open", "done")
    val tabNames = listOf("All", "Open", "Done")
    fun TileSchemaBuilderScope.tabPanels(prefix: String) {
        Column(arrangement = arrangeVerticallySpacedBy(4)) {
            tabIds.forEachIndexed { i, t ->
                SimpleText(id = "${prefix}_p_$t", text = "${tabNames[i]} tasks", typography = typographyBodyLarge(), visibility = if (i == 0) dev.catbit.mosaic.server.builder.tile.visible() else gone())
            }
        }
    }
    fun EventSchemaBuilderScope.pickTab(prefix: String, bar: String, tab: String, vararg more: FieldUpdate) {
        patch(
            EventTriggers.onTabItemClick(itemId = tab),
            *(listOf(FieldUpdate(bar, "selectedTabId", tab)) + tabIds.map { if (it == tab) shown("${prefix}_p_$it") else hidden("${prefix}_p_$it") } + more).toTypedArray()
        )
    }
    return ShowroomEditorial(
        summary = "A Material 3 tab row, fixed or scrollable, with primary or secondary emphasis, for sections of one screen.",
        overview = "Tabs draws one Tab per entry of `tabItems`. Each tab has an id, an optional label and icon, a `badgeText` and an `enabled` flag. `tabType` picks the emphasis, primary or secondary, and `scrollable` " +
            "picks the fixed row or the scrollable one. `selectedTabId` says which tab is selected, and a tap fires OnTabItemClick with the tab's id. The row does not choose the selected tab for the server: patch " +
            "`selectedTabId` in the click handler, together with whatever the tab shows, and the row and its content move as one.\n\nTabs are for sections of the same screen, and that makes them the place to " +
            "show a locked section. A tab that must not open yet is not disabled by a flag on the tab; the click handler checks the condition and either shows the section or moves the selection back.",
        use = listOf("Sections of one screen that share a header.", "A filter over a list: All, Open, Done.", "A secondary level inside a destination of a bar.", "A section that is locked until a condition is met."),
        avoid = listOf("Top-level destinations of the app: a bar or a rail.", "A single choice that is a setting: radio buttons or segmented buttons.", "More than a handful of tabs that do not scroll: set `scrollable`.", "Steps that must be taken in order without going back."),
        mainDemo = {
            Tabs(
                id = "tabs_try",
                selectedTabId = "all",
                scrollable = false,
                tabItems = { tabIds.forEachIndexed { i, t -> addTab(id = t, label = tabNames[i]) } },
                events = { tabIds.forEach { t -> pickTab("tabs_try", "tabs_try", t) } }
            )
            tabPanels("tabs_try")
            Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("tabs_try", "selectedTabId", "all"), shown("tabs_try_p_all"), hidden("tabs_try_p_open"), hidden("tabs_try_p_done")) })
        },
        useCases = listOf(
            ShowroomUseCase(
                title = "A payment tab that stays locked until the terms are accepted",
                scenario = "Three tabs, Details, Payment and Receipt. Tapping Payment reads the Accept terms checkbox: if it is checked the tab opens, otherwise the selection goes back to Details and a line says why. " +
                    "Accepting the terms writes a line, so the lock and its explanation are always visible together, and Reset unchecks the terms and returns to Details. The handler reads the checkbox, not the tab that was tapped.",
                code = """
                    Tabs(
                        id = "checkout_tabs",
                        selectedTabId = "details",
                        scrollable = false,
                        tabItems = {
                            addTab(id = "details", label = "Details")
                            addTab(id = "payment", label = "Payment")
                        },
                        events = {
                            GetData(
                                trigger = EventTriggers.onTabItemClick("payment"),
                                readings = { reading(dataSource = tile("terms", "checked"), accessMode = singleAccessMode("checked")) },
                                events = {
                                    EvaluateData(
                                        trigger = EventTriggers.onSuccess(),
                                        expression = incomingData().isTrue(),
                                        events = {
                                            UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("checkout_tabs", inlineTileUpdateData("selectedTabId" to "payment")) })
                                            UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("checkout_line", inlineTileUpdateData("text" to "Accept the terms first")) })
                                        }
                                    )
                                }
                            )
                        }
                    )
                """,
                demo = {
                    Tabs(
                        id = "tabs_checkout",
                        selectedTabId = "details",
                        scrollable = false,
                        tabItems = { addTab(id = "details", label = "Details"); addTab(id = "payment", label = "Payment"); addTab(id = "receipt", label = "Receipt") },
                        events = {
                            patch(EventTriggers.onTabItemClick(itemId = "details"), FieldUpdate("tabs_checkout", "selectedTabId", "details"), FieldUpdate("tabs_checkout_line", "text", "Details"))
                            patch(EventTriggers.onTabItemClick(itemId = "receipt"), FieldUpdate("tabs_checkout", "selectedTabId", "receipt"), FieldUpdate("tabs_checkout_line", "text", "Receipt"))
                            GetData(
                                trigger = EventTriggers.onTabItemClick(itemId = "payment"),
                                readings = { reading(dataSource = tile("tabs_checkout_terms", "checked"), accessMode = singleAccessMode("checked")) },
                                events = {
                                    EvaluateData(
                                        trigger = EventTriggers.onSuccess(),
                                        expression = incomingData().isTrue(),
                                        events = {
                                            patch(EventTriggers.onSuccess(), FieldUpdate("tabs_checkout", "selectedTabId", "payment"), FieldUpdate("tabs_checkout_line", "text", "Payment"))
                                            patch(
                                                EventTriggers.onFailure(), FieldUpdate("tabs_checkout_line", "text", "Accept the terms first"),
                                                events = {
                                                    StartCountdownTimer(
                                                        trigger = EventTriggers.onFailure(),
                                                        timerData = milliseconds(initial = 300, step = 100),
                                                        events = { patch(EventTriggers.onTimeFinish(), FieldUpdate("tabs_checkout", "selectedTabId", "details")) }
                                                    )
                                                }
                                            )
                                        }
                                    )
                                }
                            )
                        }
                    )
                    SimpleText(id = "tabs_checkout_line", text = "Details", typography = typographyBodyLarge())
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Checkbox(id = "tabs_checkout_terms", checked = false, events = { setText(EventTriggers.onCheck(), "tabs_checkout_line", "Terms accepted, Payment is open") })
                        SimpleText(text = "Accept terms", typography = typographyBodyLarge())
                    }
                    Button(
                        text = "Reset",
                        buttonType = textButton(),
                        events = { patch(EventTriggers.onClick(), FieldUpdate("tabs_checkout", "selectedTabId", "details"), FieldUpdate("tabs_checkout_terms", "checked", false), FieldUpdate("tabs_checkout_line", "text", "Details")) }
                    )
                }
            ),
            ShowroomUseCase(
                title = "Scrollable tabs with a badge",
                scenario = "Six categories do not fit a fixed row, so `scrollable` is true. The Inbox tab has a count badge. Tapping a tab selects it and writes which one is open, and Reset selects the first tab again, " +
                    "so the row can be scrolled and reset as often as needed.",
                code = """
                    Tabs(
                        id = "categories",
                        selectedTabId = "all",
                        scrollable = true,
                        tabItems = {
                            addTab(id = "all", label = "All")
                            addTab(id = "inbox", label = "Inbox", badgeText = "3")
                            addTab(id = "sent", label = "Sent")
                        }
                    )
                """,
                demo = {
                    val cats = listOf("all" to "All", "inbox" to "Inbox", "sent" to "Sent", "drafts" to "Drafts", "spam" to "Spam", "trash" to "Trash")
                    Tabs(
                        id = "tabs_cats",
                        selectedTabId = "all",
                        scrollable = true,
                        tabItems = { cats.forEach { (id, label) -> addTab(id = id, label = label, badgeText = if (id == "inbox") "3" else null) } },
                        events = { cats.forEach { (id, label) -> patch(EventTriggers.onTabItemClick(itemId = id), FieldUpdate("tabs_cats", "selectedTabId", id), FieldUpdate("tabs_cats_line", "text", "$label is open")) } }
                    )
                    SimpleText(id = "tabs_cats_line", text = "All is open", typography = typographyBodyLarge())
                    Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("tabs_cats", "selectedTabId", "all"), FieldUpdate("tabs_cats_line", "text", "All is open")) })
                }
            ),
        ),
        related = listOf(
            tileRelation("NavigationBar", "Top-level destinations"),
            tileRelation("SingleChoiceSegmentedButtonRow", "A compact exclusive choice"),
            tileRelation("Pager", "Swipeable sections"),
            tileRelation("Badge", "Counts on a tab"),
            eventRelation("UpdateTiles", "Patch `selectedTabId` and the content"),
            eventRelation("EvaluateData", "Guard a tab"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "OnTabItemClick fires with the tab's id. Patch `selectedTabId` in the handler, together with the content the tab shows."),
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "To refuse a tab, check the condition in the click handler and patch `selectedTabId` back. Read the other tile, never the tab that was tapped."),
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`badgeText` on a tab has three states: null is none, an empty string is the small dot and any other value is the text. The badge sits on the icon, or on the label when there is no icon."),
            ShowroomCalloutContent(ShowroomCalloutKind.TIP, "`scrollable` is required. `edgePadding` and `minTabWidth` apply only to scrollable rows, and `selectedTabId` that matches no tab selects the first."),
        ),
    )
}

private fun drawerItemEditorial(): ShowroomEditorial {
    val ids = listOf("di_inbox", "di_sent", "di_drafts")
    val names = listOf("Inbox", "Sent", "Drafts")
    val glyphs = listOf("inbox", "send", "draft")
    fun EventSchemaBuilderScope.choose(index: Int, lineId: String) {
        patch(
            EventTriggers.onClick(),
            *(ids.mapIndexed { i, id -> FieldUpdate(id, "selected", i == index) } + FieldUpdate(lineId, "text", "${names[index]} is open")).toTypedArray()
        )
    }
    return ShowroomEditorial(
        summary = "One destination of a navigation drawer: a label, an icon and a badge, drawn selected or not by the server.",
        overview = "NavigationDrawerItem is a single row of a drawer, with a required `label`, a required `selected` flag, an optional `icon` and an optional `badge` tile. Selection is driven by the server and " +
            "the tile keeps no state of its own: a tap fires OnClick, and the handler is expected to patch `selected` on this item and on the others. Optionally `screenId` and `navigatorId` bind the item to a screen, " +
            "so it is selected while that screen is on top of the navigator's back stack.\n\nBecause nothing moves the selection for you, a group of items is one piece of state. Every click must write the " +
            "selected flag of every item in the group, and a reset must write it again, or two items end up selected, or none.",
        use = listOf("The destinations inside a drawer, with a badge for counts.", "A vertical list of destinations where the selected one is highlighted.", "Items bound to screens with `screenId`.", "A group whose selection the server controls."),
        avoid = listOf("A bar with a few destinations: NavigationBar or NavigationRail.", "A row of a settings list: ListItem.", "A choice that is a form field: RadioButton.", "Items that nobody reacts to: they are only labels."),
        mainDemo = {
            Column(arrangement = arrangeVerticallySpacedBy(4), style = { size(width = fixedHorizontally(280), height = wrapVertically()) }) {
                ids.forEachIndexed { i, id ->
                    NavigationDrawerItem(id = id, label = names[i], selected = i == 0, icon = icon(glyphs[i]), events = { choose(i, "di_try_line") })
                }
            }
            SimpleText(id = "di_try_line", text = "Inbox is open", typography = typographyBodyLarge())
            Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), *(ids.mapIndexed { i, id -> FieldUpdate(id, "selected", i == 0) } + FieldUpdate("di_try_line", "text", "Inbox is open")).toTypedArray()) })
        },
        useCases = listOf(
            ShowroomUseCase(
                title = "A mailbox list with a badge that clears when it is opened",
                scenario = "The Inbox item carries a count badge. Opening Inbox selects it, unselects the others and hides the badge, and New mail shows the badge again with a count. Sent and Drafts only move the selection. " +
                    "Hiding the badge is idempotent, and Reset selects Inbox again and restores the badge, so the whole list can be replayed.",
                code = """
                    NavigationDrawerItem(
                        id = "box_inbox",
                        label = "Inbox",
                        selected = true,
                        icon = icon("inbox"),
                        badge = { Badge(id = "box_badge", content = "4") },
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("box_inbox", inlineTileUpdateData("selected" to true))
                                    update("box_sent", inlineTileUpdateData("selected" to false))
                                    update("box_badge", inlineTileUpdateData("visibility" to "GONE"))
                                }
                            )
                        }
                    )
                """,
                demo = {
                    val box = listOf("db_inbox" to "Inbox", "db_sent" to "Sent", "db_drafts" to "Drafts")
                    fun EventSchemaBuilderScope.open(index: Int, vararg more: FieldUpdate) {
                        patch(EventTriggers.onClick(), *(box.mapIndexed { i, b -> FieldUpdate(b.first, "selected", i == index) } + more).toTypedArray())
                    }
                    Column(arrangement = arrangeVerticallySpacedBy(4), style = { size(width = fixedHorizontally(280), height = wrapVertically()) }) {
                        NavigationDrawerItem(id = "db_inbox", label = "Inbox", selected = true, icon = icon("inbox"), badge = { Badge(id = "db_badge", content = "4") }, events = { open(0, hidden("db_badge")) })
                        NavigationDrawerItem(id = "db_sent", label = "Sent", selected = false, icon = icon("send"), events = { open(1) })
                        NavigationDrawerItem(id = "db_drafts", label = "Drafts", selected = false, icon = icon("draft"), events = { open(2) })
                    }
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Button(text = "New mail", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("db_badge", "content", "1"), shown("db_badge")) })
                        Button(
                            text = "Reset",
                            buttonType = textButton(),
                            events = { patch(EventTriggers.onClick(), FieldUpdate("db_inbox", "selected", true), FieldUpdate("db_sent", "selected", false), FieldUpdate("db_drafts", "selected", false), FieldUpdate("db_badge", "content", "4"), shown("db_badge")) }
                        )
                    }
                }
            ),
        ),
        related = listOf(
            tileRelation("ModalNavigationDrawer", "The drawer that holds these items"),
            tileRelation("PermanentNavigationDrawer", "A drawer that is always visible"),
            tileRelation("NavigationRail", "Destinations as a rail"),
            tileRelation("Badge", "The `badge` tile"),
            eventRelation("UpdateTiles", "Patch `selected` on every item"),
            eventRelation("Navigate", "Take the user to the destination"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "OnClick fires when the item is tapped. The tile keeps no selection state, so the selection is whatever `selected` the server last wrote."),
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "A click must write `selected` on every item of the group. Writing only the tapped item leaves two items selected."),
            ShowroomCalloutContent(ShowroomCalloutKind.TIP, "`screenId` and `navigatorId` bind the item to a screen, so it is selected while that screen is on top of the navigator."),
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`badge` is any tile, usually a Badge. Hide it by `visibility` instead of showing a zero."),
        ),
    )
}
