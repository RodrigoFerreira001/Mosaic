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
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.navigation.ModalNavigationDrawer
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationDrawerItem
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object ModalNavigationDrawerTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "ModalNavigationDrawer"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 navigation drawer: a drawer that slides over the content with a scrim. The open state is kept on the client, a server update of opened replaces it, and OnDrawerOpen and OnDrawerClose fire on every change."
            )

            ShowroomSectionTitle("drawerContent, content, opened")
            ShowroomDemoCard(title = "Starts open") {
                ModalNavigationDrawer(
                    opened = true,
                    style = { size(width = fillHorizontally(), height = fixedVertically(320)) },
                    drawerContent = {
                        NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"))
                        NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
                        NavigationDrawerItem(label = "Trash", selected = false, icon = icon("delete"))
                    },
                    content = { SimpleText(text = "Screen content", style = { padding(horizontal = 16, vertical = 16) }) }
                )
            }

            ShowroomSectionTitle("gesturesEnabled")
            ShowroomDemoCard(title = "Swipe gestures off") {
                ModalNavigationDrawer(
                    opened = false,
                    gesturesEnabled = false,
                    style = { size(width = fillHorizontally(), height = fixedVertically(320)) },
                    drawerContent = {
                        NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"))
                        NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
                        NavigationDrawerItem(label = "Trash", selected = false, icon = icon("delete"))
                    },
                    content = { SimpleText(text = "Swipe is off", style = { padding(horizontal = 16, vertical = 16) }) }
                )
            }

            ShowroomSectionTitle("drawerShape, drawerContainerColor, drawerContentColor, drawerTonalElevation, scrimColor")
            ShowroomDemoCard(title = "Tertiary sheet") {
                ModalNavigationDrawer(
                    opened = true,
                    scrimColor = color(themeColorTertiary()),
                    drawerShape = roundedCornerShape(all = 24),
                    drawerContainerColor = color(themeColorTertiaryContainer()),
                    drawerContentColor = color(themeColorOnTertiaryContainer()),
                    style = { size(width = fillHorizontally(), height = fixedVertically(320)) },
                    drawerContent = {
                        NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"))
                        NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
                        NavigationDrawerItem(label = "Trash", selected = false, icon = icon("delete"))
                    },
                    content = { SimpleText(text = "Screen content", style = { padding(horizontal = 16, vertical = 16) }) }
                )
            }

            ShowroomSectionTitle("Triggers")
            ShowroomNote("OnDrawerOpen and OnDrawerClose fire when the drawer opens and closes.")
            ShowroomDemoCard(title = "Closing shows a snackbar") {
                ModalNavigationDrawer(
                    opened = true,
                    events = { DisplaySnackbar(trigger = EventTriggers.onDrawerClose(), message = "Drawer closed") },
                    style = { size(width = fillHorizontally(), height = fixedVertically(320)) },
                    drawerContent = {
                        NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"))
                        NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
                        NavigationDrawerItem(label = "Trash", selected = false, icon = icon("delete"))
                    },
                    content = { SimpleText(text = "Close the drawer", style = { padding(horizontal = 16, vertical = 16) }) }
                )
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                ModalNavigationDrawer(
                    opened = true,
                    style = { size(width = fillHorizontally(), height = fixedVertically(320)) },
                    drawerContent = {
                        NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"))
                        NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
                        NavigationDrawerItem(label = "Trash", selected = false, icon = icon("delete"))
                    },
                    content = { SimpleText(text = "Screen content", style = { padding(horizontal = 16, vertical = 16) }) }
                )
                """
            )

            ShowroomRelated(
                names = listOf("NavigationDrawerItem", "PermanentNavigationDrawer", "NavigationRail"),
                destination = "tileDetails"
            )
        }
    }
}
