package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.tile.builders.navigation.tabIndicator
import dev.catbit.mosaic.server.builder.tile.builders.navigation.tabDivider
import dev.catbit.mosaic.server.builder.tile.builders.navigation.secondaryTabs
import dev.catbit.mosaic.server.builder.tile.builders.navigation.iconBeforeLabel
import dev.catbit.mosaic.server.builder.tile.builders.navigation.iconAboveLabel
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.TabsTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.navigation.Tabs
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object TabsTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "Tabs"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 tab row in 4 variants (PRIMARY/SECONDARY × fixed/scrollable) — " +
                    "secondary navigation within a screen. selectedTabId is 100% server-controlled. " +
                    "OnTabItemClick carries the clicked tab's id — it's up to the server to respond with " +
                    "UpdateTiles swapping selectedTabId (and, typically, the content below the tabs).",
            code = """
                Tabs(
                    id = "contentTabs",
                    selectedTabId = "all",
                    tabType = TabsTileSchema.Type.PRIMARY,
                    tabItems = {
                        addTab(id = "all", label = "All")
                        addTab(id = "active", label = "Active")
                    },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onTabItemClick(itemId = "all"),
                            updates = { update(tileId = "contentTabs", updateData = inlineTileUpdateData("selectedTabId" to "all")) }
                        )
                    }
                )
                """,
            related = listOf(
            tileRelation("NavigationBar"),
            tileRelation("Pager"),
            tileRelation("FilterChip"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Switch tabs — selectedTabId and the text below really change") {
                    Tabs(
                        unselectedContentColor = color(themeColorOnSurfaceVariant()),
                        id = "tabs_demo",
                        selectedTabId = "all",
                        tabType = TabsTileSchema.Type.PRIMARY,
                        tabItems = {
                            addTab(id = "all", label = "All")
                            addTab(id = "active", label = "Active")
                            addTab(id = "archived", label = "Archived")
                        },
                        events = {
                            listOf("all" to "All", "active" to "Active", "archived" to "Archived").forEach { (id, label) ->
                                UpdateTiles(
                                    trigger = EventTriggers.onTabItemClick(itemId = id),
                                    updates = {
                                        update(tileId = "tabs_demo", updateData = inlineTileUpdateData("selectedTabId" to id))
                                        update(tileId = "tabs_demo_content", updateData = inlineTileUpdateData("text" to "Showing: $label"))
                                    }
                                )
                            }
                        }
                    )
                    SimpleText(id = "tabs_demo_content", text = "Showing: All")
                }

                ShowroomSubheading("tabType = SECONDARY, icons, and badges")
                ShowroomDemoCard(title = "Secondary emphasis, one icon-only tab, one dot badge, one text badge") {
                    Tabs(
                        unselectedContentColor = color(themeColorOnSurfaceVariant()),
                        id = "tabs_secondary_demo",
                        selectedTabId = "inbox",
                        tabType = TabsTileSchema.Type.SECONDARY,
                        tabItems = {
                            addTab(id = "inbox", label = "Inbox", icon = icon("inbox"), badgeText = "12")
                            addTab(id = "starred", label = "Starred", icon = icon("star"), badgeText = "")
                            addTab(id = "sent", icon = icon("send"))
                        }
                    )
                }

                ShowroomSubheading("scrollable = true — more tabs than fit the width")
                ShowroomDemoCard(title = "6 tabs in a PRIMARY, scrollable row inside a 360dp box: scroll sideways to reach the last ones") {
                    Tabs(
                        style = { size(width = fillHorizontally(max = 360), height = wrapVertically()) },
                        unselectedContentColor = color(themeColorOnSurfaceVariant()),
                        id = "tabs_scrollable_demo",
                        selectedTabId = "tab_0",
                        tabType = TabsTileSchema.Type.PRIMARY,
                        scrollable = true,
                        tabItems = {
                            repeat(6) { i -> addTab(id = "tab_$i", label = "Category ${i + 1}") }
                        }
                    )
                }

                ShowroomSubheading("containerColor, contentColor, selectedContentColor, unselectedContentColor")
                ShowroomDemoCard(title = "A tinted row with its own selected and unselected content colors") {
                    Tabs(
                        selectedTabId = "one",
                        containerColor = color(themeColorPrimaryContainer()),
                        contentColor = color(themeColorOnPrimaryContainer()),
                        selectedContentColor = color(themeColorPrimary()),
                        unselectedContentColor = color(themeColorOnPrimaryContainer()),
                        tabItems = {
                            addTab(id = "one", label = "One")
                            addTab(id = "two", label = "Two")
                        }
                    )
                }

                ShowroomSubheading("indicator and divider")
                ShowroomDemoCard(title = "A thick tertiary indicator and a colored 3dp divider; a secondary row takes the indicator's color and height only") {
                    Tabs(
                        unselectedContentColor = color(themeColorOnSurfaceVariant()),
                        selectedTabId = "one",
                        indicator = tabIndicator(color = color(themeColorTertiary()), height = 6, shape = roundedCornerShape(all = 3)),
                        divider = tabDivider(color = color(themeColorTertiary()), thickness = 3),
                        tabItems = {
                            addTab(id = "one", label = "One")
                            addTab(id = "two", label = "Two")
                        }
                    )
                    Tabs(
                        unselectedContentColor = color(themeColorOnSurfaceVariant()),
                        selectedTabId = "one",
                        tabType = secondaryTabs(),
                        indicator = tabIndicator(color = color(themeColorTertiary()), height = 4),
                        divider = tabDivider(visible = false),
                        tabItems = {
                            addTab(id = "one", label = "One")
                            addTab(id = "two", label = "Two")
                        }
                    )
                }

                ShowroomSubheading("iconPosition")
                ShowroomDemoCard(title = "iconAboveLabel() (default) stacks the icon over the label; iconBeforeLabel() puts them on one line") {
                    Tabs(
                        unselectedContentColor = color(themeColorOnSurfaceVariant()),
                        selectedTabId = "home",
                        iconPosition = iconAboveLabel(),
                        tabItems = {
                            addTab(id = "home", label = "Home", icon = icon("home"))
                            addTab(id = "search", label = "Search", icon = icon("search"))
                        }
                    )
                    Tabs(
                        unselectedContentColor = color(themeColorOnSurfaceVariant()),
                        selectedTabId = "home",
                        iconPosition = iconBeforeLabel(),
                        tabItems = {
                            addTab(id = "home", label = "Home", icon = icon("home"))
                            addTab(id = "search", label = "Search", icon = icon("search"))
                        }
                    )
                }

                ShowroomSubheading("edgePadding, minTabWidth, enabled")
                ShowroomDemoCard(title = "A scrollable row with 8dp before the first tab and a 120dp minimum tab width; the last tab is disabled, so tapping it does nothing (Compose does not dim a disabled Tab)") {
                    Tabs(
                        unselectedContentColor = color(themeColorOnSurfaceVariant()),
                        selectedTabId = "one",
                        scrollable = true,
                        edgePadding = 8,
                        minTabWidth = 120,
                        tabItems = {
                            addTab(id = "one", label = "One")
                            addTab(id = "two", label = "Two")
                            addTab(id = "three", label = "Three", enabled = false)
                        }
                    )
                }

            
            }
        )
    }
}
