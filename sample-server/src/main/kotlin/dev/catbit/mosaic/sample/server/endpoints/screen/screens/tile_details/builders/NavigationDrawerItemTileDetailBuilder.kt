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
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.navigationDrawerItemColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationDrawerItem
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object NavigationDrawerItemTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "NavigationDrawerItem"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 navigation drawer item: a destination with a label, an optional icon and badge. The server drives the selection; a tap fires OnClick.",
            code = """
                Column(arrangement = arrangeVerticallySpacedBy(4), style = { size(width = fixedHorizontally(280), height = wrapVertically()) }) {
                    NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"))
                    NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
                }
                """,
            related = listOf(
            tileRelation("ModalNavigationDrawer"),
            tileRelation("DismissibleNavigationDrawer"),
            tileRelation("PermanentNavigationDrawer"),
            ),
            variations = {
                ShowroomSubheading("label, selected, icon")
                ShowroomDemoCard(title = "A selected and an unselected item") {
                    Column(arrangement = arrangeVerticallySpacedBy(4), style = { size(width = fixedHorizontally(280), height = wrapVertically()) }) {
                        NavigationDrawerItem(label = "Inbox", selected = true, icon = icon("inbox"))
                        NavigationDrawerItem(label = "Sent", selected = false, icon = icon("send"))
                    }
                }

                ShowroomSubheading("badge")
                ShowroomDemoCard(title = "A count badge") {
                    NavigationDrawerItem(label = "Inbox", selected = false, icon = icon("inbox"), badge = { SimpleText(text = "24") }, style = { size(width = fixedHorizontally(280), height = wrapVertically()) })
                }

                ShowroomSubheading("shape, colors")
                ShowroomDemoCard(title = "Circle indicator with tertiary colors") {
                    NavigationDrawerItem(
                        label = "Starred",
                        selected = true,
                        shape = circleShape(),
                        colors = navigationDrawerItemColors(selectedContainerColor = color(themeColorTertiaryContainer())),
                        style = { size(width = fixedHorizontally(280), height = wrapVertically()) }
                    )
                }

                ShowroomSubheading("Triggers")
                ShowroomNote("OnClick fires when the item is tapped.")
                ShowroomDemoCard(title = "OnClick shows a snackbar") {
                    NavigationDrawerItem(
                        label = "Settings",
                        selected = false,
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Settings") },
                        style = { size(width = fixedHorizontally(280), height = wrapVertically()) }
                    )
                }

            
            }
        )
    }
}
