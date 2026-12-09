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
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallyToBottom
import dev.catbit.mosaic.server.builder.style.navigationItemColors
import dev.catbit.mosaic.server.builder.style.navigationItemIconPositionTop
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.style.wideNavigationRailColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.navigation.WideNavigationRail

object WideNavigationRailTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "WideNavigationRail"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 (expressive, experimental) wide navigation rail: collapsed to a narrow rail or expanded with labels beside the icons. The selected item moves on the client and OnNavigationRailItemClick carries its id."
            )

            ShowroomSectionTitle("items, selectedItemId")
            ShowroomDemoCard(title = "A collapsed rail") {
                WideNavigationRail(selectedItemId = "home", style = { size(width = wrapHorizontally(), height = fixedVertically(320)) }) {
                    addItem(id = "home", icon = icon("home"), label = "Home")
                    addItem(id = "search", icon = icon("search"), label = "Search", badgeText = "")
                    addItem(id = "library", icon = icon("video_library"), label = "Library", badgeText = "3")
                }
            }

            ShowroomSectionTitle("expanded")
            ShowroomDemoCard(title = "Expanded with labels beside the icons") {
                WideNavigationRail(selectedItemId = "home", expanded = true, style = { size(width = wrapHorizontally(), height = fixedVertically(320)) }) {
                    addItem(id = "home", icon = icon("home"), label = "Home")
                    addItem(id = "search", icon = icon("search"), label = "Search", badgeText = "")
                    addItem(id = "library", icon = icon("video_library"), label = "Library", badgeText = "3")
                }
            }

            ShowroomSectionTitle("header")
            ShowroomDemoCard(title = "A menu button as the header") {
                WideNavigationRail(
                    selectedItemId = "home",
                    header = { IconButton(icon = icon("menu"), style = { padding(start = 24) }) },
                    style = { size(width = wrapHorizontally(), height = fixedVertically(400)) }
                ) {
                    addItem(id = "home", icon = icon("home"), label = "Home")
                    addItem(id = "search", icon = icon("search"), label = "Search", badgeText = "")
                    addItem(id = "library", icon = icon("video_library"), label = "Library", badgeText = "3")
                }
            }

            ShowroomSectionTitle("shape, colors, itemColors, arrangement, contentPadding, iconPosition")
            ShowroomDemoCard(title = "Tertiary colors, items at the bottom") {
                WideNavigationRail(
                    selectedItemId = "home",
                    shape = roundedCornerShape(all = 24),
                    colors = wideNavigationRailColors(containerColor = color(themeColorTertiaryContainer())),
                    itemColors = navigationItemColors(
                        selectedIconColor = color(themeColorOnTertiary()),
                        selectedTextColor = color(themeColorOnTertiaryContainer()),
                        selectedIndicatorColor = color(themeColorTertiary())
                    ),
                    arrangement = arrangeVerticallyToBottom(),
                    contentPadding = paddingValues(all = 8),
                    iconPosition = navigationItemIconPositionTop(),
                    style = { size(width = wrapHorizontally(), height = fixedVertically(320)) }
                ) {
                    addItem(id = "home", icon = icon("home"), label = "Home")
                    addItem(id = "search", icon = icon("search"), label = "Search", badgeText = "")
                    addItem(id = "library", icon = icon("video_library"), label = "Library", badgeText = "3")
                }
            }

            ShowroomSectionTitle("Triggers")
            ShowroomNote("OnNavigationRailItemClick carries the id of the tapped item.")
            ShowroomDemoCard(title = "Tapping Search shows a snackbar (the trigger is bound to that item id; the other items only move the selection)") {
                WideNavigationRail(
                    selectedItemId = "home",
                    events = { DisplaySnackbar(trigger = EventTriggers.onNavigationRailItemClick("search"), message = "Search tapped") },
                    style = { size(width = wrapHorizontally(), height = fixedVertically(320)) }
                ) {
                    addItem(id = "home", icon = icon("home"), label = "Home")
                    addItem(id = "search", icon = icon("search"), label = "Search", badgeText = "")
                    addItem(id = "library", icon = icon("video_library"), label = "Library", badgeText = "3")
                }
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                WideNavigationRail(selectedItemId = "home", style = { size(width = wrapHorizontally(), height = fixedVertically(320)) }) {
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
                names = listOf("NavigationRail", "ShortNavigationBar", "ModalNavigationDrawer"),
                destination = "tileDetails"
            )
        }
    }
}
