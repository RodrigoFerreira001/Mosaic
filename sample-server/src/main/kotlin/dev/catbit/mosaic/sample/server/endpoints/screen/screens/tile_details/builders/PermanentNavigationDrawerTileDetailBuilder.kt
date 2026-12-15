package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.navigationDrawerItemColors
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationDrawerItem
import dev.catbit.mosaic.server.builder.tile.builders.navigation.PermanentNavigationDrawer
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object PermanentNavigationDrawerTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "PermanentNavigationDrawer"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 permanent navigation drawer: the sheet is always visible beside the content, so it has no open state and fires no trigger.",
            code = """
                PermanentNavigationDrawer(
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
            tileRelation("ModalNavigationDrawer"),
            tileRelation("DismissibleNavigationDrawer"),
            ),
            variations = {
                ShowroomSubheading("drawerContent, content")
                ShowroomDemoCard(title = "A fixed drawer with items") {
                    PermanentNavigationDrawer(
                        style = { size(width = fillHorizontally(), height = fixedVertically(320)) },
                        drawerContent = {
                            NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"), style = { padding(top = 12) })
                            NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
                            NavigationDrawerItem(label = "Trash", selected = false, icon = icon("delete"))
                        },
                        content = { SimpleText(text = "Screen content", style = { padding(horizontal = 16, vertical = 16) }) }
                    )
                }

                ShowroomSubheading("drawerShape, drawerContainerColor, drawerContentColor, drawerTonalElevation")
                ShowroomDemoCard(title = "Tertiary sheet") {
                    PermanentNavigationDrawer(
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
                        content = { SimpleText(text = "Screen content", style = { padding(horizontal = 16, vertical = 16) }) }
                    )
                }

            
            }
        )
    }
}
