package dev.catbit.mosaic.sample.server.endpoints.screen.screens.navigation_lab

import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.endpoints.screen.ScreenBuilder
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateClearingStack
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.event.builders.overlays.navigation_drawer.DisplayNavigationDrawer
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationBar
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationDrawerItem
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationRail
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NestedNavigationGraph
import dev.catbit.mosaic.server.builder.tile.builders.navigation.ShortNavigationBar
import dev.catbit.mosaic.server.builder.tile.builders.navigation.Tabs
import dev.catbit.mosaic.server.builder.tile.builders.navigation.WideNavigationRail
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleSmall
import io.ktor.server.routing.RoutingCall

private const val LAB_NAVIGATOR = "lab"

private data class LabPage(val itemId: String, val screenId: String, val label: String, val iconName: String)

private val labPages = listOf(
    LabPage("a", "labA", "Alpha", "home"),
    LabPage("b", "labB", "Beta", "search"),
    LabPage("c", "labC", "Gamma", "settings")
)

private fun EventSchemaBuilderScope.goTo(trigger: dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger, pageId: String) {
    val page = labPages.first { it.itemId == pageId }
    NavigateClearingStack(trigger = trigger, navigatorId = LAB_NAVIGATOR, destination = page.screenId)
}

private fun TileSchemaBuilderScope.title(text: String) = SimpleText(text = text, typography = typographyTitleSmall())

private fun TileSchemaBuilderScope.note(text: String) = SimpleText(text = text, typography = typographyBodyMedium())

/**
 * A manual lab for the navigation-bound selection: every selection tile of the framework (Tabs,
 * NavigationBar, ShortNavigationBar, NavigationRail, WideNavigationRail and NavigationDrawerItem,
 * the last one both in the screen's own drawer and as a plain tile) is bound with `screenId` and
 * `navigatorId` to the one nested graph on the page, so each of them must highlight the page being
 * shown — after a tap, a deep link, the address bar, a reload, a rotation and the back button.
 */
object NavigationLabScreenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = screenId == "navigationLab"

    override suspend fun RoutingCall.build(): ScreenResponse = Screen(
        id = "navigationLab",
        navigationDrawerTiles = {
            labPages.forEach { page ->
                NavigationDrawerItem(
                    label = "Drawer: ${page.label}",
                    selected = false,
                    icon = icon(page.iconName),
                    screenId = page.screenId,
                    navigatorId = LAB_NAVIGATOR,
                    events = { goTo(EventTriggers.onClick(), page.itemId) }
                )
            }
        }
    ) {
        Column(
            style = {
                size(width = fillHorizontally(), height = fillVertically())
                windowInsets(windowInsetsSystemBars())
                padding(horizontal = 12, vertical = 8)
            },
            scrollable = true
        ) {
            title("Navigation-bound selection lab")
            note(
                "Every control below is bound to the nested graph \"$LAB_NAVIGATOR\". Tap any of them, use the deep links " +
                    "(lab, lab/a, lab/b, lab/c, lab/b/detail), edit the address bar, reload or rotate: all of them must " +
                    "highlight the same page. The detail page belongs to no item, so the item of the page below it stays highlighted (the drawer items, standing alone, are not)."
            )

            Button(
                text = "Open the screen's drawer",
                events = { DisplayNavigationDrawer(trigger = EventTriggers.onClick()) }
            )

            title("Tabs")
            Tabs(
                selectedTabId = "a",
                events = { labPages.forEach { goTo(EventTriggers.onTabItemClick(it.itemId), it.itemId) } },
                tabItems = {
                    labPages.forEach { addTab(id = it.itemId, label = it.label, screenId = it.screenId, navigatorId = LAB_NAVIGATOR) }
                }
            )

            title("NavigationBar")
            NavigationBar(
                selectedItemId = "a",
                events = { labPages.forEach { goTo(EventTriggers.onNavigationBarItemClick(it.itemId), it.itemId) } },
                items = {
                    labPages.forEach { item(id = it.itemId, icon = icon(it.iconName), label = it.label, screenId = it.screenId, navigatorId = LAB_NAVIGATOR) }
                }
            )

            title("ShortNavigationBar")
            ShortNavigationBar(
                selectedItemId = "a",
                events = { labPages.forEach { goTo(EventTriggers.onNavigationBarItemClick(it.itemId), it.itemId) } },
                items = {
                    labPages.forEach { addItem(id = it.itemId, icon = icon(it.iconName), label = it.label, screenId = it.screenId, navigatorId = LAB_NAVIGATOR) }
                }
            )

            title("NavigationRail and WideNavigationRail")
            Row(style = { size(width = fillHorizontally(), height = fixedVertically(300)) }) {
                NavigationRail(
                    selectedItemId = "a",
                    events = { labPages.forEach { goTo(EventTriggers.onNavigationRailItemClick(it.itemId), it.itemId) } },
                    items = {
                        labPages.forEach { addItem(id = it.itemId, icon = icon(it.iconName), label = it.label, screenId = it.screenId, navigatorId = LAB_NAVIGATOR) }
                    }
                )
                WideNavigationRail(
                    selectedItemId = "a",
                    expanded = true,
                    events = { labPages.forEach { goTo(EventTriggers.onNavigationRailItemClick(it.itemId), it.itemId) } },
                    items = {
                        labPages.forEach { addItem(id = it.itemId, icon = icon(it.iconName), label = it.label, screenId = it.screenId, navigatorId = LAB_NAVIGATOR) }
                    }
                )
            }

            title("NavigationDrawerItem (as tiles)")
            labPages.forEach { page ->
                NavigationDrawerItem(
                    label = "Tile: ${page.label}",
                    selected = false,
                    icon = icon(page.iconName),
                    screenId = page.screenId,
                    navigatorId = LAB_NAVIGATOR,
                    events = { goTo(EventTriggers.onClick(), page.itemId) }
                )
            }

            title("The page being shown")
            NestedNavigationGraph(
                navigatorId = LAB_NAVIGATOR,
                startEntryId = "labA",
                style = { size(width = fillHorizontally(), height = fixedVertically(220)) },
                entries = {
                    labPages.forEach { page ->
                        entry(
                            screenId = page.screenId,
                            initialEvents = {},
                            initialTiles = {
                                Column {
                                    title("Page ${page.label}")
                                    Button(
                                        text = "Open detail (push)",
                                        events = {
                                            Navigate(
                                                trigger = EventTriggers.onClick(),
                                                destination = "labDetail",
                                                navigatorId = LAB_NAVIGATOR
                                            )
                                        }
                                    )
                                }
                            }
                        )
                    }
                    entry(
                        screenId = "labDetail",
                        initialEvents = {},
                        initialTiles = {
                            Column {
                                title("Detail (belongs to no item)")
                                Button(
                                    text = "Back",
                                    events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = LAB_NAVIGATOR) }
                                )
                            }
                        }
                    )
                }
            )
        }
    }
}
