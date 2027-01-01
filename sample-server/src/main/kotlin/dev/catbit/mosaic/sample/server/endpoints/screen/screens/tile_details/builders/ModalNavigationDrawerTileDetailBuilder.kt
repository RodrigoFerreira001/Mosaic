package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.navigationDrawerItemColors
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.navigation.ModalNavigationDrawer
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationDrawerItem
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object ModalNavigationDrawerTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "ModalNavigationDrawer"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 navigation drawer: a drawer that slides over the content with a scrim. The open state is kept on the client, a server update of opened replaces it, and OnDrawerOpen and OnDrawerClose fire on every change.",
            code = """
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
                """,
            related = listOf(
            tileRelation("NavigationDrawerItem"),
            tileRelation("PermanentNavigationDrawer"),
            tileRelation("NavigationRail"),
            ),
            variations = {
                ShowroomSubheading("drawerContent, content, opened")
                ShowroomDemoCard(title = "Opened by a button") {
                    ModalNavigationDrawer(
                        id = "modal_basic_demo",
                        opened = false,
                        style = { size(width = fillHorizontally(), height = fixedVertically(320)) },
                        drawerContent = {
                            NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"), style = { padding(top = 12) })
                            NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
                            NavigationDrawerItem(label = "Trash", selected = false, icon = icon("delete"))
                        },
                        content = { OpenDrawerContent("Screen content", drawerId = "modal_basic_demo") }
                    )
                }

                ShowroomSubheading("gesturesEnabled")
                ShowroomDemoCard(title = "Swipe gestures off") {
                    ModalNavigationDrawer(
                        id = "modal_swipe_demo",
                        opened = false,
                        gesturesEnabled = false,
                        style = { size(width = fillHorizontally(), height = fixedVertically(320)) },
                        drawerContent = {
                            NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"), style = { padding(top = 12) })
                            NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
                            NavigationDrawerItem(label = "Trash", selected = false, icon = icon("delete"))
                            Button(
                                text = "Close drawer",
                                style = { padding(horizontal = 16, vertical = 8) },
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onClick(),
                                        updates = { update(tileId = "modal_swipe_demo", updateData = inlineTileUpdateData("opened" to false)) }
                                    )
                                }
                            )
                        },
                        content = {
                            SimpleText(text = "Swipe and scrim tap are off: open it here, close it with the button inside the drawer", style = { padding(horizontal = 16, vertical = 16) })
                            Button(
                                text = "Open drawer",
                                style = { padding(horizontal = 16, vertical = 8) },
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onClick(),
                                        updates = { update(tileId = "modal_swipe_demo", updateData = inlineTileUpdateData("opened" to true)) }
                                    )
                                }
                            )
                        }
                    )
                }

                ShowroomSubheading("drawerShape, drawerContainerColor, drawerContentColor, drawerTonalElevation, scrimColor")
                ShowroomDemoCard(title = "Tertiary sheet") {
                    ModalNavigationDrawer(
                        id = "modal_sheet_demo",
                        opened = false,
                        scrimColor = color(themeColorTertiary(), alpha = 0.5f),
                        drawerShape = roundedCornerShape(all = 24),
                        drawerContainerColor = color(themeColorTertiaryContainer()),
                        drawerContentColor = color(themeColorOnTertiaryContainer()),
                        style = { size(width = fillHorizontally(), height = fixedVertically(320)) },
                        drawerContent = {
                            NavigationDrawerItem(
                                label = "Inbox",
                                selected = true,
                                icon = icon("inbox"),
                                style = { padding(top = 12) },
                                colors = navigationDrawerItemColors(
                                    selectedContainerColor = color(themeColorTertiary()),
                                    selectedIconColor = color(themeColorOnTertiary()),
                                    selectedTextColor = color(themeColorOnTertiary())
                                )
                            )
                            NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
                            NavigationDrawerItem(label = "Trash", selected = false, icon = icon("delete"))
                        },
                        content = { OpenDrawerContent("Screen content", drawerId = "modal_sheet_demo") }
                    )
                }

                ShowroomSubheading("Triggers")
                ShowroomNote("OnDrawerOpen and OnDrawerClose fire when the drawer opens and closes.")
                ShowroomDemoCard(title = "Opening and closing show a snackbar") {
                    ModalNavigationDrawer(
                        id = "modal_trigger_demo",
                        opened = false,
                        events = {
                            DisplaySnackbar(trigger = EventTriggers.onDrawerOpen(), message = "Drawer opened")
                            DisplaySnackbar(trigger = EventTriggers.onDrawerClose(), message = "Drawer closed")
                        },
                        style = { size(width = fillHorizontally(), height = fixedVertically(320)) },
                        drawerContent = {
                            NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"), style = { padding(top = 12) })
                            NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
                            NavigationDrawerItem(label = "Trash", selected = false, icon = icon("delete"))
                        },
                        content = {
                            SimpleText(text = "Open the drawer, then close it with a tap outside", style = { padding(horizontal = 16, vertical = 16) })
                            Button(
                                text = "Open drawer",
                                style = { padding(horizontal = 16, vertical = 8) },
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onClick(),
                                        updates = { update(tileId = "modal_trigger_demo", updateData = inlineTileUpdateData("opened" to true)) }
                                    )
                                }
                            )
                        }
                    )
                }
            }
        )
    }

    private fun TileSchemaBuilderScope.OpenDrawerContent(text: String, drawerId: String) {
        SimpleText(text = text, style = { padding(horizontal = 16, vertical = 16) })
        Button(
            text = "Open drawer",
            style = { padding(horizontal = 16, vertical = 8) },
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update(tileId = drawerId, updateData = inlineTileUpdateData("opened" to true)) }
                )
            }
        )
    }
}
