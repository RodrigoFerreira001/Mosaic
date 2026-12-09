package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelated
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSectionTitle
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.navigationItemColors
import dev.catbit.mosaic.server.builder.style.navigationItemIconPositionStart
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.navigation.ShortNavigationBar
import dev.catbit.mosaic.server.builder.tile.builders.navigation.shortNavigationBarCentered

object ShortNavigationBarTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "ShortNavigationBar"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 (expressive, experimental) short navigation bar. The selected item moves on the client with no round trip and OnNavigationBarItemClick carries the item id."
            )

            ShowroomSectionTitle("items, selectedItemId")
            ShowroomDemoCard(title = "Three items") {
                ShortNavigationBar(selectedItemId = "home") {
                    addItem(id = "home", icon = icon("home"), label = "Home")
                    addItem(id = "search", icon = icon("search"), label = "Search", badgeText = "")
                    addItem(id = "library", icon = icon("video_library"), label = "Library", badgeText = "3")
                }
            }

            ShowroomSectionTitle("arrangement, iconPosition")
            ShowroomDemoCard(title = "Centered items with the icon before the label") {
                ShortNavigationBar(
                    selectedItemId = "home",
                    arrangement = shortNavigationBarCentered(),
                    iconPosition = navigationItemIconPositionStart()
                ) {
                    addItem(id = "home", icon = icon("home"), label = "Home")
                    addItem(id = "search", icon = icon("search"), label = "Search", badgeText = "")
                    addItem(id = "library", icon = icon("video_library"), label = "Library", badgeText = "3")
                }
            }

            ShowroomSectionTitle("containerColor, contentColor, itemColors")
            ShowroomDemoCard(title = "Tertiary colors") {
                ShortNavigationBar(
                    selectedItemId = "home",
                    containerColor = color(themeColorTertiaryContainer()),
                    itemColors = navigationItemColors(
                        selectedIconColor = color(themeColorOnTertiary()),
                        selectedTextColor = color(themeColorOnTertiaryContainer()),
                        selectedIndicatorColor = color(themeColorTertiary())
                    )
                ) {
                    addItem(id = "home", icon = icon("home"), label = "Home")
                    addItem(id = "search", icon = icon("search"), label = "Search", badgeText = "")
                    addItem(id = "library", icon = icon("video_library"), label = "Library", badgeText = "3")
                }
            }

            ShowroomSectionTitle("item enabled, selectedIcon")
            ShowroomDemoCard(title = "A disabled item and a different selected icon") {
                ShortNavigationBar(selectedItemId = "home") {
                    addItem(id = "home", icon = icon("home"), selectedIcon = icon("house"), label = "Home")
                    addItem(id = "locked", icon = icon("lock"), label = "Locked", enabled = false)
                }
            }

            ShowroomSectionTitle("Triggers")
            ShowroomNote("OnNavigationBarItemClick carries the id of the tapped item.")
            ShowroomDemoCard(title = "Tapping Search shows a snackbar (the trigger is bound to that item id; the other items only move the selection)") {
                ShortNavigationBar(
                    selectedItemId = "home",
                    events = { DisplaySnackbar(trigger = EventTriggers.onNavigationBarItemClick("search"), message = "Search tapped") }
                ) {
                    addItem(id = "home", icon = icon("home"), label = "Home")
                    addItem(id = "search", icon = icon("search"), label = "Search", badgeText = "")
                    addItem(id = "library", icon = icon("video_library"), label = "Library", badgeText = "3")
                }
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                ShortNavigationBar(selectedItemId = "home") {
                    addItem(id = "home", icon = icon("home"), label = "Home")
                    addItem(id = "search", icon = icon("search"), label = "Search", badgeText = "")
                    addItem(id = "library", icon = icon("video_library"), label = "Library", badgeText = "3")
                }
                """
            )

            ShowroomSectionTitle("Following the navigation")
            ShowroomNote(
                "Give an item screenId (and navigatorId, root when omitted) and the highlight stops depending on taps alone: " +
                    "it is the item whose screen is on top of its navigator's back stack, so it also follows deep links, the address bar, " +
                    "a reload and back navigation. A detail pushed over the tab leaves highlighted the item of the nearest screen below it, and selectedItemId " +
                    "applies when no screen of the stack belongs to an item. Without any screenId nothing changes."
            )
            ShowroomCode(
                """
                addItem(id = "home", icon = icon("home"), label = "Home", screenId = "home")
                """
            )

            ShowroomRelated(
                names = listOf("NavigationBar", "WideNavigationRail", "NavigationRail"),
                destination = "tileDetails"
            )
        }
    }
}
