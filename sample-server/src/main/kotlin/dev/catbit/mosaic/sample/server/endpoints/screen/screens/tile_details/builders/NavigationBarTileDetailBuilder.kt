package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.style.navigationBarItemColors
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.containerInsetsNavigationBar
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationBar
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object NavigationBarTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "NavigationBar"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 NavigationBar with a fixed set of destinations — bottom navigation " +
                    "with 2 to 5 items (it's what powers this sample's main navigation). selectedItemId is " +
                    "fully server-controlled — icon fill (filled vs. outlined) is decided by comparing each " +
                    "item's id to selectedItemId.",
            code = """
                NavigationBar(
                    id = "bottomNav",
                    selectedItemId = "home",
                    items = {
                        item(id = "home", icon = icon("home"), label = "Home")
                        item(id = "search", icon = icon("search"), label = "Search")
                        item(id = "profile", icon = icon("person"), label = "Profile")
                    },
                    events = {
                        Navigate(trigger = EventTriggers.onNavigationBarItemClick(itemId = "home"), destination = "home")
                        Navigate(trigger = EventTriggers.onNavigationBarItemClick(itemId = "search"), destination = "search")
                    }
                )
                """,
            related = listOf(
            tileRelation("NavigationRail"),
            tileRelation("Tabs"),
            tileRelation("BottomAppBar"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Switch items — selectedItemId actually changes") {
                    NavigationBar(
                        id = "nav_bar_demo",
                        selectedItemId = "home",
                        items = {
                            item(id = "home", icon = icon("home"), label = "Home")
                            item(id = "search", icon = icon("search"), label = "Search")
                            item(id = "profile", icon = icon("person"), label = "Profile")
                        },
                        events = {
                            listOf("home", "search", "profile").forEach { id ->
                                UpdateTiles(
                                    trigger = EventTriggers.onNavigationBarItemClick(itemId = id),
                                    updates = {
                                        update(tileId = "nav_bar_demo", updateData = inlineTileUpdateData("selectedItemId" to id))
                                        update(tileId = "nav_bar_demo_label", updateData = inlineTileUpdateData("text" to "Active: $id"))
                                    }
                                )
                            }
                        }
                    )
                    SimpleText(id = "nav_bar_demo_label", text = "Active: home")
                }

                ShowroomSubheading("containerColor, contentColor, tonalElevation, containerInsets")
                ShowroomDemoCard(title = "A tinted bar with 12dp elevation; containerInsets = containerInsetsNavigationBar() puts its background under the gesture bar") {
                    NavigationBar(
                        selectedItemId = "home",
                        containerColor = color(themeColorPrimaryContainer()),
                        contentColor = color(themeColorOnPrimaryContainer()),
                        tonalElevation = elevation(12),
                        containerInsets = containerInsetsNavigationBar(),
                        items = {
                            item(id = "home", icon = icon("home"), label = "Home")
                            item(id = "search", icon = icon("search"), label = "Search")
                        }
                    )
                }

                ShowroomSubheading("colors and alwaysShowLabel")
                ShowroomDemoCard(title = "A custom indicator color, and alwaysShowLabel = false showing only the selected label") {
                    NavigationBar(
                        selectedItemId = "home",
                        colors = navigationBarItemColors(indicatorColor = color(themeColorTertiaryContainer())),
                        alwaysShowLabel = false,
                        items = {
                            item(id = "home", icon = icon("home"), label = "Home")
                            item(id = "search", icon = icon("search"), label = "Search")
                            item(id = "profile", icon = icon("person"), label = "Profile")
                        }
                    )
                }

                ShowroomSubheading("Item enabled, badgeText, selectedIcon")
                ShowroomDemoCard(title = "A text badge, a dot badge, a different selected icon and a disabled item") {
                    NavigationBar(
                        selectedItemId = "home",
                        items = {
                            item(id = "home", icon = icon("home"), label = "Home", selectedIcon = icon("star"))
                            item(id = "inbox", icon = icon("mail"), label = "Inbox", badgeText = "3")
                            item(id = "alerts", icon = icon("notifications"), label = "Alerts", badgeText = "")
                            item(id = "admin", icon = icon("lock"), label = "Admin", enabled = false)
                        }
                    )
                }

            
            }
        )
    }
}
